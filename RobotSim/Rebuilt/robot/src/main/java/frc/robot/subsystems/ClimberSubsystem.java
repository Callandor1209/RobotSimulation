// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLogOutput;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.DutyCycleOut;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.simulation.DCMotorSim;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.MechanismSim;
import frc.robot.util.constants.ClimberConstants;

public class ClimberSubsystem extends SubsystemBase {

  private TalonFX _climbMotor = new TalonFX(RobotMap.CLIMBER_MOTOR_CAN_ID);
  private double _targetPosition = 0;
  private Slot0Configs Slot0Configs = ClimberConstants.getSlot0Configs();
  private DCMotorSim _climbSimMotor;
  private double JKgMetersSquared = .02;
  private double kGearRatio = 12;
  public final MotionMagicVoltage m_request = new MotionMagicVoltage(0);

  /** Creates a new ClimberSubsystem. */
  public ClimberSubsystem() {
    _climbMotor.getConfigurator().apply(createTalonFXConfigurationObject());

    if (Robot.isSimulation()) {
      _climbSimMotor = new DCMotorSim(
          LinearSystemId.createDCMotorSystem(DCMotor.getFalcon500(1), JKgMetersSquared, kGearRatio),
          DCMotor.getFalcon500(1));
      _climbMotor.setPosition(0);
    }
  }

  private TalonFXConfiguration createTalonFXConfigurationObject() {
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    talonFXConfiguration.MotionMagic.MotionMagicAcceleration = ClimberConstants.MOTION_MAGIC_ACCELERATION;
    talonFXConfiguration.MotionMagic.MotionMagicCruiseVelocity = ClimberConstants.MOTION_MAGIC_CRUISE_VELOCITY;
    talonFXConfiguration.MotionMagic.MotionMagicJerk = 1600;
    talonFXConfiguration.Slot0 = Slot0Configs;

    talonFXConfiguration.Feedback.RotorToSensorRatio = kGearRatio;

    talonFXConfiguration.Audio.BeepOnBoot = false;
    talonFXConfiguration.Audio.BeepOnConfig = false;

    talonFXConfiguration.MotorOutput.NeutralMode = NeutralModeValue.Brake;

    talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitEnable = true;
    talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitEnable = true;
    talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitThreshold = ClimberConstants.FORWARD_SOFT_LIMIT_POSITION;
    talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitThreshold = ClimberConstants.REVERSE_SOFT_LIMIT_POSITION;

    talonFXConfiguration.CurrentLimits.StatorCurrentLimitEnable = false;
    talonFXConfiguration.CurrentLimits.StatorCurrentLimit = ClimberConstants.STATOR_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimit = ClimberConstants.SUPPLY_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimitEnable = false;
    return talonFXConfiguration;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
  }

  @Override
  public void simulationPeriodic() {
    updateSim();
  }

  public boolean isAtTarget() {
    return Math.abs(getPosition() - getTargetPosition()) < .1;
  }

  private void updateSim() {
    var simState = _climbMotor.getSimState();

    // Battery voltage
    simState.setSupplyVoltage(RobotController.getBatteryVoltage());

    // Apply motor voltage to mechanism sim
    _climbSimMotor.setInputVoltage(simState.getMotorVoltage());
    _climbSimMotor.update(0.020);

    double mechanismPosition = _climbSimMotor.getAngularPositionRotations();

    double rotorPosition = mechanismPosition * kGearRatio;
    // Convert mechanism speed to rotor speed
    double rotorRPS = (_climbSimMotor.getAngularVelocityRPM() / 60.0) * kGearRatio;

    // ONLY set velocity — let Phoenix integrate position
    simState.setRotorVelocity(rotorRPS);
    simState.setRawRotorPosition(rotorPosition);
    MechanismSim.updateClimberRotationTotal(rotorPosition);
  }

  @AutoLogOutput
  public double getPower() {
    return _climbMotor.get();
  }

  public void setManually(double speed) {
    _climbMotor.setControl(new DutyCycleOut(speed));
  }

  public void stop() {
    _climbMotor.setControl(new DutyCycleOut(0));
  }

  public void goToPosition(double setpoint) {
    this.setTargetPosition(setpoint);
    _climbMotor.setControl(m_request.withPosition(setpoint));
  }

  public void goToTargetPosition() {
    _climbMotor.setControl(m_request.withPosition(_targetPosition));
  }

  @AutoLogOutput
  public double getPosition() {
    return _climbMotor.getPosition().getValueAsDouble();
  }

  @AutoLogOutput
  public double getTargetPosition() {
    return _targetPosition;
  }

  public void setTargetPosition(double targetPosition) {
    _targetPosition = targetPosition;
  }
}
