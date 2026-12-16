import sys
import ntcore
import time
import math

# ============================================================================
# TODO: REMOVE VIDEO RECORDING  [added for debugging the intake] -- BLOCK 1/4
# MUJOCO_GL must be set BEFORE `import mujoco`.
# On Windows with a display, the default backend works, so this stays commented.
# If mujoco.Renderer(...) throws a GL/context error, uncomment ONE of these:
#   import os; os.environ["MUJOCO_GL"] = "egl"      # headless GPU (Linux)
#   import os; os.environ["MUJOCO_GL"] = "osmesa"   # headless CPU, no GPU
# ============================================================================

import mujoco 
from wpimath.geometry import Pose3d, Rotation3d, Translation3d, Quaternion
from wpimath.system.plant import DCMotor

# ============================================================================
# TODO: REMOVE VIDEO RECORDING  -- BLOCK 2/4  (imports + master switch)
# Flip this to False to turn OFF all recording (no renderer, no mp4, no overlay).
RECORD = False
import imageio  # pip install imageio imageio-ffmpeg
import numpy as np  # for frame array conversion (torque overlay)
# ============================================================================

import psutil, os
_proc = psutil.Process(os.getpid())

print("Python: Hello Java")

#All these errors are not actual errors it is mujoco and pylance being stupid
#TODO clean up XML code to be in an xml file and not sitting in the Python

#TODO add realistic friction values to the carpet, bump, and fuel
xml = """

<mujoco>
<!-- TODO: REMOVE VIDEO RECORDING -- enlarges offscreen framebuffer for 1280x720 capture -->
<visual>
    <global offwidth="1280" offheight="720"/>

</visual>
<include file="C:\\RobotSimulation\\RobotSim\\xml\\Block CAD\\drivetrain1188.xml"/>
<include file="C:\\RobotSimulation\\RobotSim\\xml\\Block CAD\\field.xml"/>
    <default>
        <default class="fuel">
            <geom type="sphere" size="0.0751" mass="0.215" friction="0.5 0.005 0.002" priority="2"
             solref="0.01524 1.0"
             solimp="0.7 0.7 0.001 0.5 2"
             condim="6"/>
        </default>
    </default>
        <worldbody>
        <replicate count="12" offset="0.16 0 0">
        <replicate count="10" offset="0 0.16 0">
        <body name="ball" pos="7.3 1.75 0" euler="0 0 0">
            <joint type="free"/>
            <geom class="fuel"></geom>
        </body>
        </replicate>
        </replicate>
        <body name="ball" pos="8 4 6" euler="0 0 0">
            <joint type="free"/>
            <geom class="fuel"></geom>
        </body>
    </worldbody>
<option timestep="0.004" integrator="implicitfast"/>

    
</mujoco>
"""

MJB_PATH = "C:\\RobotSimulation\\RobotSim\\sim\\compiled_model.mjb"
import os
if os.path.exists(MJB_PATH):
    model = mujoco.MjModel.from_binary_path(MJB_PATH)  # type: ignore
else:
    model = mujoco.MjModel.from_xml_string(xml)  # type: ignore


# Grippy rollers: priority 3 beats the fuel's 2, so these friction values are the ones used where a ball touches them.
# They copy the fuel's solref/solimp, so the ball still squashes like the real one; only the grip changes.
FUEL_SOLREF = [0.01524, 1.0]
FUEL_SOLIMP = [0.7, 0.7, 0.001, 0.5, 2]
GRIP_JOINTS = {"flywheel_joint": 1.5, "intake_lower_joint": 1.3, "intake_upper_joint": 1.3,
               "kicker1_joint": 1.3, "kicker2_joint": 1.3, "kicker3_joint": 1.3}
for jointName, gripFriction in GRIP_JOINTS.items():
    body = model.jnt_bodyid[model.joint(jointName).id]
    for g in range(model.ngeom):
        if model.geom_bodyid[g] == body:
            model.geom_priority[g] = 3
            model.geom_friction[g] = [gripFriction, 0.02, 0.01]
            model.geom_solref[g] = FUEL_SOLREF
            model.geom_solimp[g] = FUEL_SOLIMP
# The hood is a gear centred on the flywheel shaft, so it has to pivot there. The CAD mate puts its pivot
# 0.177 m away, which swings the hood away from the ball when it moves. Moving the body keeps it in place.
# Safe to run every start: once the hood sits on the flywheel shaft, the offset is zero.
hoodBody = model.body("hood_joint_link").id
flywheelBody = model.body("flywheel_joint_link").id
hoodOffset = model.body_pos[flywheelBody] - model.body_pos[hoodBody]
model.body_pos[hoodBody] += hoodOffset
model.body_ipos[hoodBody] -= hoodOffset
for g in range(model.body_geomadr[hoodBody], model.body_geomadr[hoodBody] + model.body_geomnum[hoodBody]):
    model.geom_pos[g] -= hoodOffset

