// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.hood;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.constants.HoodConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class HoodDefaultCommand extends Command {
  /** Creates a new HoodDefaultCommand. */
  public HoodDefaultCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.ADJUSTABLE_HOOD_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToTarget();
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getMechanismOverride() == false) {
      if (Robot.FIELD_ZONES.isInTrench()) {
        Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToPosition(HoodConstants.HOOD_RETRACTED_POSITION);
      } else {
        Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToTarget();
      }
    } else {
      Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToTarget();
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
