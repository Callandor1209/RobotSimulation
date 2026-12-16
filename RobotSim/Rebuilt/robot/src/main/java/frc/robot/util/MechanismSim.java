package frc.robot.util;

import org.littletonrobotics.junction.Logger;

import com.ctre.phoenix6.hardware.TalonFX;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import frc.robot.Robot;

public class MechanismSim {

    private static Pose3d intakePose = new Pose3d(0.25, 0.125, 0.245, new Rotation3d());
    private static double intakeRotationRand = 0;

    private static Pose3d turretPose = new Pose3d(-0.05, -0.08, 0, new Rotation3d());
    private static double turretRotationRand;

    private static Pose3d climberPose = new Pose3d(-0.24, 0.09, 0.48, new Rotation3d());
    private static double climberRotationRand;

    public static void periodic(){
        turretPose = new Pose3d(-0.05, -0.08, 0, new Rotation3d(0, 0, Math.toRadians(Robot.TURRET_SUBSYSTEM.getCurrentAngle())));
        intakePose = new Pose3d(0.25, 0.125, 0.245, new Rotation3d(0, Math.toRadians(Robot.INTAKE_PIVOT_SUBSYSTEM.getIntakePivotMotorPosition()),0));
                Logger.recordOutput("MechSim/Intake", intakePose);
                        Logger.recordOutput("MechSim/Turret", turretPose);
    }

    // Intake methods
    public static void updateIntakeRotationChange(double intakeRotationChangeRad) {
        intakeRotationRand += intakeRotationChangeRad;
        updateIntakeRotationTotal(intakeRotationRand);
    }

    public static void updateIntakeRotationTotal(double intakeRotationTotalRad) {
        intakeRotationRand = intakeRotationTotalRad;
        intakePose = new Pose3d(intakePose.getX(), intakePose.getY(), intakePose.getZ(),
                new Rotation3d(0, intakeRotationRand, 0));
        Logger.recordOutput("MechSim/Intake", intakePose);
    }

    // Turret methods
    public static void updateTurretRotationChange(double turretRotationChangeRad) {
        turretRotationRand += turretRotationChangeRad;
        updateTurretRotationTotal(turretRotationRand);

    }

    public static void updateTurretRotationTotal(double turretRotationTotalRad) {
        turretRotationRand = turretRotationTotalRad;
        turretPose = new Pose3d(turretPose.getX(), turretPose.getY(), turretPose.getZ(),
                new Rotation3d(0, 0, turretRotationRand));
        Logger.recordOutput("MechSim/Turret", turretPose);
    }

    // Climber methods
    public static void updateClimberRotationChange(double climberRotationChangeRad) {
        climberRotationRand += climberRotationChangeRad;
        updateClimberRotationTotal(climberRotationRand);
    }

    public static void updateClimberRotationTotal(double climberRotationTotalRad) {
        climberRotationRand = climberRotationTotalRad;
        climberPose = new Pose3d(climberPose.getX(), climberPose.getY(), climberPose.getZ(),
                new Rotation3d(0, climberRotationRand, 0));
        Logger.recordOutput("MechSim/Climber", climberPose);
    }
}
