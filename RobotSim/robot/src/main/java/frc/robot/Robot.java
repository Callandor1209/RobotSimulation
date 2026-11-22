// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import java.io.IOException;
import java.sql.Time;

import org.littletonrobotics.junction.LoggedRobot;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.networktables.NT4Publisher;
import org.littletonrobotics.junction.wpilog.WPILOGWriter;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.Utils;
import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.simulation.SimHooks;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.button.CommandGenericHID;
import edu.wpi.first.wpilibj2.command.button.CommandPS5Controller;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.DrivetrainDefaultCommand;
import frc.robot.commands.IntakeForwardCommand;
import frc.robot.commands.IntakeReverseCommand;
import frc.robot.commands.ShooterDefaultCommand;
import frc.robot.commands.ShooterForwardCommand;
import frc.robot.commands.ShooterReverseCommand;
import frc.robot.subsystems.DrivetrainSubsystem;
import frc.robot.subsystems.IndexerSubsystem;
import frc.robot.subsystems.IntakeRollerSubsystem;
import frc.robot.subsystems.ShooterSubsystem;
import frc.robot.util.Logging;
import frc.robot.util.NetworkTables;
import frc.robot.util.TunerConstants;

public class Robot extends LoggedRobot {
  private Command m_autonomousCommand;


  public static final CANBus CAN = new CANBus("canivore");
  public static final SwerveRequest.SwerveDriveBrake SWERVE_REQUEST_BRAKE = new SwerveRequest.SwerveDriveBrake();
  public static final DrivetrainSubsystem DRIVETRAIN_SUBSYSTEM = TunerConstants.createDrivetrain();
  public static final IntakeRollerSubsystem INTAKE_ROLLER_SUBSYSTEM = new IntakeRollerSubsystem();
  public static final ShooterSubsystem SHOOTER_SUBSYSTEM = new ShooterSubsystem();
  public static final IndexerSubsystem INDEXER_SUBSYSTEM = new IndexerSubsystem();

  //public static final CommandXboxController DRIVER_CONTROLLER = new CommandXboxController(0);
  public static final CommandPS5Controller DRIVER_CONTROLLER = new CommandPS5Controller(0);
    public static final SwerveRequest.FieldCentric SWERVE_REQUEST_DRIVE = new SwerveRequest.FieldCentric().withDeadband(DRIVETRAIN_SUBSYSTEM.getMaxVelocity() * 0.05).withRotationalDeadband(DRIVETRAIN_SUBSYSTEM.getMaxRotationalVelocity() * 0.05)
      .withDriveRequestType(DriveRequestType.OpenLoopVoltage); // Use open-loop control for drive motors

  public static boolean CUT_POWER = false;
  public static NetworkTables NETWORK_TABLES;
  public static Logging LOGGING;



  private double startTime;
  private double endTime = 0.0;

  public double timesRun = 0;

  public Timer periodicTimer = new Timer();

  public static double lastLoopTime = 0;
  public Robot() {

    super(0.004);
    

      if(isSimulation()){
      ProcessBuilder pb = new ProcessBuilder("py", "-u", "C:\\RobotSimulation\\RobotSim\\sim\\main.py").inheritIO();
      try {
        pb.start();
        // int exitCode = pb.start().waitFor();
        // if(exitCode != 0){
        //   System.out.println("The simulation failed to start");
        // }
        System.out.println("Java: Hello Python");
        NETWORK_TABLES = new NetworkTables();
        LOGGING = new Logging();
      } catch (IOException e) {
        e.printStackTrace();
        System.out.println("Failed");
      }

    }
      periodicTimer.start();

    Logger.recordMetadata("ProjectName", "MyProject"); // Set a metadata value


    if (isReal()) {
      Logger.addDataReceiver(new NT4Publisher());
      Logger.addDataReceiver(new WPILOGWriter("/home/lvuser/logs/ak"));
    } else {
      Logger.addDataReceiver(new NT4Publisher());
    }
    Logger.start(); // Start logging! No more data receivers, replay sources, or metadata values may
                    // be added.

            if (Utils.isSimulation()) {
              //setUseTiming(false);
            DRIVETRAIN_SUBSYSTEM.startSimThread();
        }

    configureDriverBindings();

  }

  public void configureDriverBindings(){
    // DRIVER_CONTROLLER.rightTrigger().whileTrue(new InstantCommand(() -> Robot.CUT_POWER = true));
    // DRIVER_CONTROLLER.rightTrigger().whileFalse(new InstantCommand(() -> Robot.CUT_POWER = false));
    // DRIVER_CONTROLLER.a().whileTrue(new IntakeReverseCommand());
    // DRIVER_CONTROLLER.rightBumper().whileTrue(new IntakeForwardCommand());
    // DRIVETRAIN_SUBSYSTEM.setDefaultCommand(new DrivetrainDefaultCommand());

    DRIVER_CONTROLLER.R2().whileTrue(new InstantCommand(() -> Robot.CUT_POWER = true));
    DRIVER_CONTROLLER.R2().whileFalse(new InstantCommand(() -> Robot.CUT_POWER = false));
    DRIVER_CONTROLLER.cross().whileTrue(new IntakeReverseCommand());
    DRIVER_CONTROLLER.L1().whileTrue(new IntakeForwardCommand());
    DRIVER_CONTROLLER.R1().whileTrue(new ShooterForwardCommand());
    DRIVER_CONTROLLER.circle().whileTrue(new ShooterReverseCommand());
    DRIVETRAIN_SUBSYSTEM.setDefaultCommand(new DrivetrainDefaultCommand());
    SHOOTER_SUBSYSTEM.setDefaultCommand(new ShooterDefaultCommand());
  }

  @Override
  public void robotPeriodic() {
    lastLoopTime = periodicTimer.get();
    periodicTimer.restart();
    timesRun++;
    //System.out.println("Java times run: " + timesRun);
    CommandScheduler.getInstance().run();
    LOGGING.periodic();
    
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
