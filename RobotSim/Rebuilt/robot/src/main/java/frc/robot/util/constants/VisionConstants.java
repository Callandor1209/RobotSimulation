// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.constants;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.VecBuilder;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;
import edu.wpi.first.math.util.Units;
import frc.robot.util.vision.AprilTag2026Layout;

/** Add your docs here. */
public class VisionConstants {

    public static AprilTagFieldLayout tagLayout = AprilTag2026Layout.getFieldLayout();

    // Front Left Camera values form simulation
    public final static String FL_CAMERA_NAME = "Front-Left-Camera";
    public final static int FL_CAMERA_RESOLUTION_WIDTH = 1280;
    public final static int FL_CAMERA_RESOLUTION_HEIGHT = 800;
    public final static int FL_CAMERA_HORIZ_ROTATION_DEGREES = 70;
    public final static double FL_CAMERA_AVERAGE_ERROR_PX = 0;
    public final static double FL_CAMERA_ERROR_STD_DEV_PX = 0;
    public final static double FL_CAMERA_FPS = 13;
    public final static double FL_CAMERA_AVERAGE_LATENCY_MS = 50;
    public final static double FL_CAMERA_LATENCY_STD_DEV_MS = 0;

    // Front Left translation values
    public final static double FL_CAMERA_Y_TRANSLATION = Units.inchesToMeters(13.223);
    public final static double FL_CAMERA_X_TRANSLATION = Units.inchesToMeters(-8.583);
    public final static double FL_CAMERA_Z_TRANSLATION = Units.inchesToMeters(10.852);
    public final static double FL_CAMERA_YAW = Units.degreesToRadians(60);

    // Front Right Camera values form simulation
    public final static String FR_CAMERA_NAME = "Front-Right-Camera";
    public final static int FR_CAMERA_RESOLUTION_WIDTH = 1280;
    public final static int FR_CAMERA_RESOLUTION_HEIGHT = 800;
    public final static int FR_CAMERA_HORIZ_ROTATION_DEGREES = 70;
    public final static double FR_CAMERA_AVERAGE_ERROR_PX = 0;
    public final static double FR_CAMERA_ERROR_STD_DEV_PX = 0;
    public final static double FR_CAMERA_FPS = 13;
    public final static double FR_CAMERA_AVERAGE_LATENCY_MS = 50;
    public final static double FR_CAMERA_LATENCY_STD_DEV_MS = 0;

    // Front Right translation values
    public final static double FR_CAMERA_Y_TRANSLATION = Units.inchesToMeters(-13.223);
    public final static double FR_CAMERA_X_TRANSLATION = Units.inchesToMeters(-8.583);
    public final static double FR_CAMERA_Z_TRANSLATION = Units.inchesToMeters(10.852);
    public final static double FR_CAMERA_YAW = Units.degreesToRadians(-60);

    // Back Left Camera values form simulation
    public final static String BL_CAMERA_NAME = "Back-Left-Camera";
    public final static int BL_CAMERA_RESOLUTION_WIDTH = 640;
    public final static int BL_CAMERA_RESOLUTION_HEIGHT = 480;
    public final static int BL_CAMERA_HORIZ_ROTATION_DEGREES = 100;
    public final static double BL_CAMERA_AVERAGE_ERROR_PX = 0;
    public final static double BL_CAMERA_ERROR_STD_DEV_PX = 0;
    public final static double BL_CAMERA_FPS = 20;
    public final static double BL_CAMERA_AVERAGE_LATENCY_MS = 0;
    public final static double BL_CAMERA_LATENCY_STD_DEV_MS = 0;

    // Back Left translation values
    public final static double BL_CAMERA_Y_TRANSLATION = .32;
    public final static double BL_CAMERA_X_TRANSLATION = -.32;
    public final static double BL_CAMERA_Z_TRANSLATION = .165;
    public final static double BL_CAMERA_YAW = Units.degreesToRadians(135);
    public final static double BL_CAMERA_PITCH = -Units.degreesToRadians(15);


    // Back Right Camera values for simulation
    public final static String BR_CAMERA_NAME = "Back-Right-Camera";
    public final static int BR_CAMERA_RESOLUTION_WIDTH = 640;
    public final static int BR_CAMERA_RESOLUTION_HEIGHT = 480;
    public final static int BR_CAMERA_HORIZ_ROTATION_DEGREES = 100;
    public final static double BR_CAMERA_AVERAGE_ERROR_PX = 0;
    public final static double BR_CAMERA_ERROR_STD_DEV_PX = 0;
    public final static double BR_CAMERA_FPS = 20;
    public final static double BR_CAMERA_AVERAGE_LATENCY_MS = 0;
    public final static double BR_CAMERA_LATENCY_STD_DEV_MS = 0;

    // Back Right translation values
    public final static double BR_CAMERA_Y_TRANSLATION = -.32;
    public final static double BR_CAMERA_X_TRANSLATION = -.32;
    public final static double BR_CAMERA_Z_TRANSLATION = .165;
    public final static double BR_CAMERA_YAW = Units.degreesToRadians(225);
    public final static double BR_CAMERA_PITCH = -Units.degreesToRadians(15);


    // 13 off the ground -3.5 back from center 10 negative y

    public static final String VISION_SYSTEM_NAME = "main";
    public static final Matrix<N3, N1> DRIVETRAIN_STD_DEV_MA = VecBuilder.fill(1, 1, 0);
    public static final double IMPORTANT_MULTIPLICATION_VALUE = 0.1;

    public static final double MIN_AMBIGUITY = 0.17;

    public static final String TRACKING_CAMERA_NAME = "Tracking-Camera";

    public static final double MAX_AMBIGUITY = 0.7;
}