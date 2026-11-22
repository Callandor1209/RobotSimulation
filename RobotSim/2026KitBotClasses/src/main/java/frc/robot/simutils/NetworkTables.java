// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.simutils;

import java.util.ArrayList;

import org.littletonrobotics.junction.Logger;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.networktables.DoubleArrayPublisher;
import edu.wpi.first.networktables.DoubleArraySubscriber;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StringArrayPublisher;
import edu.wpi.first.networktables.StringArraySubscriber;
import edu.wpi.first.networktables.StructSubscriber;
import frc.robot.Robot;

/** Add your docs here. */
public class NetworkTables {
    //This class is for anything going between Python and Java, all Subscribers and Publishers go through here
    //Any variables the rest of the robot code needs should be public in this class

    DoublePublisher totalTime;
    DoubleArrayPublisher steerVoltages;
    DoubleArrayPublisher driveVoltages;

    DoubleArraySubscriber steerPositions;
    DoubleArraySubscriber steerVelocities;

    DoubleArraySubscriber drivePositions;
    DoubleArraySubscriber driveVelocities;

    StructSubscriber<Pose3d> robotPosition;

    NetworkTableInstance inst = NetworkTableInstance.getDefault();
    NetworkTable table = inst.getTable("Sim Logging Table");

    private ArrayList<String> subsystemArray = new ArrayList<>();
    private StringArrayPublisher  subsystemArrayPub;

    private ArrayList<Double> gearRatioArray = new ArrayList<>();
    private DoubleArrayPublisher gearRatioPub;

    public NetworkTables() {

        subsystemArrayPub = table.getStringArrayTopic("subsystemArray").publish();
        gearRatioPub = table.getDoubleArrayTopic("gearRatioArray").publish();

        totalTime = table.getDoubleTopic("totalTime").publish();

        robotPosition = table.getStructTopic("robotPosition", Pose3d.struct).subscribe(new Pose3d());
    }

    public void periodic() {
        totalTime.set(Robot.lastLoopTime);

        inst.flush();

       subsystemArrayPub.set(subsystemArray.toArray(new String[0]));
       gearRatioPub.set(gearRatioArray.stream().mapToDouble(Double::doubleValue).toArray());

    }

    public void registerSubsystem(String name, double gearRatio){
        subsystemArray.add(name);
        gearRatioArray.add(gearRatio);
    }
}
