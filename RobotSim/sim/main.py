import sys
import os
import argparse
import time
import math
import ntcore
# If mujoco.Renderer(...) throws a GL/context error when recording, set MUJOCO_GL before importing mujoco:
#   os.environ["MUJOCO_GL"] = "egl"      # headless GPU (Linux)
#   os.environ["MUJOCO_GL"] = "osmesa"   # headless CPU, no GPU
import mujoco
import numpy as np
import imageio  # pip install imageio imageio-ffmpeg
from PIL import Image, ImageDraw, ImageFont
from wpimath.geometry import Pose3d, Rotation3d, Translation3d, Quaternion
from wpimath.system.plant import DCMotor
from sim_model import buildModel, DEFAULT_ROBOT_XML, DEFAULT_FUEL

# Command line, so nobody has to edit this file:
#   py main.py                        1188, recording on
#   py main.py <robot xml>            another robot file from the Subsystem Merger
#   --no-record                       don't save a video
#   --rebuild                         recompile the model even if the cache looks current (e.g. after changing a mesh)
#   --fuel 12x20                      fuel pile size, columns x rows (default 12x10, 0x0 for none)
#   --debug-overlay                   draw roller torques and per-ball loads on the video
#   --physics-load                    print what the physics is busy with once a second, for chasing lag
args = argparse.ArgumentParser(description="MuJoCo field sim for the robot code")
args.add_argument("robot_xml", nargs="?", default=DEFAULT_ROBOT_XML, help="robot file from the Subsystem Merger")
args.add_argument("--no-record", action="store_true", help="don't save sim_<time>.mp4")
args.add_argument("--rebuild", action="store_true", help="recompile the model")
args.add_argument("--fuel", default=DEFAULT_FUEL, help="fuel pile, columns x rows (default 12x10, 0x0 for none)")
args.add_argument("--debug-overlay", action="store_true", help="roller torque readout on the video")
args.add_argument("--physics-load", action="store_true", help="print the physics load once a second")
options = args.parse_args()

RECORD = not options.no_record              # saves the run to sim_<time>.mp4 when Python shuts down
REC_DEBUG_OVERLAY = options.debug_overlay
PRINT_PHYSICS_LOAD = options.physics_load

print("Python: Hello Java")

# Which robot to simulate: a robot file from the Subsystem Merger, with its Sim tuning applied
ROBOT_XML = options.robot_xml
model, robotSettings = buildModel(ROBOT_XML, options.rebuild, options.fuel)


# The XML's own joint damping, so the motor back-EMF damping can be added on top of it every step
BASE_DAMPING = model.dof_damping.copy()

inst = ntcore.NetworkTableInstance.getDefault()
table = inst.getTable("Sim Logging Table")
totalTimeSub = table.getDoubleTopic("totalTime").subscribe(0)
timePub = table.getDoubleTopic("time").publish()
fuelPosePub = table.getStructArrayTopic("fuelPoses", Pose3d).publish()
periodicLoopTime = table.getDoubleTopic("totalPythonLoopTime").publish()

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
# Recording: while the sim runs it only saves where everything is (a few KB a frame), so the sim keeps up with real
# time and PathPlanner doesn't fall behind. The video is drawn from those saved frames after the run, when Python shuts down.
_rec_frames = []        # (qpos, overlay lines) every _REC_EVERY steps
_rec_video_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), f"sim_{int(time.time())}.mp4")
_rec_frame_i = 0
_REC_EVERY = 5          # timestep 0.004 * 5 = 0.02s -> 50 fps. Bump to 10 if it drags.

# Tracking camera aimed at the chassis, so it films the robot wherever it is on the field
_rec_cam = mujoco.MjvCamera()                               # type: ignore
_rec_cam.type = mujoco.mjtCamera.mjCAMERA_TRACKING          # type: ignore
_rec_cam.trackbodyid = model.body("chassis").id
_rec_cam.distance = 12.0     # zoom: smaller = closer
_rec_cam.azimuth = 90       # spin around the robot
_rec_cam.elevation = -40    # tilt down