# Swerve wheels: the CAD wheel collision is a many-sided hull, so at speed the robot rattles up and down on the
# flat sides, the wheels keep leaving the carpet and spin free (top speed was ~2.7 m/s instead of ~4.5).
# Swap each wheel's tread for a real cylinder the same size, lined up with its drive axle.
# Safe to run every start: once a wheel is a cylinder it is skipped.
for wheel in ["fl", "fr", "bl", "br"]:
    joint = model.joint(wheel + "Drive_joint").id
    body = model.jnt_bodyid[joint]
    axis = model.jnt_axis[joint] / np.linalg.norm(model.jnt_axis[joint])
    wheelGeoms = [g for g in range(model.ngeom) if model.geom_bodyid[g] == body and model.geom_contype[g] != 0]
    if len(wheelGeoms) == 0 or any(model.geom_type[g] == mujoco.mjtGeom.mjGEOM_CYLINDER for g in wheelGeoms):  # type: ignore
        continue
    tread = max(wheelGeoms, key=lambda g: model.geom_rbound[g])
    mesh = model.geom_dataid[tread]
    rotation = np.zeros(9)
    mujoco.mju_quat2Mat(rotation, model.geom_quat[tread])  # type: ignore
    verts = model.mesh_vert[model.mesh_vertadr[mesh]:model.mesh_vertadr[mesh] + model.mesh_vertnum[mesh]]
    verts = verts @ rotation.reshape(3, 3).T + model.geom_pos[tread] - model.jnt_pos[joint]
    along = verts @ axis
    radius = np.max(np.linalg.norm(verts - np.outer(along, axis), axis=1))
    halfWidth = (along.max() - along.min()) / 2
    center = model.jnt_pos[joint] + axis * (along.max() + along.min()) / 2
    # cylinder's own axis is z, so turn z onto the axle
    v = np.cross([0, 0, 1], axis)
    q = np.array([1 + axis[2], v[0], v[1], v[2]]) if axis[2] > -0.999 else np.array([0, 1, 0, 0])
    for g in wheelGeoms:
        if g != tread:
            model.geom_contype[g] = 0
            model.geom_conaffinity[g] = 0
    model.geom_type[tread] = mujoco.mjtGeom.mjGEOM_CYLINDER  # type: ignore
    model.geom_dataid[tread] = -1
    model.geom_size[tread] = [radius, halfWidth, 0]
    model.geom_pos[tread] = center
    model.geom_quat[tread] = q / np.linalg.norm(q)
    model.geom_rbound[tread] = np.hypot(radius, halfWidth)
    model.geom_aabb[tread] = [0, 0, 0, radius, radius, halfWidth]
    print(f"{wheel} wheel -> cylinder r={radius:.4f} m, width={2 * halfWidth:.4f} m")

# Wheel grip: nitrile tread on carpet grips at about 1.2 (the Wheel COF in PathPlanner), more than MuJoCo's default 1.0.
# Runs every start, so it also reaches wheels already turned into cylinders in compiled_model.mjb.
WHEEL_FRICTION = 1.2
for wheel in ["fl", "fr", "bl", "br"]:
    body = model.jnt_bodyid[model.joint(wheel + "Drive_joint").id]
    for g in range(model.ngeom):
        if model.geom_bodyid[g] == body and model.geom_type[g] == mujoco.mjtGeom.mjGEOM_CYLINDER:  # type: ignore
            model.geom_friction[g][0] = WHEEL_FRICTION

# Bumpers: real bumper fabric slides over the bump's plastic and the field walls (friction about 0.3). With the
# default 1.0 the bumper catches the bump's ramp and crest and the robot stalls on top of it.
# Priority 4 beats everything else on the field, so this friction is the one used wherever the bumper touches.
BUMPER_MESHES = ["Fabric"]
for g in range(model.ngeom):
    if model.geom_type[g] == mujoco.mjtGeom.mjGEOM_MESH and model.mesh(model.geom_dataid[g]).name in BUMPER_MESHES:  # type: ignore
        model.geom_priority[g] = 4
        model.geom_friction[g] = [0.3, 0.005, 0.0001]

