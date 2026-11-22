// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import org.littletonrobotics.junction.Logger;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import frc.robot.Robot;

/** Add your docs here. */
public class GameStates {

    public static Shift firstShift = Shift.UNKNOWN;
    public static CurrentShift currentShift = CurrentShift.UNKNOWN;

    public static final double TIME_BUFFER = 2;
    public static double timeLeftInShift = 0;

    public enum TurretMode {
        GOAL,
        FEED,
        NONE
    }

    public enum Shift {
        UNKNOWN,
        BLUE,
        RED
    }

    public enum CurrentShift {
        UNKNOWN,
        TRANSITION,
        ACTIVE,
        INACTIVE,
        ENDGAME
    }

    public enum HoodMode {
        AUTO,
        MANUAL
    }

    public enum ScoreMode {
        AUTO,
        MANUAL
    }

    public enum FeedMode {
        AUTO,
        MANUAL,
        ALWAYS
    }

    public static CurrentShift getShift() {
        return currentShift;
    }

    public static double getTimeLeftInShift() {
        return Math.round(timeLeftInShift);
    }

    public static void checkState() {
        String gameData;
        gameData = DriverStation.getGameSpecificMessage();
        if (gameData.length() > 0) {
            switch (gameData.charAt(0)) {
                case 'B':
                    firstShift = Shift.RED;
                    break;
                case 'R':
                    firstShift = Shift.BLUE;
                    break;
                default:
                    firstShift = Shift.BLUE;
                    // This is corrupt data
                    break;
            }
        }

        if (firstShift == Shift.BLUE && Robot.allianceColor == Alliance.Blue) {
            Robot.REACT_DASH_SUBSYSTEM.setFirstShift(true);
        } else if (firstShift == Shift.RED && Robot.allianceColor == Alliance.Red) {
            Robot.REACT_DASH_SUBSYSTEM.setFirstShift(true);
        } else {
            Robot.REACT_DASH_SUBSYSTEM.setFirstShift(false);
        }
    }

    // Need to add code that calculates how long until the inactive shift?
    public static boolean hubActive() {
        return ((currentShift != CurrentShift.INACTIVE) || (currentShift == CurrentShift.INACTIVE && timeLeftInShift <= TIME_BUFFER));
    }

    public static boolean shouldRumble() {
        return getTimeLeftInShift() <= 8 && currentShift != CurrentShift.ENDGAME;
    }

    public static void updateCurrentState() {
        if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.shiftOverride() == false) {
            double currentTime = DriverStation.getMatchTime();
            timeLeftInShift = currentTime;
            currentShift = CurrentShift.UNKNOWN;

            if (currentTime >= 130) {
                currentShift = CurrentShift.TRANSITION;
                timeLeftInShift -= 130;
            } else if (currentTime >= 30 && currentTime < 130) {
                if (firstShift != Shift.UNKNOWN) {
                    if (currentTime >= 105) {
                        if (firstShift == Shift.RED)
                            currentShift = Robot.allianceColor == Alliance.Red ? CurrentShift.ACTIVE
                                    : CurrentShift.INACTIVE;
                        if (firstShift == Shift.BLUE)
                            currentShift = Robot.allianceColor == Alliance.Blue ? CurrentShift.ACTIVE
                                    : CurrentShift.INACTIVE;
                        timeLeftInShift -= 105;
                    } else if (currentTime >= 80) {
                        if (firstShift == Shift.RED)
                            currentShift = Robot.allianceColor != Alliance.Red ? CurrentShift.ACTIVE
                                    : CurrentShift.INACTIVE;
                        if (firstShift == Shift.BLUE)
                            currentShift = Robot.allianceColor != Alliance.Blue ? CurrentShift.ACTIVE
                                    : CurrentShift.INACTIVE;
                        timeLeftInShift -= 80;
                    } else if (currentTime >= 55) {
                        if (firstShift == Shift.RED)
                            currentShift = Robot.allianceColor == Alliance.Red ? CurrentShift.ACTIVE
                                    : CurrentShift.INACTIVE;
                        if (firstShift == Shift.BLUE)
                            currentShift = Robot.allianceColor == Alliance.Blue ? CurrentShift.ACTIVE
                                    : CurrentShift.INACTIVE;
                        timeLeftInShift -= 55;
                    } else if (currentTime >= 30) {
                        if (firstShift == Shift.RED)
                            currentShift = Robot.allianceColor != Alliance.Red ? CurrentShift.ACTIVE
                                    : CurrentShift.INACTIVE;
                        if (firstShift == Shift.BLUE)
                            currentShift = Robot.allianceColor != Alliance.Blue ? CurrentShift.ACTIVE
                                    : CurrentShift.INACTIVE;
                        timeLeftInShift -= 30;
                    }
                }
            } else if (currentTime < 30 && currentTime >= 0) {
                currentShift = CurrentShift.ENDGAME;
            } else if (currentTime == -1) {
                currentShift = CurrentShift.UNKNOWN;
                timeLeftInShift = 25;
            }
        } else {
            currentShift = Robot.TELEOP_DASHBOARD_SUBSYSTEM.getShift();
            timeLeftInShift = 25;
        }
        Logger.recordOutput("Shift", currentShift);
    }
}
