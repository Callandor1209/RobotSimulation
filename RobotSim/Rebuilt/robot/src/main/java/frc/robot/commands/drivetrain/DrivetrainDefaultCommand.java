// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.drivetrain;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.AngularPositionHolder;
import frc.robot.util.constants.Constants;

public class DrivetrainDefaultCommand extends Command {

  private double targetRotation;

  /** Creates a new DrivetrainDefaultCommand. */
  public DrivetrainDefaultCommand() {
    addRequirements(Robot.DRIVETRAIN_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {

  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Rotation2d robotRotation = Robot.DRIVETRAIN_SUBSYSTEM.getPose().getRotation();
    targetRotation = robotRotation.getRadians();
    double controllerDirection = DriverStation.getAlliance().orElse(Alliance.Blue) == Alliance.Red ? 1 : -1;
    double x = Robot.DRIVER_CONTROLLER.getRawAxis(1) * controllerDirection;
    double y = Robot.DRIVER_CONTROLLER.getRawAxis(0) * controllerDirection;
    double r = Robot.DRIVER_CONTROLLER.getRawAxis(4) * -1;
    x = squareAndKeepSign(x);
    y = squareAndKeepSign(y);
    r = squareAndKeepSign(r);
    x = applyDeadband(x);
    y = applyDeadband(y);
    r = applyRotationalDeadband(r);
    double maxVelocity = Robot.DRIVETRAIN_SUBSYSTEM.getMaxVelocity();
    x = x * maxVelocity;
    y = y * maxVelocity;
    r = r * Robot.DRIVETRAIN_SUBSYSTEM.getMaxRotationalVelocity();

    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getBrownoutDrive()) {
      x *= Constants.BROWNOUT_DRIVE;
      y *= Constants.BROWNOUT_DRIVE;
      r *= Constants.BROWNOUT_DRIVE;
    } else if (Robot.CUT_POWER) {
      x *= Constants.CUT_POWER;
      y *= Constants.CUT_POWER;
      r *= Constants.CUT_POWER;
    } else if (Robot.CUT_SHOOT_POWER) {
      x *= Constants.CUT_SHOOT_POWER;
      y *= Constants.CUT_SHOOT_POWER;
      r *= Constants.CUT_SHOOT_POWER;
    }

    r = AngularPositionHolder.GetInstance().getAngularVelocity(r,
        targetRotation);

    Robot.DRIVETRAIN_SUBSYSTEM.drive(x, y, r);
  }

  private double squareAndKeepSign(double num) {
    double sign = Math.copySign(1, num);
    return num * num * sign;
  }

  private double applyDeadband(double x) {
    if (Math.abs(x) > Constants.CONTROLLER_DEADBAND_VALUE) {
      double percentage = (Math.abs(x) - Constants.CONTROLLER_DEADBAND_VALUE)
          / (1 - Constants.CONTROLLER_DEADBAND_VALUE);
      double sign = Math.copySign(1, x);
      double power = Constants.CONTROLLER_STATIC_FRICTION_BREAK * sign
          + (1 - Constants.CONTROLLER_STATIC_FRICTION_BREAK) * percentage * sign;
      return power;
    } else {
      return 0;
    }
  }

  private double applyRotationalDeadband(double x) {
    if (Math.abs(x) > Constants.CONTROLLER_DEADBAND_VALUE) {
      double percentage = (Math.abs(x) - Constants.CONTROLLER_DEADBAND_VALUE)
          / (1 - Constants.CONTROLLER_DEADBAND_VALUE);
      double sign = Math.copySign(1, x);
      double power = Constants.CONTROLLER_ROTATIONAL_STATIC_FRICTION_BREAK * sign
          + (1 - Constants.CONTROLLER_ROTATIONAL_STATIC_FRICTION_BREAK) * percentage * sign;
      return power;
    } else {
      return 0;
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