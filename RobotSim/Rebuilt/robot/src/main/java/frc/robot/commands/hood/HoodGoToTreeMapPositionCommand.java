// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.hood;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.GameStates.HoodMode;
import frc.robot.util.ShootOnTheMoveLogic;
import frc.robot.util.constants.HoodConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class HoodGoToTreeMapPositionCommand extends Command {
  double distance = 0;

  /** Creates a new HoodGoToTreeMapPositionCommand. */
  public HoodGoToTreeMapPositionCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.ADJUSTABLE_HOOD_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getHoodMode()) {
      distance = ShootOnTheMoveLogic.getEstimatedDistance();
      Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToPosition(Robot.ADJUSTABLE_HOOD_SUBSYSTEM.getPositionFromDistance(distance));
    }

  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    distance = ShootOnTheMoveLogic.getEstimatedDistance();
    double position = Robot.ADJUSTABLE_HOOD_SUBSYSTEM.getPositionFromDistance(distance);
    double diff = Math.abs(position - Robot.ADJUSTABLE_HOOD_SUBSYSTEM.getPosition());
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getHoodMode()) {
      Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToPosition(Robot.ADJUSTABLE_HOOD_SUBSYSTEM.getPositionFromDistance(distance));
    }
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    //Robot.ADJUSTABLE_HOOD_SUBSYSTEM.goToPosition(HoodConstants.HOOD_RETRACTED_POSITION);
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
