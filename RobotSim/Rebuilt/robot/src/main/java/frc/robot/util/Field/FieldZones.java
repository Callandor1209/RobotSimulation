// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.Field;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.littletonrobotics.junction.Logger;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import frc.robot.Robot;

/** Add your docs here. */
public class FieldZones {

    private ArrayList<FieldZone> fieldZones = new ArrayList<FieldZone>();
    private ArrayList<FieldZone> retractFieldZones = new ArrayList<FieldZone>();
    private ArrayList<FieldZone> depotFieldZones = new ArrayList<FieldZone>();
    FieldZone redAllianceZone;
    FieldZone blueAllianceZone;

    FieldZone blueDepot;
    FieldZone redDepot;

    FieldZone blueObstacle;
    FieldZone redObstacle;

    FieldZone blueLeftTrench;
    FieldZone redLeftTrench;

    FieldZone blueRightTrench;
    FieldZone redRightTrench;

    FieldZone neutralZone;

    Zones currentZone;
    FieldZone currentFieldZone;

    FieldZone noneZone;

    private boolean isInRetractZone;
    private boolean isInDepotZone;

    public enum Zones {
        NEUTRAL_ZONE,
        ALLIANCE_ZONE,
        DEPOT,
        TRENCH,
        NONE
    }

    public FieldZones() {
        noneZone = new FieldZone("None", null, Zones.NONE);

        // All rectangles, ordered in least priority to most in case of conflict
        // For example if robot is in both depot and alliance zone it will read depot

        FieldZone neutralZone = new FieldZone("Neutral Zone", null, FieldMeasurements.NEUTRAL_ZONE_BOTTOM_RIGHT,
                FieldMeasurements.NEUTRAL_ZONE_TOP_LEFT, Zones.NEUTRAL_ZONE);
        fieldZones.add(neutralZone);

        MirroredFieldZone allianceZone = new MirroredFieldZone("Alliance Zone",
                FieldMeasurements.ALLIANCE_ZONE_BOTTOM_RIGHT, FieldMeasurements.ALLIANCE_ZONE_TOP_LEFT,
                Zones.ALLIANCE_ZONE);
        redAllianceZone = allianceZone.getRedFieldZone();
        blueAllianceZone = allianceZone.getBlueFieldZone();
        fieldZones.add(blueAllianceZone);
        fieldZones.add(redAllianceZone);

        MirroredFieldZone depot = new MirroredFieldZone("Depot", FieldMeasurements.DEPOT_BOTTOM_RIGHT,
                FieldMeasurements.DEPOT_TOP_LEFT, Zones.DEPOT);
        redDepot = depot.getRedFieldZone();
        blueDepot = depot.getBlueFieldZone();
        depotFieldZones.add(blueDepot);
        depotFieldZones.add(redDepot);

        MirroredFieldZone trenchLeft = new MirroredFieldZone("Trench Left", FieldMeasurements.TRENCH_LEFT_BOTTOM_RIGHT,
                FieldMeasurements.TRENCH_LEFT_TOP_LEFT, Zones.TRENCH);
        redLeftTrench = trenchLeft.getRedFieldZone();
        blueLeftTrench = trenchLeft.getBlueFieldZone();
        retractFieldZones.add(redLeftTrench);
        retractFieldZones.add(blueLeftTrench);

        MirroredFieldZone trenchRight = new MirroredFieldZone("Trench Right",
                FieldMeasurements.TRENCH_RIGHT_BOTTOM_RIGHT, FieldMeasurements.TRENCH_RIGHT_TOP_LEFT, Zones.TRENCH);
        redRightTrench = trenchRight.getRedFieldZone();
        blueRightTrench = trenchRight.getBlueFieldZone();
        retractFieldZones.add(redRightTrench);
        retractFieldZones.add(blueRightTrench);

        currentFieldZone = noneZone;
    }

    public void getPointFieldZone(Translation2d point) {
        FieldZone robotFieldZone = noneZone;

        for (int i = 0; i < fieldZones.size(); i++) {
            if (fieldZones.get(i).containsPoint(point)) {
                robotFieldZone = fieldZones.get(i);
            }
        }
        currentZone = robotFieldZone.getZone();
        currentFieldZone = robotFieldZone;
    }

    public Zones getCurrentZone() {
        if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getZoneOverride()) {
            return Robot.TELEOP_DASHBOARD_SUBSYSTEM.getFieldZone();
        }
        return currentZone;
    }

    public boolean isInOwnAllianceZone() {
        if (getCurrentZone() == Zones.ALLIANCE_ZONE) {
            return ((getCurrentFieldZone().getAlliance() == Alliance.Red && Robot.allianceColor == Alliance.Red) ||
                    (getCurrentFieldZone().getAlliance() == Alliance.Blue && Robot.allianceColor == Alliance.Blue));
        }
        return false;
    }

    public FieldZone getCurrentFieldZone() {
        return currentFieldZone;
    }

    public void fieldZonesPeriodic() {
        if (Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose() != null) {
            getPointFieldZone(Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose().getTranslation());
            System.out.println("Field zone pose " + Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose().getTranslation().getX());
            System.out.println(getCurrentFieldZone().getZone().name());
            isInRetractZone = setIsRetractZone(Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose().getTranslation());
            isInDepotZone = setIsDepotZone(Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose().getTranslation());
        }

    }

    public boolean setIsRetractZone(Translation2d point) {
        for (int i = 0; i < retractFieldZones.size(); i++) {
            if (retractFieldZones.get(i).containsPoint(point)) {
                return true;
            }
        }
        return false;
    }

    public boolean setIsDepotZone(Translation2d point) {
        for (int i = 0; i < depotFieldZones.size(); i++) {
            if (depotFieldZones.get(i).containsPoint(point)) {
                return true;
            }
        }
        return false;
    }

    public boolean isInTrench() {
        return isInRetractZone;
    }

    public boolean isInDepot() {
        return isInDepotZone;
    }
}
