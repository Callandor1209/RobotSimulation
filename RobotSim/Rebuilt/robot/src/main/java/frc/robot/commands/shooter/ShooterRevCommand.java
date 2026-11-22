// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.shooter;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.ShootOnTheMoveLogic;
import frc.robot.util.constants.ShooterConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class ShooterRevCommand extends Command {
  double distance = 0;
  double speed = 0;
  Timer timer = new Timer();

  /** Creates a new ShooterRevCommand. */
  public ShooterRevCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.SHOOTER_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    timer.start();
    timer.reset();
    distance = ShootOnTheMoveLogic.getEstimatedDistance();
    speed = Robot.SHOOTER_SUBSYSTEM.getShooterSpeedForDistance(distance);
    Robot.SHOOTER_SUBSYSTEM.runShooterAtSpeed(speed);
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    distance = ShootOnTheMoveLogic.getEstimatedDistance();
    speed = Robot.SHOOTER_SUBSYSTEM.getShooterSpeedForDistance(distance);
    Robot.SHOOTER_SUBSYSTEM.runShooterAtSpeed(speed);
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    //Robot.SHOOTER_SUBSYSTEM.stop();
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return (Math.abs(speed - Robot.SHOOTER_SUBSYSTEM.getRPS()) < ShooterConstants.IS_AT_TARGET_SPEED_BUFFER);
  }
}
