import sys
import ntcore
import time
import mujoco 
from wpimath.geometry import Pose3d, Rotation3d, Translation3d
print("Python: Hello Java")

#All these errors are not actual errors it is mujoco and pylance being stupid
#TODO clean up XML code to be in an xml file and not sitting in the Python

#TODO add realistic friction values to the carpet, bump, and fuel
xml = """

<mujoco>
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
        <replicate count="12" offset="0.16 0 0">
        <replicate count="30" offset="0 0.16 0">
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

model = mujoco.MjModel.from_xml_string(xml) # type: ignore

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
    inst = ntcore.NetworkTableInstance.getDefault()
    table = inst.getTable("Sim Logging Table")
    mod1Sub = table.getDoubleTopic("mod1").subscribe(0)
    mod1Pub = table.getDoubleTopic("mod1Py").publish()
    fuelPosePub = table.getStructArrayTopic("fuelPoses", Pose3d).publish()
    inst.startClient4("Python")
    inst.setServer("localhost")

    data = mujoco.MjData(model) # type: ignore
    connectionCounter = 0

    ids = collectIds()





    #This is the main "periodic" loop, no lockstep has been given yet
    #TODO implement literally anything better than a sleep timer
    while True:
        start_time = time.perf_counter()

        if(inst.isConnected() == False):
            connectionCounter += 1
            time.sleep(0.02)
        else:
            i=0
            poseArray = []
            for i in ids:
                pose = Pose3d(Translation3d(data.xpos[i]), Rotation3d())
                poseArray.append(pose)
            fuelPosePub.set(poseArray)
            connectionCounter = 0  
            mujoco.mj_step(model,data) # type: ignore   
            mujoco.mj_step(model,data) # type: ignore   
            mujoco.mj_step(model,data) # type: ignore   
            mujoco.mj_step(model,data) # type: ignore  
            mujoco.mj_step(model,data) # type: ignore  
            timer = 0
            end_time = time.perf_counter()
            timer = end_time - start_time
            if(timer < 0.02):
                time.sleep(0.02 - timer)

        if(connectionCounter > 100):    
            print("Python out")
            triggerShutdown()
            

if __name__ == "__main__":
    main()

