// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.vision;

import java.util.List;

import org.photonvision.PhotonCamera;
import org.photonvision.targeting.PhotonTrackedTarget;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import frc.robot.Robot;

public class TrackingCamera {

    private final PhotonCamera camera;
    private PhotonTrackedTarget recentTarget;

    private double cameraFOV = 90;
    private double CONVERSION_UNIT = 25;

    public TrackingCamera(String cameraName) {
        camera = new PhotonCamera(cameraName);
    }

    // Run once per cycle
    public void getTargets() {
        recentTarget = null;
        for (var result : camera.getAllUnreadResults()) {
            List<PhotonTrackedTarget> targets = result.getTargets();
            for (var target : targets) {
                if (target.getFiducialId() == getGoalID()) {
                    recentTarget = target;
                }
            }
        }
    }

    public int getGoalID() {
        return Robot.allianceColor == Alliance.Red ? 9 : 25;
    }

    public Rotation2d getTargetTranslation() {
        if (recentTarget != null) {
            return Rotation2d.fromDegrees(-recentTarget.getYaw()).plus(new Rotation2d());
        }
        return new Rotation2d();
    }

    public boolean isConnected() {
        return camera.isConnected();
    }

    public boolean hasTarget() {
        return recentTarget != null;
    }

    // Transfer from native units to rotation for turret calculations
    public double getRotationDiff() {
        if (recentTarget != null) {
            double diff = -recentTarget.getYaw();
            diff /= CONVERSION_UNIT;
            diff *= (cameraFOV / 2);

            return diff;
        }
        return 0;
    }
}