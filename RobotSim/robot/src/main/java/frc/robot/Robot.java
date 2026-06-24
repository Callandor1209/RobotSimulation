// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import java.io.IOException;
import java.util.function.DoubleSupplier;

import org.littletonrobotics.junction.LoggedRobot;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.networktables.NT4Publisher;
import org.littletonrobotics.junction.wpilog.WPILOGWriter;
import org.opencv.dnn.Net;

import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;

import edu.wpi.first.math.kinematics.SwerveModulePosition;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.DrivetrainDefaultCommand;
import frc.robot.subsystems.DrivetrainSubsystem;
import frc.robot.util.TunerConstants;

public class Robot extends LoggedRobot {
  private Command m_autonomousCommand;

  DoublePublisher mod1Pub;
  DoubleSubscriber mod1Sub;


  public static final SwerveRequest.FieldCentric SWERVE_REQUEST_DRIVE = new SwerveRequest.FieldCentric()
    .withDriveRequestType(DriveRequestType.OpenLoopVoltage); // Use open-loop control for drive motors
  public static final SwerveRequest.SwerveDriveBrake SWERVE_REQUEST_BRAKE = new SwerveRequest.SwerveDriveBrake();
  public static final DrivetrainSubsystem DRIVETRAIN_SUBSYSTEM = TunerConstants.createDrivetrain();

  public static final CommandXboxController DRIVER_CONTROLLER = new CommandXboxController(0);

  public Robot() {

      if(isSimulation()){
      ProcessBuilder pb = new ProcessBuilder("py", "-u", "C:\\RobotSimulation\\RobotSim\\sim\\main.py").inheritIO();
      try {
        pb.start();
        // int exitCode = pb.start().waitFor();
        // if(exitCode != 0){
        //   System.out.println("The simulation failed to start");
        // }
        System.out.println("Java: Hello Python");
      } catch (IOException e) {
        // TODO Auto-generated catch block
        e.printStackTrace();
        System.out.println("Failed");
      }
    }

    Logger.recordMetadata("ProjectName", "MyProject"); // Set a metadata value


    if (isReal()) {
      Logger.addDataReceiver(new NT4Publisher());
      Logger.addDataReceiver(new WPILOGWriter("/home/lvuser/logs/ak"));
    } else {
      Logger.addDataReceiver(new NT4Publisher());
    }
    Logger.start(); // Start logging! No more data receivers, replay sources, or metadata values may
                    // be added.

    configureDriverBindings();

    NetworkTableInstance inst = NetworkTableInstance.getDefault();
    NetworkTable table = inst.getTable("datatable");
    mod1Pub = table.getDoubleTopic("mod1").publish();
    mod1Sub = table.getDoubleTopic("mod1Py").subscribe(0.0);

  }

  public void configureDriverBindings(){
    DRIVETRAIN_SUBSYSTEM.setDefaultCommand(new DrivetrainDefaultCommand());
  }

  @Override
  public void robotPeriodic() {
    CommandScheduler.getInstance().run();
    SwerveModulePosition[] array = DRIVETRAIN_SUBSYSTEM.getState().ModulePositions;
    mod1Pub.set(array[1].angle.getDegrees());
    System.out.println("Java: " + mod1Sub.get());

  }

  @Override
  public void disabledInit() {
  }

  @Override
  public void disabledPeriodic() {
  }

  @Override
  public void disabledExit() {
  }

  @Override
  public void autonomousInit() {
    if (m_autonomousCommand != null) {
      CommandScheduler.getInstance().schedule(m_autonomousCommand);
    }
  }

  @Override
  public void autonomousPeriodic() {
  }

  @Override
  public void autonomousExit() {
  }

  @Override
  public void teleopInit() {
    if (m_autonomousCommand != null) {
      m_autonomousCommand.cancel();
    }
  }

  @Override
  public void teleopPeriodic() {
  }

  @Override
  public void teleopExit() {
  }

  @Override
  public void testInit() {
    CommandScheduler.getInstance().cancelAll();
  }

  @Override
  public void testPeriodic() {
  }

  @Override
  public void testExit() {
  }
}
