// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import java.util.function.DoubleSupplier;

import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;

import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.ctre.phoenix6.signals.SensorDirectionValue;
import com.ctre.phoenix6.sim.ChassisReference;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.simulation.DCMotorSim;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.Field.FieldMeasurements;
import frc.robot.util.MechanismSim;
import frc.robot.util.MotorSimTalonFX;
import frc.robot.util.ShootOnTheMoveLogic;
import frc.robot.util.constants.TurretConstants;

public class TurretSubsystem extends SubsystemBase {
  private CANcoder _CANcoder = new CANcoder(RobotMap.TURRET_CANCODER_ID, Robot.CAN);
  private TalonFX _turretMotor = new TalonFX(RobotMap.TURRET_MOTOR_CAN_ID, Robot.CAN);
  private final Slot0Configs Slot0Configs = TurretConstants.getSlot0Configs();
  private double _targetAngle;
  private final TalonFXConfiguration _talonFXConfiguration = this.createTalonFXConfigurationObject();
  private final CANcoderConfiguration _CANcoderConfiguration = this.createCANcoderConfigurationObject();
  private Pose2d pose2d = Robot.DRIVETRAIN_SUBSYSTEM.getState().Pose;

  private MotorSimTalonFX turretSim;

  private CANcoderConfiguration createCANcoderConfigurationObject() {
    CANcoderConfiguration cc_cfg = new CANcoderConfiguration();
    cc_cfg.MagnetSensor.withMagnetOffset(TurretConstants.MAGNET_OFFSET);
    cc_cfg.MagnetSensor.SensorDirection = SensorDirectionValue.Clockwise_Positive;
    return cc_cfg;
  }

  private TalonFXConfiguration createTalonFXConfigurationObject() {
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    talonFXConfiguration.MotionMagic.MotionMagicAcceleration = TurretConstants.MOTION_MAGIC_ACCELERATION;
    talonFXConfiguration.MotionMagic.MotionMagicCruiseVelocity = TurretConstants.MOTION_MAGIC_CRUISE_VELOCITY;
    talonFXConfiguration.Slot0 = Slot0Configs;

    talonFXConfiguration.Feedback.FeedbackRemoteSensorID = _CANcoder.getDeviceID();
    talonFXConfiguration.Feedback.FeedbackSensorSource = FeedbackSensorSourceValue.FusedCANcoder;
    talonFXConfiguration.Feedback.RotorToSensorRatio = TurretConstants.ROTOR_TO_SENSOR_RATIO;
    talonFXConfiguration.Feedback.SensorToMechanismRatio = TurretConstants.ENCODER_TO_TURRET_RATIO;

    talonFXConfiguration.Audio.BeepOnBoot = false;
    talonFXConfiguration.Audio.BeepOnConfig = false;

    talonFXConfiguration.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitEnable = true;
    talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitEnable = true;
    talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitThreshold = TurretConstants.FORWARD_SOFT_LIMIT_POSITION;
    talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitThreshold = TurretConstants.REVERSE_SOFT_LIMIT_POSITION;

    talonFXConfiguration.CurrentLimits.StatorCurrentLimitEnable = true;
    talonFXConfiguration.CurrentLimits.StatorCurrentLimit = TurretConstants.STATOR_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimit = TurretConstants.SUPPLY_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimitEnable = true;
    return talonFXConfiguration;
  }

  /** Creates a new TurretSubsystem. */
  public TurretSubsystem() {
    _turretMotor.getConfigurator().apply(_talonFXConfiguration);
    _CANcoder.getConfigurator().apply(_CANcoderConfiguration);

    if(!Robot.isReal()){
      turretSim = new MotorSimTalonFX("turret", _turretMotor, 5.5,1, DCMotor.getKrakenX60(1)).withCANcoder(_CANcoder, ChassisReference.Clockwise_Positive, 1);

    }

    _turretMotor.setPosition(0);
  }

  public void suspendLimits() {
    var talonFXConfiguration = this.createTalonFXConfigurationObject();
    talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitEnable = false;
    talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitEnable = false;

    _turretMotor.getConfigurator().apply(talonFXConfiguration);
  }

