// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.intake;

import edu.wpi.first.wpilibj2.command.ParallelDeadlineGroup;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import frc.robot.util.constants.IntakeConstants;

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class AgitateIntakeCommand extends SequentialCommandGroup {
  /** Creates a new AgitateIntakeCommand. */
  public AgitateIntakeCommand() {
    addCommands(
      new ParallelDeadlineGroup(new IntakeGoToPositionCommand(IntakeConstants.INTAKE_AGITATE_POSITION), new IntakeForwardCommand()),
      new ParallelDeadlineGroup(new IntakeExtendPivotCommand(), new IntakeForwardCommand())
    );
  }
}