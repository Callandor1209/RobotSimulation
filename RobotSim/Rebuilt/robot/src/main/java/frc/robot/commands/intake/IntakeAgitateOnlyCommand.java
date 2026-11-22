// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.intake;

import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;
import frc.robot.util.constants.IntakeConstants; 

/* You should consider using the more terse Command factories API instead https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#defining-commands */
public class IntakeAgitateOnlyCommand extends Command {
  /** Creates a new IntakeGoToPositionCommand. */
    private Timer _timeoutTimer = new Timer();


  public IntakeAgitateOnlyCommand() {
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.INTAKE_PIVOT_SUBSYSTEM);
    _timeoutTimer.start();
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    _timeoutTimer.restart();
    Robot.INTAKE_PIVOT_SUBSYSTEM.intakeGoToPosition(IntakeConstants.INTAKE_AGITATE_POSITION);
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    if (_timeoutTimer.get() % 1 < .5) {
        Robot.INTAKE_PIVOT_SUBSYSTEM.intakeGoToPosition(IntakeConstants.INTAKE_AGITATE_POSITION);
    }

    else {
        Robot.INTAKE_PIVOT_SUBSYSTEM.intakeGoToPosition(IntakeConstants.EXTENDED_POSITION);
    }
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    Robot.INTAKE_PIVOT_SUBSYSTEM.intakeGoToPosition(IntakeConstants.EXTENDED_POSITION);
  }
  
  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return false;
  }
}