# Shooter path: the fuel is slippery (0.5) so the pile spreads and the robot isn't held back by balls rubbing on it.
# The parts a ball slides along on its way out of the shooter keep the old fuel contact instead, so shots are the same
# as before. Priority 3 beats the fuel's 2, and the higher priority geom decides the whole contact (friction, rolling,
# softness), so all of it is copied. Only these few parts change, so it costs next to nothing.
# The flywheel and kickers already have their own grip above. Delete compiled_model.mjb after changing this list.
SHOOTER_PATH_JOINTS = ["turret_joint", "hood_joint", "indexer_joint"]
OLD_FUEL_FRICTION = [1.05, 0.005, 0.002]
for jointName in SHOOTER_PATH_JOINTS:
    body = model.jnt_bodyid[model.joint(jointName).id]
    for g in range(model.ngeom):
        if model.geom_bodyid[g] == body and model.geom_priority[g] < 3:
            model.geom_priority[g] = 3
            model.geom_friction[g] = OLD_FUEL_FRICTION
            model.geom_condim[g] = 6
            model.geom_solref[g] = FUEL_SOLREF
            model.geom_solimp[g] = FUEL_SOLIMP

# Intake vs carpet: the intake's zero angle in the CAD is off, so in the sim it reaches the carpet at about 0.165
# rotations instead of the real robot's ~0.245. The robot code keeps driving it to 0.245, so it pushed into the carpet
# and lifted the front of the robot: the robot sat 6.5 deg nose-up on its intake with the front wheels carrying nothing
# and accelerated on two wheels (tested on this exact model: 1.5 s to reach 4 m/s instead of 1.1 s).
# Fix: the intake doesn't collide with the carpet. It still hits balls and every other field element (bump, walls...).
# Collision bits: carpet and robot stay 1, intake is 2, balls are 1+2, other field parts also accept 2.
# The real fix is correcting the intake fold angle in fix_urdf.py. Delete compiled_model.mjb after changing this.
INTAKE_JOINTS = ["baseplate_joint", "deploy_joint", "intake_tilt_joint", "deploy_lower_link_joint"]
intakeBodies = set(model.jnt_bodyid[model.joint(jointName).id] for jointName in INTAKE_JOINTS)
chassisBody = model.body("chassis").id
for g in range(model.ngeom):
    if model.geom_contype[g] == 0 and model.geom_conaffinity[g] == 0:
        continue   # visual only
    body = model.geom_bodyid[g]
    bodyName = model.body(body).name
    if body in intakeBodies:
        model.geom_contype[g] = 2
        model.geom_conaffinity[g] = 2
    elif bodyName.startswith("ball"):
        model.geom_contype[g] = 3
        model.geom_conaffinity[g] = 3
    elif model.body_rootid[body] != chassisBody and "carpet" not in bodyName:
        model.geom_conaffinity[g] |= 2
# Intake stops: with the carpet and robot frame no longer touching it, nothing holds the intake. Disabled, it fell
# backwards to -0.335; extended, it sagged to 0.283, outside "Extend Intake Command"'s 0.245 +- 0.025 window.
# Stops at 0 (stowed) and 0.25 (extended) hold it where the robot code expects. Mechanism rotations = joint radians / 2pi
# (checked against the robot code's IntakePivotMotorPosition: the disabled fall reads -0.335 here and in the log).
DEPLOY_STOWED_STOP = 0.0
DEPLOY_EXTENDED_STOP = 0.25
deployJoint = model.joint("deploy_joint").id
model.jnt_limited[deployJoint] = 1
model.jnt_range[deployJoint] = [DEPLOY_STOWED_STOP * 2 * math.pi - 0.02, DEPLOY_EXTENDED_STOP * 2 * math.pi]

# Robot weight: scale every part of the robot (not the balls or field) so the total matches the real robot as driven,
# battery and bumpers included. Safe to run every start: once the total matches, the scale is 1.
ROBOT_WEIGHT_LB = 110.0
robotBodies = [b for b in range(model.nbody) if model.body_rootid[b] == model.body("chassis").id]
robotMass = sum(model.body_mass[b] for b in robotBodies)
massScale = ROBOT_WEIGHT_LB * 0.45359 / robotMass
if abs(massScale - 1) > 0.001:
    for b in robotBodies:
        model.body_mass[b] *= massScale
        model.body_inertia[b] *= massScale
    print(f"robot mass {robotMass / 0.45359:.1f} lb -> {ROBOT_WEIGHT_LB:.1f} lb")

    # Flywheel drag: the real flywheel has bearing and air drag that kS and kV in ShooterConstants are tuned to hold
