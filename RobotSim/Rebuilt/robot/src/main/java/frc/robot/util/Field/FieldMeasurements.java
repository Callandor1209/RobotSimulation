// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.Field;

import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.geometry.Translation3d;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import frc.robot.Robot;

/** Add your docs here. */
public class FieldMeasurements {

    // Unless specified otherwise everything is in meters with blue alliance as
    // origin
    // Left/rights from blue alliance driver perspective
    // None of these include any space beyond the actual structure/area

    // Field general
    public static final double FIELD_LENGTH = 16.54;
    public static final double FIELD_WIDTH = 8.07;

    public static final Translation3d CENTER_BLUE_HUB = new Translation3d(4.63, 4.03, 1.83);
    public static final Translation3d CENTER_RED_HUB = new Translation3d(11.91, 4.03, 1.83);

    // Zones
    public static final Translation2d ALLIANCE_ZONE_BOTTOM_RIGHT = new Translation2d(0, 0);
    public static final Translation2d ALLIANCE_ZONE_TOP_LEFT = new Translation2d(4.662, 8.07);

    public static final Translation2d NEUTRAL_ZONE_BOTTOM_RIGHT = new Translation2d(4.662, 0);
    public static final Translation2d NEUTRAL_ZONE_TOP_LEFT = new Translation2d(11.958, 8.07);

    // Depot
    public static final Translation2d DEPOT_BOTTOM_RIGHT = new Translation2d(0.69, 6.5);
    public static final Translation2d DEPOT_TOP_LEFT = new Translation2d(0, 5.43);

    // Tower
    public static final Translation2d TOWER_BOTTOM_RIGHT = new Translation2d(0, 3.15);
    public static final Translation2d TOWER_TOP_LEFT = new Translation2d(1.06, 4.34);

    // Outpost
    public static final Translation2d OUTPOST_RIGHT = new Translation2d(0, 0);
    public static final Translation2d OUTPOST_LEFT = new Translation2d(0, 1.27);

    public static final Translation2d TRENCH_RIGHT_BOTTOM_RIGHT = new Translation2d(3.98, 0);
    public static final Translation2d TRENCH_RIGHT_TOP_LEFT = new Translation2d(5.17, 1.27);

    public static final Translation2d TRENCH_LEFT_BOTTOM_RIGHT = new Translation2d(3.98, 6.8);
    public static final Translation2d TRENCH_LEFT_TOP_LEFT = new Translation2d(5.17, 8.07);

    // Feed
    public static final Translation2d BLUE_FEED_RIGHT = new Translation2d(2.5, 1.5);
    public static final Translation2d BLUE_FEED_LEFT = new Translation2d(2.5, 6.5);

    // Feed
    public static final Translation2d RED_FEED_RIGHT = new Translation2d(FIELD_LENGTH - 2.5, 6.5);
    public static final Translation2d RED_FEED_LEFT = new Translation2d(FIELD_LENGTH - 2.5, 1.5);

    public static double getDistance(Translation2d pointOne, Translation2d pointTwo) {
        return pointOne.getDistance(pointTwo);
    }

    public static Translation2d flip(Translation2d translation) {
        double x = FIELD_LENGTH - translation.getX();
        double y = FIELD_WIDTH - translation.getY();
        return new Translation2d(x, y);
    }

    public static Translation3d getHub() {
        return Robot.allianceColor == Alliance.Red ? CENTER_RED_HUB : CENTER_BLUE_HUB;
    }

    public static Translation2d getFeedFar() {
        return Robot.allianceColor == Alliance.Red ? RED_FEED_RIGHT : BLUE_FEED_LEFT;

    }

    public static Translation2d getFeedClose() {
        return Robot.allianceColor == Alliance.Red ? RED_FEED_LEFT : BLUE_FEED_RIGHT;

    }

    public static double getWallRotation() {
        return Robot.allianceColor == Alliance.Red ? 0 : 180;
    }

}
