// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.IndexerConstants;
import frc.robot.util.ShooterConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class ShooterReverseCommand extends Command {
  /** Creates a new ShooterReverseCommand. */
  public ShooterReverseCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.SHOOTER_SUBSYSTEM, Robot.INDEXER_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    Robot.SHOOTER_SUBSYSTEM.setShooterMotorSpeed(ShooterConstants.SHOOTER_FORWARD_SPEED);
        Robot.INDEXER_SUBSYSTEM.setIndexerMotorSpeed(IndexerConstants.INDEXER_REVERSE_SPEED);
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Robot.SHOOTER_SUBSYSTEM.setShooterMotorSpeed(ShooterConstants.SHOOTER_FORWARD_SPEED);
    Robot.INDEXER_SUBSYSTEM.setIndexerMotorSpeed(IndexerConstants.INDEXER_REVERSE_SPEED);
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
        Robot.INDEXER_SUBSYSTEM.stopIndexerMotor();
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