# against. Without it the sim flywheel spins about 1.3 rot/s past its target and ShooterRevCommand never finishes
# (it waits for 0.5), so the indexer never feeds. Two Krakens, so twice the torque per amp.
KRAKEN_KT = 9.37 / 483  # N*m per amp
FLYWHEEL_KS = 2.05      # amps, ShooterConstants kS
FLYWHEEL_KV = 0.2       # amps per rot/s, ShooterConstants kV
flywheelDof = model.jnt_dofadr[model.joint("flywheel_joint").id]
model.dof_frictionloss[flywheelDof] = 2 * KRAKEN_KT * FLYWHEEL_KS
model.dof_damping[flywheelDof] = 2 * KRAKEN_KT * FLYWHEEL_KV / (2 * math.pi)

# Flywheel inertia: the real flywheel loses about 7% speed per shot, the sim one 11%, so the real one has about
# 1.5x the inertia (weights, pulleys and motor rotors the CAD doesn't carry). Armature adds it on the joint.
FLYWHEEL_EXTRA_INERTIA = 0.0009  # kg*m^2, on top of the CAD's 0.00128
model.dof_armature[flywheelDof] = FLYWHEEL_EXTRA_INERTIA

# Fuel colour: the game's fuel is yellow. Set every start, so it works on an existing compiled_model.mjb too, and the
# recording uses the same model, so the video gets it as well.
FUEL_COLOR = [1.0, 0.85, 0.0, 1.0]
for g in range(model.ngeom):
    if model.body(model.geom_bodyid[g]).name.startswith("ball"):
        model.geom_rgba[g] = FUEL_COLOR

mujoco.mj_saveModel(model, MJB_PATH, None)  # type: ignore


# The XML's own joint damping, so the motor back-EMF damping can be added on top of it every step
BASE_DAMPING = model.dof_damping.copy()

inst = ntcore.NetworkTableInstance.getDefault()
table = inst.getTable("Sim Logging Table")
totalTimeSub = table.getDoubleTopic("totalTime").subscribe(0)
timePub = table.getDoubleTopic("time").publish()
fuelPosePub = table.getStructArrayTopic("fuelPoses", Pose3d).publish()
periodicLoopTime = table.getDoubleTopic("totalPythonLoopTime").publish()

steerVoltages = table.getDoubleArrayTopic("steerVoltages").subscribe([0,0,0,0])
driveVoltages = table.getDoubleArrayTopic("driveVoltages").subscribe([0,0,0,0])

steerPositions = table.getDoubleArrayTopic("steerPositions").publish()
steerVelocities = table.getDoubleArrayTopic("steerVelocities").publish()

drivePositions = table.getDoubleArrayTopic("drivePositions").publish()
driveVelocities = table.getDoubleArrayTopic("driveVelocities").publish()

robotPosition = table.getStructTopic("robotPosition", Pose3d).publish()
robotSpeed = table.getDoubleTopic("robotSpeed").publish()   # true ground speed of the robot, m/s

subsystemArraySub = table.getStringArrayTopic("subsystemArray").subscribe([])

gearRatioArraySub = table.getDoubleArrayTopic("gearRatioArray").subscribe([0])

subsystemPositionPubs = {}
subsystemVelocityPubs = {}
subsystemVoltageSubs = {}
subsystemTypeSubs = {}
subsystemNumberSubs = {}

global expectedSubsystems
expectedSubsystems = 0

# AdvantageScope display offset: shifts published poses (robot + fuel) in z so
# they line up with the AS field model, WITHOUT changing the MuJoCo physics.
AS_Z_OFFSET = 0


inst.setServer("localhost")
inst.startClient4("Python")

data = mujoco.MjData(model) # type: ignore
print(f"Model size: {mujoco.mj_sizeModel(model) / 1e6:.0f} MB")   # type: ignore
print(f"Data arena: {data.narena / 1e6:.0f} MB")   
# ============================================================================
# TODO: REMOVE VIDEO RECORDING  -- BLOCK 3/4  (renderer + writer + camera setup)
# Records the sim to sim.mp4. Delete this whole block when done debugging.
# While the sim runs it only saves where everything is (a few KB a frame), so the sim keeps up with real time and
# PathPlanner doesn't fall behind. The video is drawn from those saved frames after the run, when Python shuts down.
_rec_frames = []        # (qpos, overlay lines) every _REC_EVERY steps
_rec_video_path = f"C:\\RobotSimulation\\RobotSim\\sim\\sim_{int(time.time())}.mp4"
_rec_frame_i = 0
_REC_EVERY = 5          # timestep 0.004 * 5 = 0.02s -> 50 fps. Bump to 10 if it drags.

