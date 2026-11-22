// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.turret;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class TurretGoToAngleCommand extends Command {
  private double _target = 0;

  /** Creates a new TurretGoToAngleCommand. */
  public TurretGoToAngleCommand(double angle) {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.TURRET_SUBSYSTEM);
    _target = angle;
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    Robot.TURRET_SUBSYSTEM.goToAngle(_target);
    System.out.println("turret go to angle: init");
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Robot.TURRET_SUBSYSTEM.goToAngle(_target);
    System.out.println("turret go to angle: execute");
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    System.out.println("turret go to angle: end");
    Robot.TURRET_SUBSYSTEM.StopTurret();
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
