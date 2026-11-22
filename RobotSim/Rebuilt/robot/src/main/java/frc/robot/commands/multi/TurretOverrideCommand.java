// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.multi;

import edu.wpi.first.wpilibj2.command.ParallelCommandGroup;
import frc.robot.Robot;
import frc.robot.commands.hood.HoodGoToPositionCommand;
import frc.robot.commands.shooter.ShooterRunAtSpeedCommand;
import frc.robot.commands.turret.TurretGoToAngleCommand;
import frc.robot.util.constants.ShooterConstants;
import frc.robot.util.constants.TurretConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class TurretOverrideCommand extends ParallelCommandGroup {
  /** Creates a new turretOverrideCommand. */
  public TurretOverrideCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addCommands(
        new ShooterRunAtSpeedCommand(
            () -> Robot.SHOOTER_SUBSYSTEM.getShooterSpeedForDistance(ShooterConstants.DISTANCE_OVERRIDE)),
        new HoodGoToPositionCommand(
            () -> Robot.ADJUSTABLE_HOOD_SUBSYSTEM.getPositionFromDistance(ShooterConstants.DISTANCE_OVERRIDE)),
        new TurretGoToAngleCommand(TurretConstants.TURRET_OVERRIDE_POSITION));

  }
}