# Tracking camera aimed at the chassis, so we film the robot (which spawns far
# from the world origin) instead of empty carpet. No XML changes needed.
_rec_cam = mujoco.MjvCamera()                               # type: ignore
_rec_cam.type = mujoco.mjtCamera.mjCAMERA_TRACKING          # type: ignore
_rec_cam.trackbodyid = model.body("chassis").id
_rec_cam.distance = 12.0     # zoom: smaller = closer to the intake
_rec_cam.azimuth = 90       # spin around the robot
_rec_cam.elevation = -40    # tilt down

# Torque overlay: draw the intake roller torques onto each frame.
#   commanded = data.actuator("intake_joint").force  (motor torque after gear/DCMotor math)
#   resisting = data.joint(...).qfrc_constraint       (contact/constraint torque fighting the joint)
from PIL import Image, ImageDraw, ImageFont
try:
    _rec_font = ImageFont.truetype("arial.ttf", 28)
except Exception:
    _rec_font = ImageFont.load_default()
_rec_intake_acts = ["indexer_joint"]              # driven actuator(s)
_rec_intake_joints = ["indexer_joint"    ]  # both rollers

# Per-ball roller load logging. Identify roller bodies by the joints they carry
# (robust to body names differing in drivetrain.xml), and ball bodies by name.
_rec_roller_bids = set()
for _jn in _rec_intake_joints:
    try:
        _rec_roller_bids.add(int(model.jnt_bodyid[model.joint(_jn).id]))
    except Exception:
        pass
_rec_ball_bids = set()
for _bi in range(model.nbody):
    if (model.body(_bi).name or "").startswith("ball"):
        _rec_ball_bids.add(_bi)
_rec_wrench = np.zeros(6)          # scratch buffer for mj_contactForce
_REC_MAX_BALLS_SHOWN = 4          # cap overlay lines so it doesn't overflow

def _rec_ball_roller_loads():
    """Return {ball_body_id: (Fmag, Fz, Ttot)} for balls in contact with a roller.
       Fmag = total contact force magnitude, Fz = vertical force on the ball
       (the 'does it push it up' number), Ttot = net torque about the ball COM."""
    out = {}
    for i in range(data.ncon):
        c = data.contact[i]
        b1 = int(model.geom_bodyid[c.geom1])
        b2 = int(model.geom_bodyid[c.geom2])
        if b1 in _rec_ball_bids and b2 in _rec_roller_bids:
            ball_b, ball_is_g1 = b1, True
        elif b2 in _rec_ball_bids and b1 in _rec_roller_bids:
            ball_b, ball_is_g1 = b2, False
        else:
            continue
        mujoco.mj_contactForce(model, data, i, _rec_wrench)   # type: ignore
        R = c.frame.reshape(3, 3)
        f_w = R.T @ _rec_wrench[:3]         # force in world (on geom1 per MuJoCo)
        t_w = R.T @ _rec_wrench[3:]         # torque in world, about contact point
        # Force on the BALL specifically (flip if the ball is geom2):
        f_ball = f_w if ball_is_g1 else -f_w
        t_ball = t_w if ball_is_g1 else -t_w
        r = np.asarray(c.pos) - np.asarray(data.xipos[ball_b])  # contact - ball COM
        tau = t_ball + np.cross(r, f_ball)                      # net torque about COM
        F, Fz, T = np.linalg.norm(f_ball), float(f_ball[2]), np.linalg.norm(tau)
        if ball_b in out:
            p = out[ball_b]
            out[ball_b] = (p[0] + F, p[1] + Fz, p[2] + T)
        else:
            out[ball_b] = (F, Fz, T)
    return out
# ============================================================================

# Shooter efficiency: MuJoCo hands the ball less of the flywheel's speed than a real shooter does (about a third of
# the rim speed). When a ball leaves the flywheel its speed is multiplied by this, so shots match the real robot.
# 1.0 = off. Set it from one real shot: the speed your real robot needs from a known distance, divided by the
# ball speed leaving the shooter in the sim for the same RPS and hood angle.
SHOT_EFFICIENCY = 1.1
flywheelBody = model.jnt_bodyid[model.joint("flywheel_joint").id]
onFlywheel = set()
lastBoost = {}
def boostShots(ids):
    global onFlywheel
    if SHOT_EFFICIENCY == 1.0:
        return
    n = data.ncon
    g1, g2 = data.contact.geom1[:n], data.contact.geom2[:n]
    b1, b2 = model.geom_bodyid[g1], model.geom_bodyid[g2]
    touching = set(b2[b1 == flywheelBody].tolist()) | set(b1[b2 == flywheelBody].tolist())
    for i in onFlywheel - touching:          # balls that just came off the flywheel
        if data.time - lastBoost.get(i, -1.0) < 0.5:
            continue                         # a ball can touch on and off while it's in the shooter: once per shot
        adr = model.body_dofadr[i]
        data.qvel[adr:adr + 3] *= SHOT_EFFICIENCY
        lastBoost[i] = data.time
    onFlywheel = touching & ballSet

