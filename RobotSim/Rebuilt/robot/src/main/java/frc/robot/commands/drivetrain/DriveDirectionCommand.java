// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.drivetrain;

import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class DriveDirectionCommand extends Command {

  ChassisSpeeds robotRelativeSpeeds = new ChassisSpeeds();
  String _direction = "F";
  double _speed = 0;

  /** Creates a new DriveDirectionCommand. */
  public DriveDirectionCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.DRIVETRAIN_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    _speed = Robot.TELEOP_DASHBOARD_SUBSYSTEM.getAutoDriveSpeed();
    _direction = Robot.TELEOP_DASHBOARD_SUBSYSTEM.getAutoDriveDirection();
    switch (_direction) {
      case "F":
        robotRelativeSpeeds = new ChassisSpeeds(_speed, 0, 0);
        break;
      case "B":
        robotRelativeSpeeds = new ChassisSpeeds(-_speed, 0, 0);
        break;
      case "L":
        robotRelativeSpeeds = new ChassisSpeeds(0, _speed, 0);
        break;
      case "R":
        robotRelativeSpeeds = new ChassisSpeeds(0, -_speed, 0);
        break;
      default:
        throw new IllegalArgumentException("Invalid direction");
    }
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Robot.DRIVETRAIN_SUBSYSTEM.driveAutoWithFeedforwardRR(robotRelativeSpeeds);
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    Robot.DRIVETRAIN_SUBSYSTEM.drive(0, 0, 0);
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
