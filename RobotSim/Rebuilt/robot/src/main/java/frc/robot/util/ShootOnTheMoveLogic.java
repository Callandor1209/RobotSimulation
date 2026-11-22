// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.util.Units;
import frc.robot.Robot;
import frc.robot.util.Field.FieldMeasurements;
import frc.robot.util.Field.FieldZones.Zones;
import frc.robot.util.constants.ShooterConstants;
import frc.robot.util.constants.TurretConstants;

/** Add your docs here. */
public class ShootOnTheMoveLogic {

  final static double TURRET_X = Units.inchesToMeters(-3.374);
  final static double TURRET_Y = Units.inchesToMeters(-4.53);

  public static Translation2d getRobotToGoalVector() {
    Translation2d position = getTurretPosition();
    double robotX = position.getX();
    double robotY = position.getY();
    double goalX = getSOTMTarget().getX();
    double goalY = getSOTMTarget().getY();
    double targetX = goalX - robotX; // horizontal distance from robot to goal
    double targetY = goalY - robotY; // vertical distance from robot to goal
    Translation2d targetPosition = new Translation2d(targetX, targetY); // vector from robot to goal
    Logger.recordOutput("1 robot to goal", targetPosition.getDistance(new Translation2d()));
    return targetPosition;
  }

  private static Translation2d getRobotVelocityVector() {
    ChassisSpeeds robotRelativeSpeeds = Robot.DRIVETRAIN_SUBSYSTEM.getSpeeds();
    ChassisSpeeds fieldRelative = ChassisSpeeds.fromRobotRelativeSpeeds(
        robotRelativeSpeeds,
        Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose().getRotation());

    Translation2d robotVelocity = new Translation2d(
        fieldRelative.vxMetersPerSecond,
        fieldRelative.vyMetersPerSecond);
    return robotVelocity;
  }

  public static Translation2d calculateShotVector() {

    Translation2d targetPosition = getRobotToGoalVector(); // vector from robot to goal
    double shotTime = getEstimatedShotTime() + ShooterConstants.PHASE_DELAY.getAsDouble();
    Translation2d robotVelocity = getRobotVelocityVector(); // velocity vector of robot movement
    Translation2d shotVector = targetPosition.div(shotTime).minus(robotVelocity);

    return shotVector;
  }

  public static Translation2d calculateShotVectorForDistance() {

    Translation2d targetPosition = getRobotToGoalVector(); // vector from robot to goal
    double shotTime = getEstimatedShotTime();
    Translation2d robotVelocity = getRobotVelocityVector(); // velocity vector of robot movement
    Translation2d shotVector = targetPosition.div(shotTime).minus(robotVelocity);

    return shotVector;
  }

  @AutoLogOutput
  public static double calculateShootOnTheMoveAngleOffset() {
    Translation2d shotVector = calculateShotVector(); // vector from robot to estimated target
    Rotation2d pose2d = Robot.DRIVETRAIN_SUBSYSTEM.getGyroscopeRotation();
    double robotFieldAngle = pose2d.getDegrees();
    double shotFieldAngle = shotVector.getAngle().getDegrees(); // get field-relative angle from robot to estimated goal
    double turretAngle = Robot.TURRET_SUBSYSTEM.calculateGoalTrackingAngle(); // get turret angle to goal
    double turretOffsetAngle = -(shotFieldAngle - robotFieldAngle + turretAngle)
        * TurretConstants.SOTM_MULTIPLIER.getAsDouble();
    Logger.recordOutput("1 offset", turretOffsetAngle);
    Logger.recordOutput("1 turret angle", turretAngle);
    Logger.recordOutput("1 Shot field", shotFieldAngle);
    Logger.recordOutput("1 field", robotFieldAngle);
    // to find offset between estimated field-relative angle and current turret
    // angle, subtract current robot and turret angle

    return turretOffsetAngle;
  }

