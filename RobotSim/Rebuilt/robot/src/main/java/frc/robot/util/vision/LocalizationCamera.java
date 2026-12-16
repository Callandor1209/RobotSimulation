// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.vision;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.littletonrobotics.junction.Logger;
import org.photonvision.EstimatedRobotPose;
import org.photonvision.PhotonCamera;
import org.photonvision.PhotonPoseEstimator;
import org.photonvision.simulation.PhotonCameraSim;
import org.photonvision.simulation.SimCameraProperties;
import org.photonvision.targeting.PhotonTrackedTarget;

import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.VecBuilder;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.geometry.Translation3d;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;
import frc.robot.Robot;
import frc.robot.util.constants.Constants;
import frc.robot.util.constants.VisionConstants;

/** Add your docs here. */
public class LocalizationCamera {

    private final PhotonCamera camera;
    private SimCameraProperties cameraProp = new SimCameraProperties();
    private PhotonCameraSim cameraSim;
    private Transform3d robotToCamera = new Transform3d();
    public String cameraName;
    private PhotonPoseEstimator poseEstimator;
    private boolean hasImportantTag;
    private List<Integer> listOfTags = new ArrayList<Integer>();

    public static final Matrix<N3, N1> kSingleTagStdDevs = VecBuilder.fill(1.5, 1.5, 1.5);
    public static final Matrix<N3, N1> kEmptyTagStdDevs = VecBuilder.fill(Double.MAX_VALUE, Double.MAX_VALUE,
            Double.MAX_VALUE);
    public static final Matrix<N3, N1> kMultiTagStdDevs = VecBuilder.fill(.01, .01, .1);

    private Matrix<N3, N1> curStdDevs;

    public LocalizationCamera(String cameraName, int resWidth, int resHeight, int rotationDegrees, double avgErrorPx,
            double errorStdDevPx, double fps, double avgLatMS, double latStdDevMs) {
        this.cameraName = cameraName;
        camera = new PhotonCamera(cameraName);
        // Set simulated properties
        // A 640 x 480 camera with a 100 degree diagonal FOV.
        cameraProp.setCalibration(resWidth, resHeight, Rotation2d.fromDegrees(rotationDegrees));
        // Approximate detection noise with average and standard deviation error in
        // pixels.
        cameraProp.setCalibError(0, 0);
        // Set the camera image capture framerate (Note: this is limited by robot loop
        // rate).
        cameraProp.setFPS(fps);
        // The average and standard deviation in milliseconds of image data latency.
        cameraProp.setAvgLatencyMs(avgLatMS);
        cameraProp.setLatencyStdDevMs(latStdDevMs);

        
        cameraSim = new PhotonCameraSim(camera, cameraProp);
                cameraSim.enableRawStream(false);
cameraSim.enableProcessedStream(false);
cameraSim.enableDrawWireframe(false);
    }

    public LocalizationCamera(String cameraN) {
        cameraName = cameraN;
        camera = new PhotonCamera(cameraName);
    }

    public void setDimensions(double x, double y, double z, double yaw, double pitch) {
        Translation3d robotToCameraTrl = new Translation3d(x, y, z);

        Rotation3d robotToCameraRot = new Rotation3d(0, pitch, yaw);
        robotToCamera = new Transform3d(robotToCameraTrl, robotToCameraRot);
    }

    public Transform3d getDimensions() {
        return robotToCamera;
    }

    public void setPoseEstimator(PhotonPoseEstimator pose) {
        poseEstimator = pose;
    }

    public PhotonCamera getCamera() {
        return camera;
    }

    public PhotonCameraSim getCameraSim() {
        return cameraSim;
    }

    // Run only once per cycle (per object)
    public Optional<EstimatedRobotPose> getEstimatedGlobalPose() {
        Optional<EstimatedRobotPose> visionEst = Optional.empty();
        var results = camera.getAllUnreadResults();
        for (var result : results) {
            var multiTagResult = result.getMultiTagResult();
            if (multiTagResult.isPresent()) {
                visionEst = poseEstimator.estimateCoprocMultiTagPose(result);
                updateEstimationStdDevs(visionEst, result.getTargets());
            } else {
                visionEst = poseEstimator.estimateAverageBestTargetsPose(result);
                updateEstimationStdDevs(visionEst, result.getTargets());
            }
        }
        return visionEst;
    }