def _rec_write_video():
    renderer = mujoco.Renderer(model, height=720, width=1280)  # type: ignore
    video = imageio.get_writer(_rec_video_path, fps=50, macro_block_size=None)
    playback = mujoco.MjData(model)  # type: ignore
    print(f"Drawing {len(_rec_frames)} frames to {_rec_video_path} ...")
    for n, (qpos, lines) in enumerate(_rec_frames):
        playback.qpos[:] = qpos
        mujoco.mj_forward(model, playback)  # type: ignore
        renderer.update_scene(playback, camera=_rec_cam)
        img = Image.fromarray(renderer.render())
        draw = ImageDraw.Draw(img)
        y = 10
        for line in lines:
            draw.text((12, y), line, fill=(255, 255, 0), font=_rec_font, stroke_width=2, stroke_fill=(0, 0, 0))
            y += 34
        video.append_data(np.asarray(img))
        if n % 500 == 0:
            print(f"  frame {n} / {len(_rec_frames)}")
    video.close()
    print(f"Saved {_rec_video_path}")

def triggerShutdown():
    # --- TODO: REMOVE VIDEO RECORDING -- BLOCK 4a/4 (draw and save the mp4) ---
    if RECORD and len(_rec_frames) > 0:
        try:
            _rec_write_video()
        except Exception as e:
            print(f"Video failed: {e}")
    # --------------------------------------------------------------------
    sys.exit(0)

def collectIds():
    ball_ids=[]
    i = 0
    prefix = "ball"

    for i in range(model.nbody):
            string = model.body(i).name
            if string.startswith(prefix):
                id = model.body(i).id
                ball_ids.append(id)
                i+=1
    return ball_ids


# Clock mode: the physics follows the robot code's clock (real time). Each loop works out how far real time has
# moved on and runs as many 4 ms physics steps as it takes to catch up, so the robot never falls behind PathPlanner's
# clock even when a loop is slow. The robot code is never paused, so CTRE's Talon sims keep running normally.
STEP = model.opt.timestep        # 0.004 s
MAX_CATCHUP = 25                 # most steps in one loop (0.1 s); if it is further behind than this, it skips ahead
simLagPub = table.getDoubleTopic("simLag").publish()   # how far the physics is behind real time, s (should stay ~0)
simSpeedPub = table.getDoubleTopic("simSpeed").publish()   # sim time / real time over the last second (below 1.0 = skipping physics)


def physicsStep(ids):
    # One 4 ms physics step with the latest motor voltages from the robot code
    global _rec_frame_i
    logSubsystems()
    mujoco.mj_step(model,data) # type: ignore 
    boostShots(ids)

    # --- TODO: REMOVE VIDEO RECORDING -- BLOCK 4c/4 (grab a frame) ---
    _rec_frame_i += 1
    if RECORD and _rec_frame_i % _REC_EVERY == 0:
        # Commanded motor torque (sum over driven actuators):
        _rec_cmd = sum(float(data.actuator(a).force[0]) for a in _rec_intake_acts)
        # Resisting/contact torque on each roller joint:
        _rec_react = {j: float(data.joint(j).qfrc_constraint[0]) for j in _rec_intake_joints}

        _rec_lines = [f"cmd torque: {_rec_cmd:+.3f} N*m"]
        for j in _rec_intake_joints:
            _rec_lines.append(f"react {j}: {_rec_react[j]:+.3f} N*m")

        # Per-ball load from the rollers (only balls actually in contact).
        # Fz is the vertical force -- positive = roller pushing the ball UP.
        _rec_loads = _rec_ball_roller_loads()
        if _rec_loads:
            _rec_lines.append(f"-- balls on roller: {len(_rec_loads)} --")
            _rec_ranked = sorted(_rec_loads.items(), key=lambda kv: -kv[1][0])
            for _bid, (_F, _Fz, _T) in _rec_ranked[:_REC_MAX_BALLS_SHOWN]:
                _rec_lines.append(
                    f"{model.body(_bid).name}: F={_F:5.1f} Fz={_Fz:+5.1f} N  tau={_T:.3f} N*m")
        else:
            _rec_lines.append("-- no ball on roller --")

        _rec_frames.append((data.qpos.copy(), _rec_lines))   # drawn into the video after the run
    # ----------------------------------------------------------------


