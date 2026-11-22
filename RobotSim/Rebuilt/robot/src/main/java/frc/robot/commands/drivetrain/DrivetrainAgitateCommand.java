// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.drivetrain;


import org.littletonrobotics.junction.Logger;

import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.constants.IntakeConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class DrivetrainAgitateCommand extends Command {
  /** Creates a new DrivetrainAgitateCommand. */
  private Timer _timeoutTimer = new Timer();
  private double _timerValue;
  private ChassisSpeeds _speeds;
  private boolean _isX;
  public DrivetrainAgitateCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.DRIVETRAIN_SUBSYSTEM);
    _timeoutTimer.start();
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    _timeoutTimer.restart();
    _speeds = new ChassisSpeeds();
    _isX = false;
    Robot.DRIVETRAIN_SUBSYSTEM.driveAutoWithFeedforward(_speeds, 0, _isX);
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    _timerValue = _timeoutTimer.get() % 1;
    Logger.recordOutput("Number", _timerValue);
    Robot.DRIVETRAIN_SUBSYSTEM.driveAutoWithFeedforward(_speeds, 0, _isX);
    if (_timerValue < .25) {
        _speeds = new ChassisSpeeds(0,0.10,0);
        _isX = false;
        return;
    }
    if (_timerValue < .5 && _timerValue >= 0.25) {
        _speeds = new ChassisSpeeds(-0.10,0,0);
        _isX = true;
        return;
    }
    if (_timerValue < .75 && _timerValue >= 0.5) {
        _speeds = new ChassisSpeeds(0.10,0,0);
        _isX = true;
        return;
    }
    if (_timerValue >= 0.75) {
        _speeds = new ChassisSpeeds(0,-0.10,0);
        _isX = false;
        return;
    }
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    Robot.DRIVETRAIN_SUBSYSTEM.driveAutoWithFeedforward(new ChassisSpeeds(0,0,0), 0, _isX);
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
