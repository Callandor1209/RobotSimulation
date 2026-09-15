// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import org.littletonrobotics.junction.Logger;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.kinematics.SwerveModulePosition;
import frc.robot.Robot;

/** Add your docs here. */
public class Logging {

    //This is the class where all logging to advantage scope occurs in the periodic funciton
    //TODO Get rid of this class (maybe) because every thing can be handled on the Python side by directly sending Pose3Ds over NT
    public Logging(){

    }

    public void periodic(){
        SwerveModulePosition[] array = Robot.DRIVETRAIN_SUBSYSTEM.getState().ModulePositions;
        Logger.recordOutput("DrivetrainSubsystem/Wheels/Module 1",new Pose3d(0.25,0.25,0.043, new Rotation3d(0,0, array[0].angle.getRadians())) );
        Logger.recordOutput("DrivetrainSubsystem/Wheels/Module 2",new Pose3d(0.25,-0.25,0.043, new Rotation3d(0,0, array[1].angle.getRadians())) );
        Logger.recordOutput("DrivetrainSubsystem/Wheels/Module 3",new Pose3d(-0.25,0.25,0.043, new Rotation3d(0,0, array[2].angle.getRadians())) );
        Logger.recordOutput("DrivetrainSubsystem/Wheels/Module 4",new Pose3d(-0.25,-0.25,0.043, new Rotation3d(0,0, array[3].angle.getRadians() )) );
        Logger.recordOutput("Robot/Intake",new Pose3d(0,0,0, new Rotation3d()));
    }
}