def printPhysicsLoad():
    # TEMP: once a second, how long one physics step takes and which pairs of bodies have the most contacts
    t0 = time.perf_counter()
    mujoco.mj_forward(model, data)  # type: ignore
    stepMs = (time.perf_counter() - t0) * 1000
    pairs = {}
    for i in range(data.ncon):
        c = data.contact[i]
        b1 = model.body(model.geom_bodyid[c.geom1]).name
        b2 = model.body(model.geom_bodyid[c.geom2]).name
        if b1.startswith("ball"): b1 = "ball"
        if b2.startswith("ball"): b2 = "ball"
        key = " / ".join(sorted([b1, b2]))
        pairs[key] = pairs.get(key, 0) + 1
    top = sorted(pairs.items(), key=lambda kv: -kv[1])[:4]
    print(f"Physics load: {stepMs:.1f} ms per step (need < 4), {data.ncon} contacts, {data.nefc} constraint rows, "
          f"{data.solver_niter[0]} solver iterations | most contacts: " + ", ".join(f"{k} {v}" for k, v in top))

def main():
    connectionCounter = 0

    global ballSet
    ids = collectIds()
    ballSet = set(ids)

    timesRun = 0
    x = 0
    clockStart = None            # real time that lines up with data.time = 0
    lastLagWarning = 0.0
    speedClock = time.perf_counter()
    speedSimTime = data.time

    while True:
        timesRun += 1
        if(timesRun % 2500 == 0):   # every ~10 s
            print(f"Python memory: {_proc.memory_info().rss / 1e6:.0f} MB  sim time: {data.time:.1f} s")
        start_time = time.perf_counter()

        if(inst.isConnected() == False):
            connectionCounter += 1
            clockStart = None        # start the clock again when the robot code comes back
            time.sleep(0.02)
        else:
            if(len(subsystemArraySub.get()) != expectedSubsystems):
                setUpSubsystems()
            connectionCounter = 0
            if clockStart is None:
                clockStart = time.perf_counter() - data.time

            # catch the physics up to real time
            behind = (time.perf_counter() - clockStart) - data.time
            steps = int(behind / STEP)
            if steps > MAX_CATCHUP:
                # too far behind to catch up (e.g. Windows froze for a moment): skip the clock ahead instead of spiralling
                if time.perf_counter() - lastLagWarning > 5:
                    print(f"Sim fell {behind:.2f} s behind real time; skipping ahead")
                    lastLagWarning = time.perf_counter()
                clockStart += (steps - MAX_CATCHUP) * STEP
                steps = MAX_CATCHUP
            for _ in range(steps):
                physicsStep(ids)

            if(x > 8):   # fuel poses at 10 Hz, they are a big array and only for AdvantageScope
                poseArray = []
                for i in ids:
                    # AS display offset: shift published z down to match the AS field model.
                    _b = data.xpos[i]
                    pose = Pose3d(Translation3d(_b[0], _b[1], _b[2] + AS_Z_OFFSET), Rotation3d())
                    poseArray.append(pose)
                fuelPosePub.set(poseArray)
                x = 0
            x += 1
            logSwerveModules()
            simLagPub.set((time.perf_counter() - clockStart) - data.time)
            # sim speed readout, once a second
            if time.perf_counter() - speedClock >= 1.0:
                simSpeedPub.set((data.time - speedSimTime) / (time.perf_counter() - speedClock))
                printPhysicsLoad()   # TEMP: what the physics is busy with, delete when the lag is found
                speedClock = time.perf_counter()
                speedSimTime = data.time
            inst.flush()

        if(connectionCounter > 100):    
            print("Python out")
            triggerShutdown()

        # sleep until the next physics step is due
        if clockStart is not None:
            wait = (clockStart + data.time + STEP) - time.perf_counter()
            if wait > 0:
                time.sleep(wait)
        periodicLoopTime.set(time.perf_counter() - start_time)