    public Matrix<N3, N1> getEstimationStdDevs() {
        return curStdDevs;
    }

    public void updateEstimationStdDevs(
            Optional<EstimatedRobotPose> estimatedPose, List<PhotonTrackedTarget> targets) {
        listOfTags.clear();
        if (estimatedPose.isEmpty()) {
            // No pose input. Default to single-tag std devs
            curStdDevs = kEmptyTagStdDevs;
        } else {
            // Pose present. Start running Heuristic
            var estStdDevs = kSingleTagStdDevs;
            int numTags = 0;
            double minDist = 100;
            double minAmbiguity = 1;
            double maxAmbiguity = 0;
            double totalAmbiguity = 0;

            // Precalculation - see how many tags we found, and calculate an
            // average-distance metric
            for (var tgt : targets) {
                totalAmbiguity += tgt.getPoseAmbiguity();
                var tagPose = poseEstimator.getFieldTags().getTagPose(tgt.getFiducialId());
                if (tagPose.isEmpty()) {
                    continue;
                }
                Pose3d pose = VisionConstants.tagLayout.getTagPose(tgt.getFiducialId()).get();
                if (pose != null)
                    Logger.recordOutput("April Tag/April Tag " + tgt.getFiducialId(), pose);

                listOfTags.add(tgt.fiducialId);
                numTags++;
                double currentAmbiguity = tgt.getPoseAmbiguity();
                if (currentAmbiguity < minAmbiguity) {
                    minAmbiguity = currentAmbiguity;
                }
                if (currentAmbiguity > maxAmbiguity) {
                    maxAmbiguity = currentAmbiguity;
                }
                double currentDist = tagPose
                        .get()
                        .toPose2d()
                        .getTranslation()
                        .getDistance(estimatedPose.get().estimatedPose.toPose2d().getTranslation());
                if (minDist >= Math.abs(currentDist)) {
                    minDist = Math.abs(currentDist);
                }
            }

            if (numTags == 0) {
                // No tags visible. Default to single-tag std devs
                curStdDevs = kEmptyTagStdDevs;
            } else {
                // One or more tags visible, run the full heuristic.
                // avgDist /= numTags;
                // Decrease std devs if multiple targets are visibles
                if (numTags > 1)
                    estStdDevs = kMultiTagStdDevs;
                // Increase std devs based on (average) distance
                if (numTags == 1 && minDist > 3.5)
                    estStdDevs = kEmptyTagStdDevs;
                else if (minDist > 5.5)
                    estStdDevs = kEmptyTagStdDevs;
                else
                    estStdDevs = estStdDevs.times(1 + (minDist * minDist / 30));
                curStdDevs = estStdDevs;

                if (minAmbiguity >= VisionConstants.MIN_AMBIGUITY) {
                    estStdDevs = kEmptyTagStdDevs;
                } else if (maxAmbiguity >= VisionConstants.MAX_AMBIGUITY) {

                } else if (numTags > 1) {
                    // Scales things by average ambiguity
                    estStdDevs.times((totalAmbiguity / numTags) * 10);
                }

                if (Math.abs(estimatedPose.get().estimatedPose.getRotation().toRotation2d().getDegrees()
                        - Robot.DRIVETRAIN_SUBSYSTEM.getGyroscopeRotation()
                                .getDegrees()) > Constants.DEGREES_DIFFERENCE_CAMERA_REJECTION) {
                    estStdDevs = kEmptyTagStdDevs;
                }
            }
            Logger.recordOutput("VisionSubsystem/" + cameraName + "Stdevs", estStdDevs.getData());

        }
    }

    public boolean hasTag() {
        return hasImportantTag;
    }

    public void resetImportantTag() {
        hasImportantTag = false;
    }

    public boolean isConnected() {
        return camera.isConnected();
    }

}