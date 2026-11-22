// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.hood;

import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class HoodManualCommand extends Command {
  DoubleSupplier _power;

  /** Creates a new HoodManualCommand. */
  public HoodManualCommand(DoubleSupplier power) {
    // Use addRequirements() here to declare subsystem dependencies.
    _power = power;
    addRequirements(Robot.ADJUSTABLE_HOOD_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.setPowerManually(_power);
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.setPowerManually(_power);
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.setTargetPosition(Robot.ADJUSTABLE_HOOD_SUBSYSTEM.getPosition());
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.StopHood();
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
