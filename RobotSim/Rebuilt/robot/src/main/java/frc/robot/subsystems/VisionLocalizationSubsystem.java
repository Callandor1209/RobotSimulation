  // Copyright (c) FIRST and other WPILib contributors.
  // Open Source Software; you can modify and/or share it under the terms of
  // the WPILib BSD license file in the root directory of this project.

  package frc.robot.subsystems;

  import java.util.ArrayList;
  import java.util.List;
  import java.util.Optional;

  import org.littletonrobotics.junction.Logger;
  import org.photonvision.EstimatedRobotPose;
  import org.photonvision.PhotonPoseEstimator;
  import org.photonvision.simulation.VisionSystemSim;

  import edu.wpi.first.apriltag.AprilTag;
  import edu.wpi.first.math.geometry.Pose2d;
  import edu.wpi.first.math.geometry.Pose3d;
  import edu.wpi.first.wpilibj.smartdashboard.Field2d;
  import edu.wpi.first.wpilibj2.command.SubsystemBase;
  import frc.robot.Robot;
  import frc.robot.util.constants.VisionConstants;
  import frc.robot.util.vision.LocalizationCamera;
  import frc.robot.util.vision.TrackingCamera;

  public class VisionLocalizationSubsystem extends SubsystemBase {
    /** Creates a new VisionSubsystem. */
    private VisionSystemSim visionSim;

    private static List<AprilTag> list2 = new ArrayList<AprilTag>();

    public static List<AprilTag> getList() {
      list2.add(new AprilTag(1, new Pose3d()));
      return list2;
    }

    private LocalizationCamera cameraFL;
    private LocalizationCamera cameraFR;
    private LocalizationCamera cameraBL;
    private LocalizationCamera cameraBR;

    private TrackingCamera trackingCamera;

    Optional<EstimatedRobotPose> FL_pose;
    Optional<EstimatedRobotPose> FR_pose;
    Optional<EstimatedRobotPose> BL_pose;
    Optional<EstimatedRobotPose> BR_pose;

    PhotonPoseEstimator photonPoseEstimatorFL;
    PhotonPoseEstimator photonPoseEstimatorFR;
    PhotonPoseEstimator photonPoseEstimatorBL;
    PhotonPoseEstimator photonPoseEstimatorBR;

    public static int selectedTag = 0;
    public double previousTagLength = 0;
    public static final Pose3d zeroPose = new Pose3d();

    public VisionLocalizationSubsystem() {
      cameraFL = new LocalizationCamera(VisionConstants.FL_CAMERA_NAME);
      cameraFR = new LocalizationCamera(VisionConstants.FR_CAMERA_NAME);
      cameraBL = new LocalizationCamera(VisionConstants.BL_CAMERA_NAME);
      cameraBR = new LocalizationCamera(VisionConstants.BR_CAMERA_NAME);

      trackingCamera = new TrackingCamera(VisionConstants.TRACKING_CAMERA_NAME);

      if (Robot.isSimulation()) {
        visionSim = new VisionSystemSim(VisionConstants.VISION_SYSTEM_NAME);
        cameraFL = new LocalizationCamera(VisionConstants.FL_CAMERA_NAME, VisionConstants.FL_CAMERA_RESOLUTION_WIDTH,
            VisionConstants.FL_CAMERA_RESOLUTION_HEIGHT, VisionConstants.FL_CAMERA_HORIZ_ROTATION_DEGREES,
            VisionConstants.FL_CAMERA_AVERAGE_ERROR_PX, VisionConstants.FL_CAMERA_ERROR_STD_DEV_PX,
            VisionConstants.FL_CAMERA_FPS, VisionConstants.FL_CAMERA_AVERAGE_LATENCY_MS,
            VisionConstants.FL_CAMERA_LATENCY_STD_DEV_MS);
        cameraFR = new LocalizationCamera(VisionConstants.FR_CAMERA_NAME, VisionConstants.FR_CAMERA_RESOLUTION_WIDTH,
            VisionConstants.FR_CAMERA_RESOLUTION_HEIGHT, VisionConstants.FR_CAMERA_HORIZ_ROTATION_DEGREES,
            VisionConstants.FR_CAMERA_AVERAGE_ERROR_PX, VisionConstants.FR_CAMERA_ERROR_STD_DEV_PX,
            VisionConstants.FR_CAMERA_FPS, VisionConstants.FR_CAMERA_AVERAGE_LATENCY_MS,
            VisionConstants.FR_CAMERA_LATENCY_STD_DEV_MS);
        cameraBL = new LocalizationCamera(
            VisionConstants.BL_CAMERA_NAME,
            VisionConstants.BL_CAMERA_RESOLUTION_WIDTH,
            VisionConstants.BL_CAMERA_RESOLUTION_HEIGHT,
            VisionConstants.BL_CAMERA_HORIZ_ROTATION_DEGREES,
            VisionConstants.BL_CAMERA_AVERAGE_ERROR_PX,
            VisionConstants.BL_CAMERA_ERROR_STD_DEV_PX,
            VisionConstants.BL_CAMERA_FPS,
            VisionConstants.BL_CAMERA_AVERAGE_LATENCY_MS,
            VisionConstants.BL_CAMERA_LATENCY_STD_DEV_MS);

        cameraBR = new LocalizationCamera(
            VisionConstants.BR_CAMERA_NAME,
            VisionConstants.BR_CAMERA_RESOLUTION_WIDTH,
            VisionConstants.BR_CAMERA_RESOLUTION_HEIGHT,
            VisionConstants.BR_CAMERA_HORIZ_ROTATION_DEGREES,
            VisionConstants.BR_CAMERA_AVERAGE_ERROR_PX,
            VisionConstants.BR_CAMERA_ERROR_STD_DEV_PX,
            VisionConstants.BR_CAMERA_FPS,
            VisionConstants.BR_CAMERA_AVERAGE_LATENCY_MS,
            VisionConstants.BR_CAMERA_LATENCY_STD_DEV_MS);

        cameraFL.setDimensions(VisionConstants.FL_CAMERA_X_TRANSLATION, VisionConstants.FL_CAMERA_Y_TRANSLATION,
            VisionConstants.FL_CAMERA_Z_TRANSLATION, VisionConstants.FL_CAMERA_YAW, 0);
        cameraFR.setDimensions(VisionConstants.FR_CAMERA_X_TRANSLATION, VisionConstants.FR_CAMERA_Y_TRANSLATION,
            VisionConstants.FR_CAMERA_Z_TRANSLATION, VisionConstants.FR_CAMERA_YAW, 0);
        cameraBL.setDimensions(VisionConstants.BL_CAMERA_X_TRANSLATION, VisionConstants.BL_CAMERA_Y_TRANSLATION,
            VisionConstants.BL_CAMERA_Z_TRANSLATION, VisionConstants.BL_CAMERA_YAW, VisionConstants.BL_CAMERA_PITCH);
        cameraBR.setDimensions(VisionConstants.BR_CAMERA_X_TRANSLATION, VisionConstants.BR_CAMERA_Y_TRANSLATION,
            VisionConstants.BR_CAMERA_Z_TRANSLATION, VisionConstants.BR_CAMERA_YAW, VisionConstants.BR_CAMERA_PITCH);

        visionSim.addAprilTags(VisionConstants.tagLayout);

        visionSim.addCamera(cameraFL.getCameraSim(), cameraFL.getDimensions());
        visionSim.addCamera(cameraFR.getCameraSim(), cameraFR.getDimensions());
        visionSim.addCamera(cameraBL.getCameraSim(), cameraBL.getDimensions());
        visionSim.addCamera(cameraBR.getCameraSim(), cameraBR.getDimensions());

        
      }

      cameraFL.setDimensions(VisionConstants.FL_CAMERA_X_TRANSLATION, VisionConstants.FL_CAMERA_Y_TRANSLATION,
          VisionConstants.FL_CAMERA_Z_TRANSLATION, VisionConstants.FL_CAMERA_YAW, 0);
      cameraFR.setDimensions(VisionConstants.FR_CAMERA_X_TRANSLATION, VisionConstants.FR_CAMERA_Y_TRANSLATION,
          VisionConstants.FR_CAMERA_Z_TRANSLATION, VisionConstants.FR_CAMERA_YAW, 0);
      cameraBL.setDimensions(VisionConstants.BL_CAMERA_X_TRANSLATION, VisionConstants.BL_CAMERA_Y_TRANSLATION,
          VisionConstants.BL_CAMERA_Z_TRANSLATION, VisionConstants.BL_CAMERA_YAW, VisionConstants.BL_CAMERA_PITCH);
      cameraBR.setDimensions(VisionConstants.BR_CAMERA_X_TRANSLATION, VisionConstants.BR_CAMERA_Y_TRANSLATION,
          VisionConstants.BR_CAMERA_Z_TRANSLATION, VisionConstants.BR_CAMERA_YAW, VisionConstants.BR_CAMERA_PITCH);

      photonPoseEstimatorFL = new PhotonPoseEstimator(VisionConstants.tagLayout, cameraFL.getDimensions());
      photonPoseEstimatorFR = new PhotonPoseEstimator(VisionConstants.tagLayout, cameraFR.getDimensions());
      photonPoseEstimatorBL = new PhotonPoseEstimator(VisionConstants.tagLayout, cameraBL.getDimensions());
      photonPoseEstimatorBR = new PhotonPoseEstimator(VisionConstants.tagLayout, cameraBR.getDimensions());

      cameraFL.setPoseEstimator(photonPoseEstimatorFL);
      cameraFR.setPoseEstimator(photonPoseEstimatorFR);
      cameraBL.setPoseEstimator(photonPoseEstimatorBL);
      cameraBR.setPoseEstimator(photonPoseEstimatorBR);
    }

    @Override
    public void periodic() {
      Logger.recordOutput("VisionSubsystem/" + cameraFL.cameraName + " is Connected", cameraFL.isConnected());
      Logger.recordOutput("VisionSubsystem/" + cameraFR.cameraName + " is Connected", cameraFR.isConnected());
      Logger.recordOutput("VisionSubsystem/" + cameraBL.cameraName + " is Connected", cameraBL.isConnected());
      Logger.recordOutput("VisionSubsystem/" + cameraBR.cameraName + " is Connected", cameraBR.isConnected());

      if (Robot.isSimulation()) {
        visionSim.update(Robot.DRIVETRAIN_SUBSYSTEM.getPose());
      }
      // This method will be called once per scheduler run
      FL_pose = cameraFL.getEstimatedGlobalPose();
      FR_pose = cameraFR.getEstimatedGlobalPose();
      BL_pose = cameraBL.getEstimatedGlobalPose();
      BR_pose = cameraBR.getEstimatedGlobalPose();

      trackingCamera.getTargets();

      Pose3d flPose = FL_pose.isPresent() ? FL_pose.get().estimatedPose : zeroPose;
      Pose3d frPose = FR_pose.isPresent() ? FR_pose.get().estimatedPose : zeroPose;
      Pose3d blPose = BL_pose.isPresent() ? BL_pose.get().estimatedPose : zeroPose;
      Pose3d brPose = BR_pose.isPresent() ? BR_pose.get().estimatedPose : zeroPose;

      Logger.recordOutput("VisionSubsystem/" + cameraFL.cameraName, flPose);
      Logger.recordOutput("VisionSubsystem/" + cameraFR.cameraName, frPose);
      Logger.recordOutput("VisionSubsystem/" + cameraBL.cameraName, blPose);
      Logger.recordOutput("VisionSubsystem/" + cameraBR.cameraName, brPose);

      updateDrivetrainPoseEstimator(FL_pose, cameraFL);
      updateDrivetrainPoseEstimator(FR_pose, cameraFR);
      updateDrivetrainPoseEstimator(BL_pose, cameraBL);
      updateDrivetrainPoseEstimator(BR_pose, cameraBR);
    }

    public boolean getFrontLeftCameraIsConnected() {
      return cameraFL.isConnected();
    }

    public boolean getFrontRightCameraIsConnected() {
      return cameraFR.isConnected();
    }

    public boolean getBackLeftCameraIsConnected() {
      return cameraBL.isConnected();
    }

    public boolean getBackRightCameraIsConnected() {
      return cameraBR.isConnected();
    }

    public boolean trackingCameraConnected() {
      return trackingCamera.isConnected();
    }

    public Field2d getSimDebugField() {
      if (!Robot.isSimulation())
        return null;
      return visionSim.getDebugField();
    }

    public void updateDrivetrainPoseEstimator(Optional<EstimatedRobotPose> pose, LocalizationCamera camera) {
      if (pose.isPresent()) {
        var visionEst = pose;
        visionEst.ifPresent(
            est -> {
              // Change our trust in the measurement based on the tags we can see
              var estStdDevs = camera.getEstimationStdDevs();

              Robot.DRIVETRAIN_SUBSYSTEM.addVisionMeasurementWPI(
                  est.estimatedPose.toPose2d(), est.timestampSeconds, estStdDevs);
            });

      }
    }

    public boolean turretHasTarget() {
      return trackingCamera.hasTarget();
    }

    public double getTurretCameraRotationDiff() {
      return trackingCamera.getRotationDiff();
    }
  }