  public void restoreLimits() {
    var talonFXConfiguration = this.createTalonFXConfigurationObject();
    _turretMotor.getConfigurator().apply(talonFXConfiguration);
  }

  public void setPowerManually(DoubleSupplier power) {
    Logger.recordOutput("Turret Power Manual", power.getAsDouble());
    _turretMotor.set(power.getAsDouble());
  }

  @AutoLogOutput
  public double getPower() {
    double power = _turretMotor.get();
    return power;
  }

  public void StopTurret() {
    _turretMotor.stopMotor();
  }

  @AutoLogOutput
  public double getCurrentAngle() {
    return getAngleFromPosition(getCurrentPosition());
  }

  @AutoLogOutput
  public double getCurrentPosition() {
    return _turretMotor.getPosition().getValueAsDouble();
  }

  private double getAngleFromPosition(double position) {
    double angle = position  * 360;
    return angle;
  }

  private double getPositionFromAngle(double angle) {
    double position = angle / 360;
    return position;
  }

  public double _calculateInternalRotationalTarget(double internalRotation, double externalTarget) {
    double diff = externalTarget - internalRotation;

    // finds the shortest distance
    while (diff > 180) {
      diff -= 360;
    }

    while (diff < -180) {
      diff += 360;
    }

    double targetAngle = internalRotation + diff;

    // if shortest path is out of range, go the other way
    if (internalRotation + diff > getAngleFromPosition(TurretConstants.FORWARD_SOFT_LIMIT_POSITION)) {
      targetAngle = internalRotation + diff - 360;
    }

    if (internalRotation + diff < getAngleFromPosition(TurretConstants.REVERSE_SOFT_LIMIT_POSITION)) {
      targetAngle = internalRotation + diff + 360;
    }

    return targetAngle;
  }

  public boolean atSetpoint() {
    Logger.recordOutput("Turret Diff", Math.abs(getCurrentAngle() - getTargetAngle()));
    return Math.abs(getCurrentAngle() - getTargetAngle()) < TurretConstants.SETPOINT_DEGREES_DIFF;
  }

  public void goToAngle(double angle) {
    double current = this.getCurrentAngle();
    // TODO: Change once we rezero correctly :)
    var targetAngle = _calculateInternalRotationalTarget(current, angle);
    _targetAngle = targetAngle;
    var targetPosition = getPositionFromAngle(targetAngle);
    _turretMotor.setControl(new MotionMagicVoltage(targetPosition));
  }

  public double getTargetAngle() {
    return _targetAngle;
  }

  public void goToTargetAngle() {
    goToAngle(_targetAngle);
  }

  public void incrementAngle(double increment) {
    setTargetAngle(getTargetAngle() + increment);
  }

  public void setTargetAngle(double angle) {
    double current = this.getCurrentAngle();
    var targetAngle = _calculateInternalRotationalTarget(current, angle);
    _targetAngle = targetAngle;
  }

  @AutoLogOutput
  public double getCurrent() {
    return _turretMotor.getMotorStallCurrent().getValueAsDouble();
  }

  @AutoLogOutput
  public double calculateGoalTrackingAngle() {
    // Check if the turret camera can see the AT we want
    pose2d = Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose();
    double targetAngle;
    if (Robot.VISION_LOCALIZATION_SUBSYSTEM.turretHasTarget()) {
      targetAngle = calculateGoalTrackingAngle2d();
    } else {
      targetAngle = calculateGoalTrackingAngleLocalization();
    }
    return targetAngle;
  }

  @AutoLogOutput
  public double calculateTrackingAngleSOTM() {
    double targetAngle;
    // Check if the turret camera can see the AT we want
    Logger.recordOutput("Own Zoe", Robot.FIELD_ZONES.isInOwnAllianceZone());
    if (Robot.FIELD_ZONES.isInOwnAllianceZone()) {
      pose2d = Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose();
      System.out.println("pose" + pose2d.getX());

      if (Robot.VISION_LOCALIZATION_SUBSYSTEM.turretHasTarget()) {
        targetAngle = calculateGoalTrackingAngle2d();
      } else {
        targetAngle = calculateGoalTrackingAngleLocalization();
      }

    } else {
      return calculateFeedTrackingAngle() + ShootOnTheMoveLogic.calculateShootOnTheMoveAngleOffsetFeeding();
    }

    return targetAngle + ShootOnTheMoveLogic.calculateShootOnTheMoveAngleOffset() + getTurretTurnOffset() + Robot.TURRET_OFFSET;
  }

