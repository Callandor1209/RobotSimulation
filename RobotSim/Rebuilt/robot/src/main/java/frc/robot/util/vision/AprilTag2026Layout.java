package frc.robot.util.vision;

import java.util.ArrayList;
import java.util.List;

import edu.wpi.first.apriltag.AprilTag;
import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Quaternion;
import edu.wpi.first.math.geometry.Rotation3d;

/** 2026 AprilTag field layout */
public class AprilTag2026Layout {

    private static List<AprilTag> list = new ArrayList<AprilTag>();

    private static AprilTag at1 = new AprilTag(1, new Pose3d(11.8779798, 7.4247756, 0.889,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at2 = new AprilTag(2, new Pose3d(11.9154194, 4.63804, 1.12395,
            new Rotation3d(new Quaternion(0.7071067811865476, 0.0, 0.0, 0.7071067811865476))));
    private static AprilTag at3 = new AprilTag(3, new Pose3d(11.3118646, 4.3902376, 1.12395,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at4 = new AprilTag(4, new Pose3d(11.3118646, 4.0346376, 1.12395,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at5 = new AprilTag(5, new Pose3d(11.9154194, 3.4312352, 1.12395,
            new Rotation3d(new Quaternion(-0.7071067811865475, -0.0, 0.0, 0.7071067811865476))));
    private static AprilTag at6 = new AprilTag(6, new Pose3d(11.8779798, 0.6444996, 0.889,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at7 = new AprilTag(7,
            new Pose3d(11.9528844, 0.6444996, 0.889, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at8 = new AprilTag(8, new Pose3d(12.2710194, 3.4312352, 1.12395,
            new Rotation3d(new Quaternion(-0.7071067811865475, -0.0, 0.0, 0.7071067811865476))));
    private static AprilTag at9 = new AprilTag(9,
            new Pose3d(12.5191774, 3.6790376, 1.12395, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at10 = new AprilTag(10,
            new Pose3d(12.5191774, 4.0346376, 1.12395, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at11 = new AprilTag(11, new Pose3d(12.2710194, 4.63804, 1.12395,
            new Rotation3d(new Quaternion(0.7071067811865476, 0.0, 0.0, 0.7071067811865476))));
    private static AprilTag at12 = new AprilTag(12,
            new Pose3d(11.9528844, 7.4247756, 0.889, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at13 = new AprilTag(13, new Pose3d(16.5333172, 7.4033126, 0.55245,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at14 = new AprilTag(14, new Pose3d(16.5333172, 6.9715126, 0.55245,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at15 = new AprilTag(15, new Pose3d(16.5329616, 4.3235626, 0.55245,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at16 = new AprilTag(16, new Pose3d(16.5329616, 3.8917626, 0.55245,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at17 = new AprilTag(17,
            new Pose3d(4.6630844, 0.6444996, 0.889, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at18 = new AprilTag(18, new Pose3d(4.6256194, 3.4312352, 1.12395,
            new Rotation3d(new Quaternion(-0.7071067811865475, -0.0, 0.0, 0.7071067811865476))));
    private static AprilTag at19 = new AprilTag(19,
            new Pose3d(5.2291742, 3.6790376, 1.12395, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at20 = new AprilTag(20,
            new Pose3d(5.2291742, 4.0346376, 1.12395, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at21 = new AprilTag(21, new Pose3d(4.6256194, 4.63804, 1.12395,
            new Rotation3d(new Quaternion(0.7071067811865476, 0.0, 0.0, 0.7071067811865476))));
    private static AprilTag at22 = new AprilTag(22,
            new Pose3d(4.6630844, 7.4247756, 0.889, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at23 = new AprilTag(23, new Pose3d(4.5881798, 7.4247756, 0.889,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at24 = new AprilTag(24, new Pose3d(4.2700194, 4.63804, 1.12395,
            new Rotation3d(new Quaternion(0.7071067811865476, 0.0, 0.0, 0.7071067811865476))));
    private static AprilTag at25 = new AprilTag(25, new Pose3d(4.0218614, 4.3902376, 1.12395,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at26 = new AprilTag(26, new Pose3d(4.0218614, 4.0346376, 1.12395,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at27 = new AprilTag(27, new Pose3d(4.2700194, 3.4312352, 1.12395,
            new Rotation3d(new Quaternion(-0.7071067811865475, -0.0, 0.0, 0.7071067811865476))));
    private static AprilTag at28 = new AprilTag(28, new Pose3d(4.5881798, 0.6444996, 0.889,
            new Rotation3d(new Quaternion(6.123233995736766e-17, 0.0, 0.0, 1.0))));
    private static AprilTag at29 = new AprilTag(29,
            new Pose3d(0.007747, 0.6659626, 0.55245, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at30 = new AprilTag(30,
            new Pose3d(0.007747, 1.0977626, 0.55245, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at31 = new AprilTag(31,
            new Pose3d(0.0080772, 3.7457126, 0.55245, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));
    private static AprilTag at32 = new AprilTag(32,
            new Pose3d(0.0080772, 4.1775126, 0.55245, new Rotation3d(new Quaternion(1.0, 0.0, 0.0, 0.0))));

    private static double length = 16.541;
    private static double width = 8.069;

    public static AprilTagFieldLayout getFieldLayout() {
        createList();
        return new AprilTagFieldLayout(list, length, width);
    }

    public static void createList() {
        list.add(at1);
        list.add(at2);
        list.add(at3);
        list.add(at4);
        list.add(at5);
        list.add(at6);
        list.add(at7);
        list.add(at8);
        list.add(at9);
        list.add(at10);
        list.add(at11);
        list.add(at12);
        list.add(at13);
        list.add(at14);
        list.add(at15);
        list.add(at16);
        list.add(at17);
        list.add(at18);
        list.add(at19);
        list.add(at20);
        list.add(at21);
        list.add(at22);
        list.add(at23);
        list.add(at24);
        list.add(at25);
        list.add(at26);
        list.add(at27);
        list.add(at28);
        list.add(at29);
        list.add(at30);
        list.add(at31);
        list.add(at32);
    }
}