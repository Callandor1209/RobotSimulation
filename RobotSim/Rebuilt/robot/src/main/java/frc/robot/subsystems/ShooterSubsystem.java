// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLogOutput;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.MotionMagicExpoTorqueCurrentFOC;
import com.ctre.phoenix6.controls.MotionMagicVelocityTorqueCurrentFOC;
import com.ctre.phoenix6.controls.MotionMagicVelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.ctre.phoenix6.sim.ChassisReference;

import edu.wpi.first.math.interpolation.InterpolatingDoubleTreeMap;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.simulation.DCMotorSim;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.MotorSimTalonFX;
import frc.robot.util.constants.ShooterConstants;

public class ShooterSubsystem extends SubsystemBase {
  /** Creates a new ShooterSubsystem. */
  private TalonFX _shooterMotor = new TalonFX(RobotMap.SHOOTER_MOTOR_CAN_ID, Robot.CAN);
  private TalonFX _shooterFollowerMotor = new TalonFX(RobotMap.SHOOTER_FOLLOWER_MOTOR_CAN_ID, Robot.CAN);
  private InterpolatingDoubleTreeMap shooterSpeedMap = new InterpolatingDoubleTreeMap();
  private InterpolatingDoubleTreeMap shotTimeMap = new InterpolatingDoubleTreeMap();
  final MotionMagicVelocityTorqueCurrentFOC m_request = new MotionMagicVelocityTorqueCurrentFOC(0).withSlot(0);
  private final Slot0Configs Slot0Configs = ShooterConstants.getSlot0Configs();
  private final TalonFXConfiguration _talonFXConfiguration = this.createTalonFXConfigurationObject();
  private double targetSpeed = 0;
  private MotorSimTalonFX shooterSim;

  private DCMotorSim _shooterMotorSim;
  private DCMotorSim _shooterMotorFollowerSim;
  private double JKgMetersSquared = .02;
  private double kGearRatio = 12;

  private TalonFXConfiguration createTalonFXConfigurationObject() {
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    talonFXConfiguration.MotionMagic.MotionMagicAcceleration = ShooterConstants.MOTION_MAGIC_ACCELERATION;
    talonFXConfiguration.MotionMagic.MotionMagicCruiseVelocity = ShooterConstants.MOTION_MAGIC_CRUISE_VELOCITY;
    talonFXConfiguration.MotionMagic.MotionMagicJerk = 4000; // Target jerk of 4000 rps/s/s (0.1 seconds)
    talonFXConfiguration.Slot0 = Slot0Configs;

    talonFXConfiguration.Audio.BeepOnBoot = false;
    talonFXConfiguration.Audio.BeepOnConfig = false;

    talonFXConfiguration.MotorOutput.NeutralMode = NeutralModeValue.Coast;

    talonFXConfiguration.CurrentLimits.StatorCurrentLimitEnable = true;
    talonFXConfiguration.CurrentLimits.StatorCurrentLimit = ShooterConstants.STATOR_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimit = ShooterConstants.SUPPLY_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimitEnable = true;
    return talonFXConfiguration;
  }

  public ShooterSubsystem() {

    if(!Robot.isReal()){
      shooterSim = new MotorSimTalonFX("flywheel", _shooterMotor, 1,2, DCMotor.getKrakenX60(2)).withFOC();

    }
    _shooterFollowerMotor.getConfigurator().apply(_talonFXConfiguration);
    _shooterMotor.getConfigurator().apply(_talonFXConfiguration);
    _shooterFollowerMotor.setControl(new Follower(_shooterMotor.getDeviceID(), MotorAlignmentValue.Opposed));
    populateShooterSpeedMap();
    populateShotTimeMap();
  }

  private void populateShooterSpeedMap() {
    var array = ShooterConstants.DISTANCE_SHOOTER_SPEED_PAIRS;
    for (int i = 0; i < array.length; i++) {
      shooterSpeedMap.put(array[i][0], array[i][1]);
    }
  }

  private void populateShotTimeMap() {
    var array = ShooterConstants.DISTANCE_SHOT_TIME_PAIRS;
    for (int i = 0; i < array.length; i++) {
      shotTimeMap.put(array[i][0], array[i][1]);
    }
  }

  public void setPowerManually(double speed) {
    _shooterMotor.set(speed);
  }

  public void stopShooting() {
    _shooterMotor.set(0);
  }

  public double getShooterSpeedForDistance(double distance) {
    double angle = shooterSpeedMap.get(distance);
    return angle + Robot.SHOOT_OFFSET + ShooterConstants.SHOOT_OFFSET;
  }

  public double getShotTimeForDistance(double distance) {
    double angle = shotTimeMap.get(distance);
    return angle;
  }

  @AutoLogOutput
  public double getRPS() {
    return _shooterMotor.getVelocity().getValueAsDouble();
  }

  @AutoLogOutput
  public double getFollowerRPS() {
    return _shooterFollowerMotor.getVelocity().getValueAsDouble();
  }

  @AutoLogOutput
  public double getTargetSpeed() {
    return targetSpeed;
  }

  public void runShooterAtSpeed(double speed) {
    targetSpeed = speed;
    _shooterMotor.setControl(m_request.withVelocity(speed));
  }

  public boolean shooterAtSpeed() {
    double currentSpeed = this.getRPS();
    double targetSpeed = this.targetSpeed;
    double absDiff = Math.abs(targetSpeed - currentSpeed);
    return absDiff < ShooterConstants.IS_AT_TARGET_SPEED_BUFFER;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
  }

  public void shoot() {
    _shooterMotor.setControl(m_request.withVelocity(ShooterConstants.TARGET_SPEED_SHOOTING.getAsDouble()));
  }

  public boolean isAtShootSpeed() {
    return Math.abs(getRPS() - ShooterConstants.TARGET_SPEED_SHOOTING.getAsDouble()) < ShooterConstants.SHOOT_SPEED_DIFF_MAX;
  }

  public void stop() {
    _shooterMotor.set(0);
  }

  @Override
  public void simulationPeriodic() {
  }

    public TalonFX getMotor(){
    return _shooterMotor;
  }
}
