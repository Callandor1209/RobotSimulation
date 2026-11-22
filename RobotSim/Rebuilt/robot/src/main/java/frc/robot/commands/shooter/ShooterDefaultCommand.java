// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.shooter;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.ShootOnTheMoveLogic;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class ShooterDefaultCommand extends Command {
  double distance;

  /** Creates a new ShooterDefaultCommand. */
  public ShooterDefaultCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.SHOOTER_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.shooterAutoOn()
        && Robot.TELEOP_DASHBOARD_SUBSYSTEM.getShootOverride() == false && Robot.TELEOP_DASHBOARD_SUBSYSTEM.getBackupShoot() == false) {
      distance = ShootOnTheMoveLogic.getEstimatedDistance();
      Robot.SHOOTER_SUBSYSTEM.runShooterAtSpeed(Robot.SHOOTER_SUBSYSTEM.getShooterSpeedForDistance(distance));
    } else {
      Robot.SHOOTER_SUBSYSTEM.stopShooting();
    }
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.shooterAutoOn()
        && Robot.TELEOP_DASHBOARD_SUBSYSTEM.getShootOverride() == false && Robot.TELEOP_DASHBOARD_SUBSYSTEM.getBackupShoot() == false) {
      distance = ShootOnTheMoveLogic.getEstimatedDistance();
      Robot.SHOOTER_SUBSYSTEM.runShooterAtSpeed(Robot.SHOOTER_SUBSYSTEM.getShooterSpeedForDistance(distance));
    } else {
      Robot.SHOOTER_SUBSYSTEM.stopShooting();
    }
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
