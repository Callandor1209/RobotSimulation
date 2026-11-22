// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLogOutput;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.MotionMagicVelocityTorqueCurrentFOC;
import com.ctre.phoenix6.controls.PositionVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.simulation.DCMotorSim;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.MotorSimTalonFX;
import frc.robot.util.constants.IndexerConstants;
import frc.robot.util.constants.KickerConstants;

public class IndexerSubsystem extends SubsystemBase {

  final MotionMagicVelocityTorqueCurrentFOC m_kickerRequest = new MotionMagicVelocityTorqueCurrentFOC(0).withSlot(0);
  final MotionMagicVelocityTorqueCurrentFOC m_spindexerVelocityRequest = new MotionMagicVelocityTorqueCurrentFOC(0).withSlot(1);
  final PositionVoltage m_spindexerPositionRequest = new PositionVoltage(0).withSlot(0);

  private final TalonFX _spindexerMotor;
  private TalonFX _kickerMotor = new TalonFX(RobotMap.INDEXER_KICKER_MOTOR_CAN_ID, Robot.CAN);

  private DCMotorSim _spindexerMotorSim;
  private DCMotorSim _kickerMotorSim;

  private double _targetSpindexerSpeed = 0;
  private double _targetKickerSpeed = 0;

  private double JKgMetersSquared = .02;
  private double kGearRatio = 12;

  private MotorSimTalonFX kickerSim;
  private MotorSimTalonFX indexerSim;

  /** Creates a new SpindexerSubsystem. */
  public IndexerSubsystem() {

    this._spindexerMotor = new TalonFX(RobotMap.INDEXER_SPINDEXER_MOTOR_CAN_ID, Robot.CAN);
    _spindexerMotor.getConfigurator().apply(createTalonFXConfigurationObjectForIndexer());
    _kickerMotor.getConfigurator().apply(createTalonFXConfigurationObjectForKicker());
    if (Robot.isSimulation()) {
      kickerSim = new MotorSimTalonFX("kicker1", _kickerMotor, 2,1, DCMotor.getKrakenX60(1));
      indexerSim = new MotorSimTalonFX("indexer", _spindexerMotor, 2,1, DCMotor.getKrakenX60(1));
    }
    

  }

  public void setKickerVelocity(double velocity) {
    _kickerMotor.setControl(m_kickerRequest.withVelocity(velocity));
    _targetKickerSpeed = velocity;
  }

  public void setSpindexerVelocity(double velocity) {
    _spindexerMotor.setControl(m_spindexerVelocityRequest.withVelocity(velocity));
    _targetSpindexerSpeed = velocity;
  }

  @AutoLogOutput
  public double getTargetSpindexerVelocity() {
    return _targetSpindexerSpeed;
  }

  @AutoLogOutput
  public double getTargetKickerVelocity() {
    return _targetKickerSpeed;
  }

  public void feed() {
    setSpindexerVelocity(IndexerConstants.FEED_SPINDEXER_SPEED);
    setKickerVelocity(IndexerConstants.FEED_KICKER_SPEED);
  }

  public void eject() {
    setSpindexerVelocity(IndexerConstants.EJECT_SPINDEXER_SPEED);
    setKickerVelocity(IndexerConstants.EJECT_KICKER_SPEED);
  }

  public double getSpindexerPosition() {
    return _spindexerMotor.getPosition().getValueAsDouble();
  }

  public void goToPosition(double position) {
    _spindexerMotor.setControl(m_spindexerPositionRequest.withPosition(position));

  }

  public void stop() {
    _spindexerMotor.set(0);
    _kickerMotor.set(0);
    //setKickerVelocity(IndexerConstants.STOP_KICKER_SPEED);
  }

  public void spindexerSet(double power) {
    _spindexerMotor.set(power);
  }

  public void kickerSet(double power) {
    _kickerMotor.set(power);
  }

  @AutoLogOutput
  public double getSpindexerVelocity() {
    return _spindexerMotor.getVelocity().getValueAsDouble();
  }

  @AutoLogOutput
  public double getKickerVelocity() {
    return _kickerMotor.getVelocity().getValueAsDouble();
  }


  private TalonFXConfiguration createTalonFXConfigurationObjectForIndexer() {
    // Need limits
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    talonFXConfiguration.MotionMagic.MotionMagicAcceleration = IndexerConstants.MOTION_MAGIC_ACCELERATION;
    talonFXConfiguration.MotionMagic.MotionMagicCruiseVelocity = IndexerConstants.MOTION_MAGIC_CRUISE_VELOCITY;
    talonFXConfiguration.MotionMagic.MotionMagicJerk = 1600;

    talonFXConfiguration.Slot0 = IndexerConstants.getSlot0ConfigsIndexer();
    talonFXConfiguration.Slot1 = IndexerConstants.getSlot1ConfigsIndexer();
    talonFXConfiguration.Audio.BeepOnBoot = false;
    talonFXConfiguration.Audio.BeepOnConfig = false;

    talonFXConfiguration.MotorOutput.NeutralMode = NeutralModeValue.Brake;

    talonFXConfiguration.CurrentLimits.StatorCurrentLimitEnable = true;
    talonFXConfiguration.CurrentLimits.StatorCurrentLimit = IndexerConstants.STATOR_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimit = IndexerConstants.SUPPLY_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimitEnable = true;
    return talonFXConfiguration;
  }

  private TalonFXConfiguration createTalonFXConfigurationObjectForKicker() {
    // Need limits
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    talonFXConfiguration.MotionMagic.MotionMagicAcceleration = KickerConstants.MOTION_MAGIC_ACCELERATION;
    talonFXConfiguration.MotionMagic.MotionMagicCruiseVelocity = KickerConstants.MOTION_MAGIC_CRUISE_VELOCITY;
    talonFXConfiguration.MotionMagic.MotionMagicJerk = 1600;

    talonFXConfiguration.Slot0 = KickerConstants.getSlot0ConfigsKicker();
    talonFXConfiguration.Audio.BeepOnBoot = false;
    talonFXConfiguration.Audio.BeepOnConfig = false;

    talonFXConfiguration.MotorOutput.NeutralMode = NeutralModeValue.Brake;

    talonFXConfiguration.CurrentLimits.StatorCurrentLimitEnable = true;
    talonFXConfiguration.CurrentLimits.StatorCurrentLimit = KickerConstants.STATOR_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimit = KickerConstants.SUPPLY_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimitEnable = true;
    return talonFXConfiguration;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run


  }

  @Override
  public void simulationPeriodic() {
    kickerSim.updateMotor();
    indexerSim.updateMotor();
  }
}
