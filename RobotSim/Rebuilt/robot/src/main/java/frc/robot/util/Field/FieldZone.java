// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.Field;

import edu.wpi.first.math.geometry.Rectangle2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import frc.robot.util.Field.FieldZones.Zones;

/** Add your docs here. */
public class FieldZone {
    private String name;
    private Alliance alliance;
    private Translation2d bottomRight;
    private Translation2d topLeft;
    private double radius;
    private Shape shape;
    private Zones zone;
    private Translation2d center;
    private Rectangle2d boundingBox;

    private enum Shape {
        RECTANGLE,
        CIRCLE,
        NONE
    }

    // Rectangle/square field zone
    public FieldZone(String name, Alliance alliance, Translation2d bottomRight, Translation2d topLeft, Zones zone) {
        this.name = name;
        this.alliance = alliance;
        this.bottomRight = bottomRight;
        this.topLeft = topLeft;
        this.zone = zone;
        this.shape = Shape.RECTANGLE;
        boundingBox = new Rectangle2d(topLeft, bottomRight);
    }

    // Circle
    public FieldZone(String name, Alliance alliance, Translation2d center, double radius, Zones zone) {
        this.shape = Shape.CIRCLE;
        this.name = name;
        this.alliance = alliance;
        this.center = center;
        this.zone = zone;
        this.radius = radius;
    }

    // No shape
    public FieldZone(String name, Alliance alliance, Zones zone) {
        this.shape = Shape.NONE;
        this.name = name;
        this.alliance = alliance;
        this.zone = zone;
    }

    public boolean containsPoint(Translation2d point) {
        switch (this.shape) {
            case CIRCLE:
                return center.getDistance(point) <= radius;
            case RECTANGLE:
                return boundingBox.contains(point);
            default:
                return false;
        }
    }

    public Zones getZone() {
        return zone;
    }

    public Alliance getAlliance() {
        if (alliance != null) return alliance;
        return Alliance.Blue;
    }
}
