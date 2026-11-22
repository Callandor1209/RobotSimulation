// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.intake;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.constants.IntakeConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class IntakePivotDefaultCommand extends Command {
  /** Creates a new IntakeDefaultCommand. */
  public IntakePivotDefaultCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.INTAKE_PIVOT_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    if (Robot.INTAKE_PIVOT_SUBSYSTEM.isIntakeExtended() && Robot.INTAKE_ROLLER_SUBSYSTEM.isIntaking()) {
      Robot.INTAKE_PIVOT_SUBSYSTEM.setIntakePivotMotorPower(IntakeConstants.DOWN_INTAKE_FEEDFORWARD_POWER);
    } else {
      Robot.INTAKE_PIVOT_SUBSYSTEM.goToTargetPosition();
    }
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    if (Robot.INTAKE_PIVOT_SUBSYSTEM.isIntakeExtended() && Robot.INTAKE_ROLLER_SUBSYSTEM.isIntaking()) {
      Robot.INTAKE_PIVOT_SUBSYSTEM.setIntakePivotMotorPower(IntakeConstants.DOWN_INTAKE_FEEDFORWARD_POWER);
    } else {
      Robot.INTAKE_PIVOT_SUBSYSTEM.goToTargetPosition();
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
