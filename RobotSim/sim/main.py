import sys
import ntcore
import time
import mujoco 
from wpimath.geometry import Pose3d, Rotation3d, Translation3d, Quaternion
from wpimath.system.plant import DCMotor
print("Python: Hello Java")

#All these errors are not actual errors it is mujoco and pylance being stupid
#TODO clean up XML code to be in an xml file and not sitting in the Python

#TODO add realistic friction values to the carpet, bump, and fuel
xml = """

<mujoco>
<include file="C:/Random Robotics Stuff/Testing/Block CAD/drivetrain.xml"/>
<include file="C:/Random Robotics Stuff/Testing/Block CAD/field.xml"/>
    <default>
        <default class="fuel">
            <geom type="sphere" size="0.0751" mass="0.215" friction="1.05 0.02 0.01"
             solref="0.012 0.5"
             solimp="0.85 0.92 0.012 0.5 2"
             condim="6"
             margin="0.001"/>
        </default>
    </default>
    <worldbody>
        <replicate count="100" offset="0.02 0.01 0.3">
        <body name="ball" pos="8 4 6" euler="0 0 0">
            <joint type="free"/>
            <geom class="fuel"></geom>
        </body>
        </replicate>
    </worldbody>
<option timestep="0.004" integrator="implicitfast"/>
    
</mujoco>
"""

model = mujoco.MjModel.from_xml_string(xml) # type: ignore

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

inst.startClient4("Python")
inst.setServer("localhost")

data = mujoco.MjData(model) # type: ignore

def triggerShutdown():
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





def  main():
    connectionCounter = 0

    ids = collectIds()

    timesRun = 0    

    previousLoopTime = 0


    x = 0

    #This is the main "periodic" loop, no lockstep has been given yet
    while True:
        timesRun += 1
        start_time = time.perf_counter()

        if(inst.isConnected() == False):
            connectionCounter += 1
            time.sleep(0.02)
        else:
            connectionCounter = 0  
            if(x > 4):
                poseArray = []
                for i in ids:
                    pose = Pose3d(Translation3d(data.xpos[i]), Rotation3d())
                    poseArray.append(pose)
                fuelPosePub.set(poseArray)
                x = 0
            x += 1
            logSwerveModules()
            mujoco.mj_step(model,data) # type: ignore 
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
    steerModuleNameArray = ["steerFl", "steerFr", "steerBl", "steerBr"]
    driveModuleNameArray = ["driveFl", "driveFr", "driveBl", "driveBr"]

    steerPosArray = []
    steerVelArray = []
    drivePosArray = []
    driveVelArray = []
    i = 0

    steerVolts = steerVoltages.get()
    driveVolts = driveVoltages.get()


    for module in steerModuleNameArray:
        steerPos = data.joint(steerModuleNameArray[i]).qpos[0]
        steerPosArray.append(steerPos)
        steerVel = data.joint(steerModuleNameArray[i]).qvel[0]
        steerVelArray.append(steerVel)
        current = DCMotor.krakenX60(1).current(steerVel * 21.4286, steerVolts[i])
        current = max(-40, min(40, current))
        torque = DCMotor.krakenX60(1).torque(current)
        data.actuator(steerModuleNameArray[i]).ctrl = torque
        drivePos = data.joint(driveModuleNameArray[i]).qpos[0]
        drivePosArray.append(drivePos)
        driveVel = data.joint(driveModuleNameArray[i]).qvel[0]
        driveVelArray.append(driveVel)
        current = DCMotor.krakenX60(1).current(driveVel * 6.75, driveVolts[i])
        current = max(-60, min(60, current))
        torque = DCMotor.krakenX60(1).torque(current)
        data.actuator(driveModuleNameArray[i]).ctrl = torque
        i += 1
    
    steerPositions.set(steerPosArray)
    steerVelocities.set(steerVelArray)
    drivePositions.set(drivePosArray)
    driveVelocities.set(driveVelArray)

    #print(steerPosArray[0])

    pos = data.body("chassis").xpos
    quat = data.body("chassis").xquat

    translation = Translation3d(pos[0], pos[1], pos[2])
    rotation = Rotation3d(Quaternion(quat[0], quat[1], quat[2], quat[3]))

    pose = Pose3d(translation,rotation)
    robotPosition.set(pose)

            

if __name__ == "__main__":
    main()

