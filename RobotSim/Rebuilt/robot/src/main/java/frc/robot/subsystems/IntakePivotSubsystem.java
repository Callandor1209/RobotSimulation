// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;

import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.DutyCycleOut;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.ctre.phoenix6.signals.SensorDirectionValue;
import com.ctre.phoenix6.sim.ChassisReference;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.simulation.DCMotorSim;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.MechanismSim;
import frc.robot.util.MotorSimTalonFX;
import frc.robot.util.constants.IntakeConstants;

public class IntakePivotSubsystem extends SubsystemBase {
  /** Creates a new IntakePivotSubsystem. */
  private double JKgMetersSquared = .02;
  private double kGearRatio = IntakeConstants.GEAR_RATIO;

  private CANcoder _CANcoder = new CANcoder(RobotMap.INTAKE_CANCODER_ID, Robot.CAN);

  private TalonFX _intakePivotMotor = new TalonFX(RobotMap.INTAKE_PIVOT_MOTOR_CAN_ID, Robot.CAN);
  private Slot0Configs slot0ConfigsIntakePivot = IntakeConstants.getSlot0ConfigsIntakePivot();

  private DCMotorSim _intakePivotMotorSim;

  public boolean intakeExtended;
  private double _targetPosition;

  private final TalonFXConfiguration _talonFXConfiguration = this.createTalonFXConfigurationObjectForIntakePivot();

  private MotionMagicVoltage _motionMagicVoltage = new MotionMagicVoltage(0);

  private MotorSimTalonFX intakePivotSim;

  public IntakePivotSubsystem() {

    _intakePivotMotor.getConfigurator().apply(createTalonFXConfigurationObjectForIntakePivot());
    _CANcoder.getConfigurator().apply(createCANcoderConfigurationObject());

    intakeExtended = false;
    if (Robot.isSimulation()) {
      intakePivotSim = new MotorSimTalonFX("deploy", _intakePivotMotor,-IntakeConstants.ROTOR_TO_SENSOR_RATIO * IntakeConstants.SENSOR_TO_MECHANISM_RATIO ,1, DCMotor.getKrakenX60(1)).withCANcoder(_CANcoder, ChassisReference.Clockwise_Positive, IntakeConstants.SENSOR_TO_MECHANISM_RATIO);
    }

    _intakePivotMotor.setPosition(0);

  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    Logger.recordOutput("Intake Pivot CANCoder Position", _CANcoder.getPosition().getValueAsDouble());
  }

  public void zeroMotor() {
    _intakePivotMotor.setPosition(0);
  }

  public void suspendLimits() {
    _talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitEnable = false;
    _talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitEnable = false;
    _intakePivotMotor.getConfigurator().apply(_talonFXConfiguration.SoftwareLimitSwitch);
  }

  public void restoreLimits() {
    _talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitEnable = true;
    _talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitEnable = true;
    _intakePivotMotor.getConfigurator().apply(_talonFXConfiguration);
  }

  @Override
  public void simulationPeriodic() {
  }

  public void setIntakePivotMotorPower(double speed) {
    _intakePivotMotor.setControl(new DutyCycleOut(speed));
  }

  public void stopIntakePivot() {
    _intakePivotMotor.set(0);
  }

  @AutoLogOutput
  public double getTargetPosition() {
    return _targetPosition;
  }

  public void resetPosition() {
    _CANcoder.setPosition(0);
  }

  @AutoLogOutput
  public double getIntakePivotMotorPower() {
    return _intakePivotMotor.getVelocity().getValueAsDouble();
  }

  @AutoLogOutput
  public double getIntakePivotMotorPosition() {
    return _intakePivotMotor.getPosition().getValueAsDouble();
  }

  public void setTargetPosition(double position) {
    _targetPosition = position;
  }

  public void goToTargetPosition() {
    _intakePivotMotor.setControl(_motionMagicVoltage.withPosition(_targetPosition));
  }

  @AutoLogOutput
  public boolean isIntakeExtended() {
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getIntakeExtend()) return true;
    return Math.abs(getIntakePivotMotorPosition() - IntakeConstants.EXTENDED_POSITION) < IntakeConstants.AT_POSITION_TOLERANCE;

  }

  public boolean isIntakeRetracted() {
    if (Math.abs(getIntakePivotMotorPosition()
        - IntakeConstants.RETRACTED_POSITION) < IntakeConstants.AT_POSITION_TOLERANCE) {
      return true;
    }
    return false;
  }

  @AutoLogOutput
  public boolean isAtTargetPosition() {
    return Math.abs(_targetPosition - getIntakePivotMotorPosition()) < IntakeConstants.AT_POSITION_TOLERANCE;
  }

  public void intakeGoToPosition(double position) {
    _targetPosition = position;
    _intakePivotMotor.setControl(_motionMagicVoltage.withPosition(position));
  }

  private TalonFXConfiguration createTalonFXConfigurationObjectForIntakePivot() {
    // Need limits
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    talonFXConfiguration.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;
    // talonFXConfiguration.Feedback.SensorToMechanismRatio = -1.0;

    talonFXConfiguration.MotionMagic.MotionMagicAcceleration = IntakeConstants.MOTION_MAGIC_ACCELERATION;
    talonFXConfiguration.MotionMagic.MotionMagicCruiseVelocity = IntakeConstants.MOTION_MAGIC_CRUISE_VELOCITY;
    talonFXConfiguration.MotionMagic.MotionMagicJerk = 1600;
    talonFXConfiguration.Slot0 = slot0ConfigsIntakePivot;

    talonFXConfiguration.Feedback.FeedbackRemoteSensorID = _CANcoder.getDeviceID();
    talonFXConfiguration.Feedback.FeedbackSensorSource = FeedbackSensorSourceValue.FusedCANcoder;
    talonFXConfiguration.Feedback.SensorToMechanismRatio = IntakeConstants.SENSOR_TO_MECHANISM_RATIO;
    talonFXConfiguration.Feedback.RotorToSensorRatio = IntakeConstants.ROTOR_TO_SENSOR_RATIO;

    talonFXConfiguration.Audio.BeepOnBoot = false;
    talonFXConfiguration.Audio.BeepOnConfig = false;

    talonFXConfiguration.MotorOutput.NeutralMode = NeutralModeValue.Brake;

    talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitEnable = true;
    talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitEnable = true;
    talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitThreshold = IntakeConstants.FORWARD_SOFT_LIMIT_POSITION;
    talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitThreshold = IntakeConstants.REVERSE_SOFT_LIMIT_POSITION;

    talonFXConfiguration.CurrentLimits.StatorCurrentLimitEnable = true;
    talonFXConfiguration.CurrentLimits.StatorCurrentLimit = IntakeConstants.STATOR_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimit = IntakeConstants.SUPPLY_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimitEnable = true;
    return talonFXConfiguration;
  }

  private CANcoderConfiguration createCANcoderConfigurationObject() {
    CANcoderConfiguration cc_cfg = new CANcoderConfiguration();
    cc_cfg.MagnetSensor.withMagnetOffset(Robot.isSimulation() ? 0 : IntakeConstants.MAGNET_OFFSET);
    cc_cfg.MagnetSensor.SensorDirection = SensorDirectionValue.Clockwise_Positive;
    return cc_cfg;
  }

}