  @AutoLogOutput
  public static double calculateShootOnTheMoveAngleOffsetFeeding() {
    Translation2d shotVector = calculateShotVector(); // vector from robot to estimated target
    Rotation2d pose2d = Robot.DRIVETRAIN_SUBSYSTEM.getGyroscopeRotation();
    double robotFieldAngle = pose2d.getDegrees();
    double shotFieldAngle = shotVector.getAngle().getDegrees(); // get field-relative angle from robot to estimated goal
    double turretAngle = Robot.TURRET_SUBSYSTEM.calculateFeedTrackingAngle(); // get turret angle to goal
    turretAngle %= 360;
    turretAngle += 360;
    


    double turretOffsetAngle = -(shotFieldAngle - robotFieldAngle + turretAngle);
    Logger.recordOutput("1 step 1", turretOffsetAngle);

    turretOffsetAngle %= 360;
    turretOffsetAngle += 360;
    turretOffsetAngle %= 360;

    double diffDueToMultiplier = 0;

    if (turretOffsetAngle >= 180) {
      turretOffsetAngle -= 360;
    }

    turretOffsetAngle *= TurretConstants.SOTM_MULTIPLIER.getAsDouble();
    
    Logger.recordOutput("1 step 2", turretOffsetAngle);
    Logger.recordOutput("1 multiplier", TurretConstants.SOTM_MULTIPLIER.getAsDouble());

    Logger.recordOutput("1 offset", turretOffsetAngle);
    Logger.recordOutput("1 turret angle", turretAngle);
    Logger.recordOutput("1 Shot field", shotFieldAngle);
    Logger.recordOutput("1 field", robotFieldAngle);
    // to find offset between estimated field-relative angle and current turret
    // angle, subtract current robot and turret angle

    return turretOffsetAngle;
  }

  private static double getEstimatedShotTime() {
    Translation2d trans2d = getTurretPosition();
    double robotX = trans2d.getX();
    double robotY = trans2d.getY();
    double goalX = getSOTMTarget().getX();
    double goalY = getSOTMTarget().getY();
    double velX = getRobotVelocityVector().getX();
    double velY = getRobotVelocityVector().getY();

    double distance = getRobotToGoalVector().getNorm();
    double t = Robot.SHOOTER_SUBSYSTEM.getShotTimeForDistance(distance);

    for (int i = 0; i < 20; i++) {
      double predictedX = robotX + velX * t;
      double predictedY = robotY + velY * t;
      double newDist = Math.hypot(goalX - predictedX, goalY - predictedY);
      double newT = Robot.SHOOTER_SUBSYSTEM.getShotTimeForDistance(newDist);
      t = newT;
    }

    return t;
  }

  public static double getEstimatedDistance() {
    Translation2d shotVector = calculateShotVectorForDistance();
    double estimatedVelocity = shotVector.getNorm();
    double estimatedTime = getEstimatedShotTime();
    double distance = estimatedVelocity * estimatedTime;
    Logger.recordOutput("Distance", distance);
    return distance;
  }

  @AutoLogOutput
  public static Translation2d getTurretPosition() {
    Pose2d robotPose = Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose();

    Translation2d turretOffset = new Translation2d(TURRET_X, TURRET_Y);

    Translation2d rotatedOffset = turretOffset.rotateBy(robotPose.getRotation());
    Logger.recordOutput("1 rotateoffset", rotatedOffset);

    Translation2d turretFieldPosition = robotPose.getTranslation().plus(rotatedOffset);
    Logger.recordOutput("1 turret field position", turretFieldPosition);

    return turretFieldPosition;
  }

  public static Translation2d getSOTMTarget() {
    Translation2d target = FieldMeasurements.getHub().toTranslation2d();
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getTurretOverride()) {
      if (null != Robot.TELEOP_DASHBOARD_SUBSYSTEM.getTurretMode())
        switch (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getTurretMode()) {
          case FEED -> target = FieldMeasurements.getFeedFar();
          case GOAL -> target = FieldMeasurements.getHub().toTranslation2d();
          case NONE -> target = FieldMeasurements.getHub().toTranslation2d();
          default -> {
          }
        }
    } else {
      if (Robot.FIELD_ZONES.isInOwnAllianceZone()) {
        target = FieldMeasurements.getHub().toTranslation2d();

      } else {

        if (Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose().getY() > FieldMeasurements.FIELD_WIDTH / 2) {
          target = FieldMeasurements.getFeedFar();
        } else {
          target = FieldMeasurements.getFeedClose();
        }

      }

    }
    return target;
  }

}
