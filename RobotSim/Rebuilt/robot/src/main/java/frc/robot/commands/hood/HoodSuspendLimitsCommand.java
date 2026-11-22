// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.hood;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class HoodSuspendLimitsCommand extends Command {
  /** Creates a new HoodSuspendLimitsCommand. */
  public HoodSuspendLimitsCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    System.out.println("HoodSuspendLimitsCommand : initialize");
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.suspendLimits();
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.restoreLimits();
    System.out.println("HoodSuspendLimitsCommand : end" + (interrupted ? " interrupted" : ""));
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
