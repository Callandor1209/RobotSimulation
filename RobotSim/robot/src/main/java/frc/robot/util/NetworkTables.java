// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.kinematics.SwerveModulePosition;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.networktables.DoubleArraySubscriber;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import frc.robot.Robot;

/** Add your docs here. */
public class NetworkTables {
    //This class is for anything going between Python and Java, all Subscribers and Publishers go through here
    //Any variables the rest of the robot code needs should be public in this class

    DoublePublisher mod1Pub;
    DoublePublisher mod2Pub;
    DoublePublisher mod3Pub;
    DoublePublisher mod4Pub;
    DoubleSubscriber mod1Sub;
    DoublePublisher modTarget1Pub;
    DoublePublisher modTarget2Pub;
    DoublePublisher modTarget3Pub;
    DoublePublisher modTarget4Pub;

    public NetworkTables() {

        NetworkTableInstance inst = NetworkTableInstance.getDefault();
        NetworkTable table = inst.getTable("datatable");
        mod1Pub = table.getDoubleTopic("module1").publish();
        mod2Pub = table.getDoubleTopic("module2").publish();
        mod3Pub = table.getDoubleTopic("module3").publish();
        mod4Pub = table.getDoubleTopic("module4").publish();
        modTarget1Pub = table.getDoubleTopic("moduleTarget1").publish();
        modTarget2Pub = table.getDoubleTopic("moduleTarget2").publish();
        modTarget3Pub = table.getDoubleTopic("moduleTarget3").publish();
        modTarget4Pub = table.getDoubleTopic("moduleTarget4").publish();
        mod1Sub = table.getDoubleTopic("mod1Py").subscribe(0.0);
    }

    public void periodic() {
        SwerveModulePosition[] array = Robot.DRIVETRAIN_SUBSYSTEM.getState().ModulePositions;
        mod1Pub.set(array[0].angle.getDegrees());
        mod2Pub.set(array[1].angle.getDegrees());
        mod3Pub.set(array[2].angle.getDegrees());
        mod4Pub.set(array[3].angle.getDegrees());
        SwerveModuleState[] motorArray = Robot.DRIVETRAIN_SUBSYSTEM.getState().ModuleTargets;
        modTarget1Pub.set(motorArray[0].angle.getDegrees());
        modTarget2Pub.set(motorArray[1].angle.getDegrees());
        modTarget3Pub.set(motorArray[2].angle.getDegrees());
        modTarget4Pub.set(motorArray[3].angle.getDegrees());
        
    }
}
