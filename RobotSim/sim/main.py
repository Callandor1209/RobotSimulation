import sys
import ntcore
import time
import mujoco 
from wpimath.geometry import Pose3d, Rotation3d, Translation3d
print("Python: Hello Java")

#All these errors are not actual errors it is mujoco and pylance being stupid
#TODO clean up XML code to be in an xml file and not sitting in the Python
xml = """
<mujoco>
<include file="C:/Random Robotics Stuff/Testing/Block CAD/field.xml"/>
    <default>
        <default class="fuel">
            <geom type="sphere" size="0.0751" mass="0.215" friction="1.05 0.02 0.01"
             solref="0.012 0.2"
             solimp="0.85 0.92 0.012 0.5 2"
             condim="6"
             margin="0.001"/>
        </default>
    </default>
    <worldbody>
        <body name="ball1" pos="8 3 2" euler="0 0 0">
            <joint type="free"/>
            <geom class="fuel"></geom>
        </body>
        <body name="ball2" pos="4.63 4.03 10" euler="0 0 0">
                <joint type="free"/>
            <geom class="fuel"></geom>
        </body>
        <body name="ball3" pos="8 3.02 6" euler="0 0 0">
            <joint type="free"/>
            <geom class="fuel"></geom>
        </body>
        <body name="ball4" pos="4.63 4.03 11" euler="0 0 0">
            <joint type="free"/>
            <geom class="fuel"></geom>
        </body>
    </worldbody>
    
</mujoco>
"""

def triggerShutdown():
    sys.exit(0)

def  main():
    inst = ntcore.NetworkTableInstance.getDefault()
    table = inst.getTable("datatable")
    mod1Sub = table.getDoubleTopic("mod1").subscribe(0)
    mod1Pub = table.getDoubleTopic("mod1Py").publish()
    fuelPosePub = table.getStructArrayTopic("fuelPoses", Pose3d).publish()
    inst.startClient4("Python")
    inst.setServer("localhost")




    
    model = mujoco.MjModel.from_xml_string(xml) # type: ignore
    ball1id = model.body("ball1").id
    ball2id = model.body("ball2").id
    ball3id = model.body("ball3").id
    ball4id = model.body("ball4").id
    data = mujoco.MjData(model) # type: ignore
    connectionCounter = 0




    #This is the main "periodic" loop, no lockstep has been given yet
    #TODO implement literally anything better than a sleep timer
    while True:
        if(inst.isConnected() == False):
            connectionCounter += 1
            time.sleep(0.02)
        else:
            ball1Pose = Pose3d(Translation3d(data.xpos[ball1id]), Rotation3d())
            ball2Pose = Pose3d(Translation3d(data.xpos[ball2id]), Rotation3d())
            ball3Pose = Pose3d(Translation3d(data.xpos[ball3id]), Rotation3d())
            ball4Pose = Pose3d(Translation3d(data.xpos[ball4id]), Rotation3d())
            fuelPosePub.set([ball1Pose, ball2Pose,ball3Pose,ball4Pose])
            connectionCounter = 0  
            mujoco.mj_step(model,data) # type: ignore
            time.sleep(0.001)
        if(connectionCounter > 100):    
            print("Python out")
            triggerShutdown()
            

if __name__ == "__main__":
    main()
