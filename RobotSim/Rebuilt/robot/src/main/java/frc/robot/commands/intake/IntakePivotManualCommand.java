// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.intake;

import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class IntakePivotManualCommand extends Command {
  /** Creates a new IntakePivotManualCommand. */

  private DoubleSupplier _speed;

  public IntakePivotManualCommand(DoubleSupplier speed) {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.INTAKE_PIVOT_SUBSYSTEM);
    this._speed = speed;
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    Robot.INTAKE_PIVOT_SUBSYSTEM.setIntakePivotMotorPower(_speed.getAsDouble());
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Robot.INTAKE_PIVOT_SUBSYSTEM.setIntakePivotMotorPower(_speed.getAsDouble());
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    Robot.INTAKE_PIVOT_SUBSYSTEM.setIntakePivotMotorPower(0);
    Robot.INTAKE_PIVOT_SUBSYSTEM.setTargetPosition(Robot.INTAKE_PIVOT_SUBSYSTEM.getIntakePivotMotorPosition());
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
