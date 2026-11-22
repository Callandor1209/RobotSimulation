package frc.robot.commands.climber;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

public class ClimberGoToPositionCommand extends Command {

  private double _position;

  /** Creates a new ClimberGoToPositionCommand. */
  public ClimberGoToPositionCommand(double position) {
    _position = position;
    // Use addRequirements() here to declare subsystem dependencies.
    addRequirements(Robot.CLIMBER_SUBSYSTEM);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    Robot.CLIMBER_SUBSYSTEM.setTargetPosition(_position);
    Robot.CLIMBER_SUBSYSTEM.goToTargetPosition();
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    Robot.CLIMBER_SUBSYSTEM.goToTargetPosition();
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    // No need to call goToTargetPosition() here; Motion Magic continues until
    // interrupted
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    // Optional: you could check if the position is reached, but keeping this as
    // false ensures the command stays active
    return Robot.CLIMBER_SUBSYSTEM.isAtTarget();
  }
}