  private double getTurretTurnOffset() {
    double speed = Robot.DRIVETRAIN_SUBSYSTEM.getSpeeds().omegaRadiansPerSecond / Robot.DRIVETRAIN_SUBSYSTEM.getMaxRotationalVelocity();

    return speed * TurretConstants.TURNING_OFFSET_VALUE;
  }

  @AutoLogOutput
  public double calculateFeedTrackingAngle() {
    pose2d = Robot.DRIVETRAIN_SUBSYSTEM.getWPIEstimatorPose();
    double targetAngle = calculateFeedTrackingAngleLocalization(ShootOnTheMoveLogic.getSOTMTarget());
    return targetAngle;

  }

  private double calculateGoalTrackingAngle2d() {
    return Robot.VISION_LOCALIZATION_SUBSYSTEM.getTurretCameraRotationDiff() + getCurrentAngle();
  }

  private double calculateFeedTrackingAngleLocalization(Translation2d trans) {
    double targetAngle;
    double centerX = trans.getX();
    double centerY = trans.getY();
    Translation2d transl = ShootOnTheMoveLogic.getTurretPosition();
    double turretX = centerX - transl.getX();
    double turretY = centerY - transl.getY();
    double oppositeLegLength = turretY;
    double adjacentLegLength = turretX;
    targetAngle = Math.atan2(oppositeLegLength, adjacentLegLength);
    targetAngle = targetAngle * 180 / Math.PI;
    double robotAngle = pose2d.getRotation().getDegrees();
    return robotAngle - targetAngle;
  }

  private double calculateGoalTrackingAngleLocalization() {
    double targetAngle;
    double centerX = FieldMeasurements.getHub().getX();
    double centerY = FieldMeasurements.getHub().getY();
    Translation2d trans = ShootOnTheMoveLogic.getTurretPosition();
    double turretX = centerX - trans.getX();
    double turretY = centerY - trans.getY();
    double oppositeLegLength = turretY;
    double adjacentLegLength = turretX;
    targetAngle = Math.atan2(oppositeLegLength, adjacentLegLength);
    targetAngle = targetAngle * 180 / Math.PI;
    double robotAngle = pose2d.getRotation().getDegrees();
    return robotAngle - targetAngle;
  }

  @AutoLogOutput
  public double calculateTrackingAngleWithSOTM() {
    double angleToGoal = this.calculateGoalTrackingAngle();
    double angleWithSOTM = angleToGoal; // + ShootOnTheMoveLogic.calculateShootOnTheMoveAngleOffset();
    return angleWithSOTM;
  }

  public double calculateGoToGyroAngle(double targetGyro) {
    double currentGyro = Robot.DRIVETRAIN_SUBSYSTEM.getGyroscopeRotation().getDegrees();

    return currentGyro - targetGyro;
  }

  public void resetPosition() {
    _turretMotor.setPosition(0);
  }

  @AutoLogOutput
  public double getVelX() {
    ChassisSpeeds robotSpeeds = Robot.DRIVETRAIN_SUBSYSTEM.getSpeeds();
    double vel_x = robotSpeeds.vxMetersPerSecond;
    return vel_x;
  }

  @AutoLogOutput
  public double getVelY() {
    ChassisSpeeds robotSpeeds = Robot.DRIVETRAIN_SUBSYSTEM.getSpeeds();
    double vel_y = robotSpeeds.vyMetersPerSecond;
    return vel_y;
  }

  @AutoLogOutput
  public double getSOTMOffsetAngle() {
    return 0; // ShootOnTheMoveLogic.calculateShootOnTheMoveAngleOffset();
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    
    Logger.recordOutput("Turret CANCoder Position", _CANcoder.getPosition().getValueAsDouble());
    Logger.recordOutput("Turret Rotor Position", _turretMotor.getRotorPosition().getValueAsDouble() / TurretConstants.ROTOR_TO_SENSOR_RATIO);
  }

  @Override
  public void simulationPeriodic() {
    turretSim.updateMotor();
  }

}
