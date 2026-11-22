// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.intake;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.constants.IntakeConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class IntakeForwardCommand extends Command {
  /** Creates a new IntakeForwardCommand. */
  public IntakeForwardCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.INTAKE_ROLLER_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    //\\Robot.INTAKE_ROLLER_SUBSYSTEM.setIntakeMotorSpeed(IntakeConstants.INTAKE_FORWARD_SPEED);
    Robot.INTAKE_ROLLER_SUBSYSTEM.intakeSpeedScale();
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Robot.INTAKE_ROLLER_SUBSYSTEM.intakeSpeedScale();
    //Robot.INTAKE_ROLLER_SUBSYSTEM.setIntakeMotorSpeed(IntakeConstants.INTAKE_FORWARD_SPEED);
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    Robot.INTAKE_ROLLER_SUBSYSTEM.stopIntakeMotor();
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
