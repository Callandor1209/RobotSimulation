// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.climber;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class ClimberManualCommand extends Command {
  /** Creates a new ClimberManualCommand. */
  private double _speed;

  public ClimberManualCommand(double speed) {
    _speed = speed;
    addRequirements(Robot.CLIMBER_SUBSYSTEM);
    // Use addRequirements() here to declare subsystem dependencies.
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    Robot.CLIMBER_SUBSYSTEM.setManually(_speed);
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    Robot.CLIMBER_SUBSYSTEM.stop();
    Robot.CLIMBER_SUBSYSTEM.setTargetPosition(Robot.CLIMBER_SUBSYSTEM.getPosition());
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
