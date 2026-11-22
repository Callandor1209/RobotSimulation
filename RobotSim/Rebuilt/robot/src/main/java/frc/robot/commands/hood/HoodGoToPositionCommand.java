// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.hood;

import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.constants.HoodConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class HoodGoToPositionCommand extends Command {
  private DoubleSupplier _targetPosition;
  private Timer _timeoutTimer = new Timer();

  /** Creates a new HoodGoToAngleCommand. */
  public HoodGoToPositionCommand(DoubleSupplier position) {
    // Use addRequirements() here to declare subsystem dependencies.
    _targetPosition = position;
    addRequirements(Robot.ADJUSTABLE_HOOD_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToPosition(_targetPosition.getAsDouble());
    // _timeoutTimer.restart();
    // Logger.recordOutput("Command/HoodGoToAngleCommand timedOut", false);
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToPosition(_targetPosition.getAsDouble());
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    //Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToPosition(HoodConstants.HOOD_RETRACTED_POSITION);
    Robot.ADJUSTABLE_HOOD_SUBSYSTEM.StopHood();
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {

    /*
     * double hoodDiff = Math.abs(Robot.ADJUSTABLE_HOOD_SUBSYSTEM.getAngle() -
     * _targetAngle);
     * boolean timedOut =
     * _timeoutTimer.hasElapsed(HoodConstants.TIMEOUT_AFTER_SECONDS);
     * if (hoodDiff <= HoodConstants.IS_AT_SETPOINT_BUFFER || timedOut) {
     * Logger.recordOutput("Command/HoodGoToAngleCommand timedOut", timedOut);
     * Logger.recordOutput("Command/HoodGoToAngleCommand duration",
     * _timeoutTimer.get());
     * return true;
     * }
     */

    return false;
  }
}