# Debug overlay: commanded and resisting torque on the robot's overlay joints (Sim tuning), and the load from each ball on them.
#   commanded = data.actuator(joint).force       (motor torque after gear/DCMotor math)
#   resisting = data.joint(joint).qfrc_constraint (contact/constraint torque fighting the joint)
try:
    _rec_font = ImageFont.truetype("arial.ttf", 28)
except Exception:
    _rec_font = ImageFont.load_default()
_rec_intake_joints = [name for name in robotSettings["recOverlayJoints"] if name in [model.joint(j).name for j in range(model.njnt)]]
_rec_roller_bids = set(int(model.jnt_bodyid[model.joint(name).id]) for name in _rec_intake_joints)
_rec_ball_bids = set(b for b in range(model.nbody) if model.body(b).name.startswith("ball"))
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


# Shooter efficiency: MuJoCo hands the ball less of the flywheel's speed than a real shooter does. When a ball leaves the
# flywheel its speed is multiplied by the robot's shot efficiency (from its Sim tuning), so shots match the real robot. 1.0 = off.
SHOT_EFFICIENCY = robotSettings["shotEfficiency"]
flywheelName = robotSettings["flywheelJoint"]
if flywheelName is None:
    SHOT_EFFICIENCY = 1.0
else:
    flywheelBody = model.jnt_bodyid[model.joint(flywheelName).id]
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
    # draw and save the recording
    if RECORD and len(_rec_frames) > 0:
        try:
            _rec_write_video()
        except Exception as e:
            print(f"Video failed: {e}")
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

    # save a frame for the recording
    _rec_frame_i += 1
    if RECORD and _rec_frame_i % _REC_EVERY == 0:
        _rec_lines = []
        if REC_DEBUG_OVERLAY and _rec_intake_joints:
            # commanded motor torque, and the contact torque fighting each joint
            _rec_cmd = sum(float(data.actuator(j).force[0]) for j in _rec_intake_joints)
            _rec_lines.append(f"cmd torque: {_rec_cmd:+.3f} N*m")
            for j in _rec_intake_joints:
                _rec_lines.append(f"react {j}: {float(data.joint(j).qfrc_constraint[0]):+.3f} N*m")
            # load from each ball touching the rollers; Fz positive = roller pushing the ball up
            _rec_loads = _rec_ball_roller_loads()
            if _rec_loads:
                _rec_lines.append(f"-- balls on roller: {len(_rec_loads)} --")
                _rec_ranked = sorted(_rec_loads.items(), key=lambda kv: -kv[1][0])
                for _bid, (_F, _Fz, _T) in _rec_ranked[:_REC_MAX_BALLS_SHOWN]:
                    _rec_lines.append(f"{model.body(_bid).name}: F={_F:5.1f} Fz={_Fz:+5.1f} N  tau={_T:.3f} N*m")
            else:
                _rec_lines.append("-- no ball on roller --")
        _rec_frames.append((data.qpos.copy(), _rec_lines))   # drawn into the video after the run


def printPhysicsLoad():
    # Once a second (PRINT_PHYSICS_LOAD): how long one physics step takes and which pairs of bodies have the most contacts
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
        if PRINT_PHYSICS_LOAD and timesRun % 2500 == 0:   # every ~10 s
            import psutil
            print(f"Python memory: {psutil.Process(os.getpid()).memory_info().rss / 1e6:.0f} MB  sim time: {data.time:.1f} s")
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
                if PRINT_PHYSICS_LOAD:
                    printPhysicsLoad()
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
    # true robot pose and ground speed, for AdvantageScope and the robot code's sim pose reset
    pos = data.body("chassis").xpos
    quat = data.body("chassis").xquat

    translation = Translation3d(pos[0], pos[1], pos[2])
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