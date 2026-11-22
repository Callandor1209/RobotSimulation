// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.drivetrain;

import java.io.IOException;
import org.json.simple.parser.ParseException;
import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.path.PathConstraints;
import com.pathplanner.lib.path.PathPlannerPath;
import com.pathplanner.lib.util.FileVersionException;

import edu.wpi.first.math.interpolation.InterpolatingDoubleTreeMap;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

public class AutoDriveCommandPath extends Command {
  /** Creates a new adjustable pathplanner path **/

  private Command followPath;

  private InterpolatingDoubleTreeMap treeMap = new InterpolatingDoubleTreeMap();

  public double time;

  public AutoDriveCommandPath() {
    addRequirements(Robot.DRIVETRAIN_SUBSYSTEM);
  }

  @Override
  public void initialize() {

    time = 3; //Can set this equal to whatever, could be a non static value 

    //Fun tree map, takes an input of time then converts it to how speed limited the path should be 
    treeMap.put(2.05, 3.5);
    treeMap.put(2.16, 2.8);
    treeMap.put(2.10, 3.0);
    treeMap.put(2.05, 3.5);
    treeMap.put(2.29, 2.45);
    treeMap.put(2.78, 1.8);
    treeMap.put(3.05, 1.6);
    treeMap.put(21.90, 0.2);

    //Make new contraints to apply to the new path eventually 
    //Limit the speed based off the tree map
    PathConstraints constraints = new PathConstraints(treeMap.get(time), 3.0, 2 * Math.PI, 4 * Math.PI); 

    //Load the path from the GUI (Currently in a JSON file) into the code
    PathPlannerPath path;
    try {
      path = PathPlannerPath.fromPathFile("Very-Agressive-Auto-Right 1-2");
    } catch (FileVersionException | IOException | ParseException e) {
      //Just hope this doesn't happen
      e.printStackTrace();
      return;
    }
    //Create a new path, assuming all properties of the one from the JSON file except the property you want to change (constraints)
    PathPlannerPath path2 = new PathPlannerPath(
        path.getWaypoints(),
        constraints,
        path.getIdealStartingState(),
        path.getGoalEndState() 
    );

    // Don't prevent path flipping - will break red alliance auto
    path2.preventFlipping = false;
    //Build the path to get a command
    followPath = AutoBuilder.followPath(path2);
    //Now run the command, and have this command finish with the path, so the auto will continue
    followPath.initialize();

  }

  @Override
  public void execute() {
    if (followPath != null) followPath.execute();
  }

  @Override
  public void end(boolean interrupted) {
    if(followPath != null) followPath.end(interrupted);
  }

  @Override
  public boolean isFinished() {
    return followPath == null || followPath.isFinished();
  }
}