def logSwerveModules():

    # steerModuleNameArray = ["steerFl", "steerFr", "steerBl", "steerBr"]
    # driveModuleNameArray = ["driveFl", "driveFr", "driveBl", "driveBr"]

    # steerPosArray = []
    # steerVelArray = []
    # drivePosArray = []
    # driveVelArray = []
    # i = 0

    # steerVolts = steerVoltages.get()
    # driveVolts = driveVoltages.get()


    # for module in steerModuleNameArray:
    #     steerPos = data.joint(steerModuleNameArray[i]).qpos[0]
    #     steerPosArray.append(steerPos)
    #     steerVel = data.joint(steerModuleNameArray[i]).qvel[0]
    #     steerVelArray.append(steerVel)
    #     current = DCMotor.krakenX60(1).current(steerVel * 21.4286, steerVolts[i])
    #     current = max(-40, min(40, current))
    #     torque = DCMotor.krakenX60(1).torque(current)
    #     data.actuator(steerModuleNameArray[i]).ctrl = torque
    #     drivePos = data.joint(driveModuleNameArray[i]).qpos[0]
    #     drivePosArray.append(drivePos)
    #     driveVel = data.joint(driveModuleNameArray[i]).qvel[0]
    #     driveVelArray.append(driveVel)
    #     current = DCMotor.krakenX60(1).current(driveVel * 6.75, driveVolts[i])
    #     current = max(-60, min(60, current))
    #     torque = DCMotor.krakenX60(1).torque(current)
    #     data.actuator(driveModuleNameArray[i]).ctrl = torque
    #     i += 1
    
    # steerPositions.set(steerPosArray)
    # steerVelocities.set(steerVelArray)
    # drivePositions.set(drivePosArray)
    # driveVelocities.set(driveVelArray)
    

    #print(steerPosArray[0])

    pos = data.body("chassis").xpos
    quat = data.body("chassis").xquat

    translation = Translation3d(pos[0], pos[1], pos[2] )  # AS display offset
    rotation = Rotation3d(Quaternion(quat[0], quat[1], quat[2], quat[3]))

    pose = Pose3d(translation,rotation)
    robotPosition.set(pose)

    # the free joint's first three velocities are the chassis moving across the field (world frame)
    chassisVel = data.joint("chassis_base").qvel
    robotSpeed.set(math.hypot(chassisVel[0], chassisVel[1]))


def logSubsystems():
    subsystemArray = subsystemArraySub.get()
    gearRatioArray = gearRatioArraySub.get()
    i = 0
    if(len(subsystemArray) != len(gearRatioArray)):
        return
    if(len(subsystemArray)!= 0):
        for string in subsystemArray:
            try: 
                motorVolts = subsystemVoltageSubs[string].get()
                name = string + "_joint"
                gearRatio = gearRatioArray[i]
                motorPos = data.joint(name).qpos[0]
                motorVel = data.joint(name).qvel[0]
                motor = subsystemTypeSubs[string].get()
                n = subsystemNumberSubs[string].get()
                dof = model.jnt_dofadr[model.joint(name).id]
                # back-EMF braking (N*m per joint rad/s), handed to MuJoCo as damping so it's integrated stably
                b = -motor.torque(motor.current(1.0, 0.0)) * gearRatio * gearRatio
                model.dof_damping[dof] = BASE_DAMPING[dof] + b
                current = motor.current(motorVel * gearRatio, motorVolts)
                current = max(-120 * n, min(120 * n, current))
                torque = motor.torque(current) * gearRatio
                data.actuator(name).ctrl = torque + b * motorVel   # MuJoCo subtracts b*vel itself
                subsystemPositionPubs[string].set(motorPos)
                subsystemVelocityPubs[string].set(motorVel)
            except Exception as e: 
                print(f"{string}: {e}")
            i += 1


def setUpSubsystems():
    global expectedSubsystems
    subsystemArray = subsystemArraySub.get()
    i = 0 + expectedSubsystems
    while i < len(subsystemArray):
        subsystemPositionPubs[subsystemArray[i]] = table.getDoubleTopic(subsystemArray[i] + "Position").publish()
        subsystemVelocityPubs[subsystemArray[i]] = table.getDoubleTopic(subsystemArray[i] + "Velocity").publish()
        subsystemVoltageSubs[subsystemArray[i]] = table.getDoubleTopic(subsystemArray[i] + "Voltage").subscribe(0.0)
        subsystemTypeSubs[subsystemArray[i]] = table.getStructTopic(subsystemArray[i] + "Type", DCMotor).subscribe(DCMotor.krakenX60(1))
        subsystemNumberSubs[subsystemArray[i]] = table.getDoubleTopic(subsystemArray[i] + "Number").subscribe(1)
        i += 1
    expectedSubsystems = len(subsystemArray)


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:   # Ctrl+C still saves the video
        triggerShutdown()