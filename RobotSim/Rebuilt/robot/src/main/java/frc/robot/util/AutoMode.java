package frc.robot.util;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;

public class AutoMode {
  private String _text;
  private Command _command;

  public AutoMode(String text) {
    this(text, null);
  }
  
  public AutoMode(String text, Command command) {
    _text = text;
    if (command == null) {
      _command = new InstantCommand(() -> System.out.println(text));
    } else {
      _command = command;
    }
  }

  public String getText() {
    return _text;
  }

  public Command getCommand() {
    return _command;
  }
}