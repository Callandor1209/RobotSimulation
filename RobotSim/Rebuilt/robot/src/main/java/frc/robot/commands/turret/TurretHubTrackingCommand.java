// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.turret;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.Field.FieldMeasurements;
import frc.robot.util.constants.IntakeConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class TurretHubTrackingCommand extends Command {
  /** Creates a new TurretHubTracking. */
  public TurretHubTrackingCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.TURRET_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    Robot.TURRET_SUBSYSTEM.goToAngle(Robot.TURRET_SUBSYSTEM.calculateGoalTrackingAngle());
    System.out.println("turret hub tracking: init");
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.isTurretOn()
       && canIntakeWork()
        && Robot.TELEOP_DASHBOARD_SUBSYSTEM.getBackupShoot() == false) {
      if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getTurretOverride()) {
        if (null != Robot.TELEOP_DASHBOARD_SUBSYSTEM.getTurretMode())
          switch (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getTurretMode()) {
            case FEED -> Robot.TURRET_SUBSYSTEM
                .goToAngle(Robot.TURRET_SUBSYSTEM.calculateGoToGyroAngle(FieldMeasurements.getWallRotation()));
            case GOAL -> Robot.TURRET_SUBSYSTEM.goToAngle(Robot.TURRET_SUBSYSTEM.calculateGoalTrackingAngle());
            case NONE -> Robot.TURRET_SUBSYSTEM.goToTargetAngle();
            default -> {
            }
          }
      } else {
        Robot.TURRET_SUBSYSTEM.goToAngle(Robot.TURRET_SUBSYSTEM.calculateTrackingAngleSOTM());
      }
    }
  }

  private boolean canIntakeWork() {
    boolean distance = Robot.INTAKE_PIVOT_SUBSYSTEM.getIntakePivotMotorPosition() > IntakeConstants.TURRET_MOVE;
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getIntakeExtend()) return true;
    return distance;
  }


  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    System.out.println("turret go to angle: end");
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
