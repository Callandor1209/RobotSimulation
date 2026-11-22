// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;
import com.pathplanner.lib.config.PIDConstants;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.controllers.PPHolonomicDriveController;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.commands.drivetrain.AutoDriveCommandPath;
import frc.robot.commands.drivetrain.DriveBackwardAutoCommand;
import frc.robot.commands.drivetrain.DriveForwardAutoCommand;
import frc.robot.commands.drivetrain.DrivetrainAgitateCommand;
import frc.robot.commands.hood.HoodGoToSOTMAngle;
import frc.robot.commands.hood.HoodRetractCommand;
import frc.robot.commands.intake.IntakeAgitateOnlyCommand;
import frc.robot.commands.intake.IntakeExtendPivotCommand;
import frc.robot.commands.intake.IntakeForwardCommand;
import frc.robot.commands.intake.IntakeRollerAgitateCommand;
import frc.robot.commands.multi.RevThenIndexToShootCommand;
import frc.robot.commands.shooter.ShooterRevCommand;
import frc.robot.commands.turret.TurretGoToAngleCommand;
import frc.robot.commands.turret.TurretHubTrackingCommand;
import frc.robot.commands.turret.TurretPointToWallCommand;

public class PathPlannerConfigurator extends SubsystemBase {
  /** Creates a new PathPlannerConfigurator. */
  public PathPlannerConfigurator() {

    NamedCommands.registerCommand("Intake Command", new IntakeForwardCommand());
    NamedCommands.registerCommand("Shoot Command", new RevThenIndexToShootCommand());
    NamedCommands.registerCommand("Shooter Rev Command", new ShooterRevCommand());
    NamedCommands.registerCommand("Extend Intake Command", new IntakeExtendPivotCommand());
    NamedCommands.registerCommand("Hood Retract Command", new HoodRetractCommand());
    NamedCommands.registerCommand("Drive into corner", new DriveForwardAutoCommand());
    NamedCommands.registerCommand("Agitate Intake Command", new IntakeAgitateOnlyCommand());
    NamedCommands.registerCommand("Agitate Intake Rollers Command", (new IntakeAgitateOnlyCommand()).alongWith(new IntakeRollerAgitateCommand()));
    NamedCommands.registerCommand("Turret Lock", new TurretGoToAngleCommand(-150)); // Angle the turret goes to for not getting stuff stuck
    NamedCommands.registerCommand("Turret Lock Right", new TurretGoToAngleCommand(-72)); // Angle the turret goes to for not getting stuff stuck
    NamedCommands.registerCommand("Turret Lock Left", new TurretGoToAngleCommand(71)); // Angle the turret goes to for not getting stuff stuck
    NamedCommands.registerCommand("Turret Track", new TurretHubTrackingCommand());
    NamedCommands.registerCommand("Turret Track", new TurretHubTrackingCommand());
    NamedCommands.registerCommand("Drivetrain Agitate Command", new DrivetrainAgitateCommand());
    NamedCommands.registerCommand("Drive Forward Command", new DriveForwardAutoCommand());
    NamedCommands.registerCommand("Drive Backward Command", new DriveBackwardAutoCommand());
    NamedCommands.registerCommand("Target Wall Command", new TurretPointToWallCommand());
    NamedCommands.registerCommand("Hood Go To Position Command", new HoodGoToSOTMAngle());

    NamedCommands.registerCommand("Crazy Drive Command", new AutoDriveCommandPath());

    

    RobotConfig config;
    try {
      config = RobotConfig.fromGUISettings();
      AutoBuilder.configure(
          Robot.DRIVETRAIN_SUBSYSTEM::getWPIEstimatorPose, // Robot pose supplier
          Robot.DRIVETRAIN_SUBSYSTEM::resetPoseAll, // Method to reset odometry (will be called if your auto has a starting
                                                 // pose)
          Robot.DRIVETRAIN_SUBSYSTEM::getSpeeds, // ChassisSpeeds supplier. MUST BE ROBOT RELATIVE
          (speeds, feedforwards) -> Robot.DRIVETRAIN_SUBSYSTEM.pathplannerDrive(speeds, feedforwards),
          // Method that will drive the robot given ROBOT RELATIVE] ChassisSpeeds. Also
          // optionally outputs individual module feedforwards
          new PPHolonomicDriveController( // PPHolonomicController is the built in path following controller for
                                          // holonomic drive trains
              new PIDConstants(5.0, 0.0, 0.0), // Translation PID constants
              new PIDConstants(5.0, 0.0, 0.0) // Rotation PID constants
          ),
          config, // The robot configuration
          () -> {
            // Boolean supplier that controls when the path will be mirrored for the
            // redalliance This will flip the path being followed to the red side of the
            // field THE ORIGIN WILL REMAIN ON THE BLUE SIDE
            var alliance = DriverStation.getAlliance();
            if (alliance.isPresent()) {
              return alliance.get() == DriverStation.Alliance.Red;
            }
            return false;
          },
          Robot.DRIVETRAIN_SUBSYSTEM // Reference to this subsystem to set requirements
      );
    } catch (Exception ex) {
      DriverStation.reportError("PathPlanner failed to configure", ex.getStackTrace());
    }

  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
  }
}
