import sys
import ntcore
import time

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
RECORD = True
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
            <geom type="sphere" size="0.0751" mass="0.215"        friction="1.05 0.02 0.01"     solref="0.06 0.8"
             solimp="0.2 0.75 0.07 0.5 2"
             condim="6"
             margin="0.001"/>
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
# if os.path.exists(MJB_PATH):
#     model = mujoco.MjModel.from_binary_path(MJB_PATH)  # type: ignore
# else:
model = mujoco.MjModel.from_xml_string(xml)  # type: ignore


# More grip on the flywheel: priority=1 makes the flywheel's contact settings win over the ball's soft "fuel" ones,
# only where a ball touches the flywheel. Everything else keeps the normal ball settings.
FLYWHEEL_FRICTION = 1.5      # sliding friction, higher = more grip (the balls use 1.05)
FLYWHEEL_SOLREF = [0.015, 0.5]   # contact stiffness: lower first number = firmer (the balls use 0.06, very soft)
body = model.jnt_bodyid[model.joint("flywheel_joint").id]
for g in range(model.ngeom):
    if model.geom_bodyid[g] == body:
        model.geom_priority[g] = 1
        model.geom_friction[g] = [FLYWHEEL_FRICTION, 0.02, 0.01]
        model.geom_solref[g] = FLYWHEEL_SOLREF
#     mujoco.mj_saveModel(model, MJB_PATH, None)  # type: ignore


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
AS_Z_OFFSET = -0.125


inst.setServer("localhost")
inst.startClient4("Python")

data = mujoco.MjData(model) # type: ignore
print(f"Model size: {mujoco.mj_sizeModel(model) / 1e6:.0f} MB")   # type: ignore
print(f"Data arena: {data.narena / 1e6:.0f} MB")   
# ============================================================================
# TODO: REMOVE VIDEO RECORDING  -- BLOCK 3/4  (renderer + writer + camera setup)
# Records the sim to sim.mp4. Delete this whole block when done debugging.
_rec_renderer = None
_rec_video = None
if RECORD:
    _rec_renderer = mujoco.Renderer(model, height=720, width=1280)  # type: ignore
    _rec_video = imageio.get_writer(f"C:\\RobotSimulation\\RobotSim\\sim\\sim_{int(time.time())}.mp4", fps=50, macro_block_size=None)
_rec_frame_i = 0
_REC_EVERY = 5          # timestep 0.004 * 5 = 0.02s -> 50 fps. Bump to 10 if it drags.

# Tracking camera aimed at the chassis, so we film the robot (which spawns far
# from the world origin) instead of empty carpet. No XML changes needed.
_rec_cam = mujoco.MjvCamera()                               # type: ignore
_rec_cam.type = mujoco.mjtCamera.mjCAMERA_TRACKING          # type: ignore
_rec_cam.trackbodyid = model.body("chassis").id
_rec_cam.distance = 2.0     # zoom: smaller = closer to the intake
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

def triggerShutdown():
    # --- TODO: REMOVE VIDEO RECORDING -- BLOCK 4a/4 (finalize the mp4) ---
    if RECORD and _rec_video is not None:
        try:
            _rec_video.close()
            print("Saved sim.mp4")
        except Exception:
            pass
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


def main():
    # --- TODO: REMOVE VIDEO RECORDING -- BLOCK 4b/4 (needed to write the counter) ---
    global _rec_frame_i
    # -------------------------------------------------------------------------------

    connectionCounter = 0

    ids = collectIds()

    timesRun = 0    

    previousLoopTime = 0


    x = 0

    #This is the main "periodic" loop, no lockstep has been given yet
    while True:
        timesRun += 1
        if(timesRun % 2500 == 0):   # every ~10 s
            print(f"Python memory: {_proc.memory_info().rss / 1e6:.0f} MB  steps: {timesRun}")
        start_time = time.perf_counter()

        if(inst.isConnected() == False):
            connectionCounter += 1
            time.sleep(0.02)
        else:
            if(len(subsystemArraySub.get()) != expectedSubsystems):
                setUpSubsystems()
            connectionCounter = 0  
            if(x > 24):   # fuel poses at 10 Hz, they are a big array and only for AdvantageScope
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
            logSubsystems()
            mujoco.mj_step(model,data) # type: ignore 

            # --- TODO: REMOVE VIDEO RECORDING -- BLOCK 4c/4 (grab a frame) ---
            _rec_frame_i += 1
            if RECORD and _rec_frame_i % _REC_EVERY == 0:
                _rec_renderer.update_scene(data, camera=_rec_cam)
                _rec_pixels = _rec_renderer.render()

                # Commanded motor torque (sum over driven actuators):
                _rec_cmd = sum(float(data.actuator(a).force[0]) for a in _rec_intake_acts)
                # Resisting/contact torque on each roller joint:
                _rec_react = {j: float(data.joint(j).qfrc_constraint[0]) for j in _rec_intake_joints}

                _rec_img = Image.fromarray(_rec_pixels)
                _rec_draw = ImageDraw.Draw(_rec_img)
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

                _rec_y = 10
                for _rec_line in _rec_lines:
                    _rec_draw.text((12, _rec_y), _rec_line, fill=(255, 255, 0),
                                   font=_rec_font, stroke_width=2, stroke_fill=(0, 0, 0))
                    _rec_y += 34
                _rec_video.append_data(np.asarray(_rec_img))
            # ----------------------------------------------------------------

            inst.flush()
        if(connectionCounter > 100):    
            print("Python out")
            triggerShutdown()
        timer = 0
        end_time = time.perf_counter()
        timer = end_time - start_time
        #print(timer)
        if(timer <= 0.004 - previousLoopTime ): 
            time.sleep(0.004 - previousLoopTime - timer)
        end_time = time.perf_counter()
        timer = end_time - start_time
        periodicLoopTime.set(timer)
        if(timer - 0.004 > 0):
            previousLoopTime = timer - 0.004
        else:
            previousLoopTime = 0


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

    translation = Translation3d(pos[0], pos[1], pos[2] - 0.18)  # AS display offset
    rotation = Rotation3d(Quaternion(quat[0], quat[1], quat[2], quat[3]))

    pose = Pose3d(translation,rotation)
    robotPosition.set(pose)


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
    main()