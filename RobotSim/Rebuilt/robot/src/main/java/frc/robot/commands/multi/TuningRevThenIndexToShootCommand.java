// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.multi;

import edu.wpi.first.wpilibj2.command.ParallelCommandGroup;
import edu.wpi.first.wpilibj2.command.SequentialCommandGroup;
import frc.robot.commands.indexer.IndexerFeedCommand;
import frc.robot.commands.shooter.ShooterRevCommand;
import frc.robot.commands.shooter.ShooterRunAtSpeedCommand;
import frc.robot.util.constants.ShooterConstants;

// NOTE:  Consider using this command inline, rather than writing a subclass.  For more
// information, see:
// https://docs.wpilib.org/en/stable/docs/software/commandbased/convenience-features.html
public class TuningRevThenIndexToShootCommand extends SequentialCommandGroup {
  /** Creates a new RevThenIndexToShootCommand. */
  public TuningRevThenIndexToShootCommand() {
    // Add your commands in the addCommands() call, e.g.
    // addCommands(new FooCommand(), new BarCommand());
    addCommands(
      new ShooterRevCommand(),
      new ParallelCommandGroup(new IndexerFeedCommand(), new ShooterRunAtSpeedCommand(() -> ShooterConstants.TARGET_SPEED_SHOOTING.getAsDouble()))
    );
  }
}
