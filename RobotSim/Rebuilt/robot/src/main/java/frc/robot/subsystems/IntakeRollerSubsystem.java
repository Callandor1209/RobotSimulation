// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLogOutput;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.Slot1Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.MotionMagicVelocityVoltage;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.MotorAlignmentValue;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.simulation.DCMotorSim;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.MotorSimTalonFX;
import frc.robot.util.constants.IntakeConstants;

public class IntakeRollerSubsystem extends SubsystemBase {
  /** Creates a new IntakeRollerSubsystem. */
  private TalonFX _intakeFollowerMotor = new TalonFX(RobotMap.INTAKE_FOLLOWER_MOTOR_CAN_ID, Robot.CAN);
  private TalonFX _intakeRollerMotor = new TalonFX(RobotMap.INTAKE_ROLLER_MOTOR_CAN_ID, Robot.CAN);
  private Slot0Configs slot0ConfigsIntakeRoller = IntakeConstants.getSlot0ConfigsIntake();
  private Slot1Configs slot1ConfigsIntakeRoller = IntakeConstants.getSlot1ConfigsIntake();
  private MotionMagicVelocityVoltage _velocityMotionMagicVoltage = new MotionMagicVelocityVoltage(0).withSlot(0);
  private MotionMagicVoltage _positionMotionMagicVoltage = new MotionMagicVoltage(0).withSlot(1);
  private DCMotorSim _intakeRollerMotorSim;
  private DCMotorSim _intakeFollowerMotorSim;
  private MotorSimTalonFX intakeSim;

  private double JKgMetersSquared = .02;
  private double kGearRatio = 12;

  public IntakeRollerSubsystem() {
    _intakeRollerMotor.getConfigurator().apply(createTalonFXConfigurationObjectForIntake());
    _intakeFollowerMotor.getConfigurator().apply(createTalonFXConfigurationObjectForIntake());

        if(!Robot.isReal()){
      intakeSim = new MotorSimTalonFX("intake_lower", _intakeRollerMotor, 2,2, DCMotor.getKrakenX60(2));

    }

    _intakeFollowerMotor.setControl(new Follower(_intakeRollerMotor.getDeviceID(), MotorAlignmentValue.Aligned));
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run

  }

  @Override
  public void simulationPeriodic() {
    intakeSim.updateMotor();
    
  }

  public void intakeSpeedScale() {

    double speed = 0;

    if (Robot.DRIVETRAIN_SUBSYSTEM.getState().Speeds.vxMetersPerSecond > 0)
      speed = Robot.DRIVETRAIN_SUBSYSTEM.getState().Speeds.vxMetersPerSecond
          / Robot.DRIVETRAIN_SUBSYSTEM.getMaxVelocity();

    double speedIntake = .7 + ((1 - .7) / 3) * speed;

    _intakeRollerMotor.set(-speedIntake);
  }

  public boolean isIntaking() {
    return Math.abs(getIntakeMotorPower()) > .5;
  }

  public void setIntakeMotorSpeed(double speed) {
    _intakeRollerMotor.set(speed);
  }

  public void stopIntakeMotor() {
    _intakeRollerMotor.set(0);
  }

  public void intakeRollerAgitate() {
    _intakeRollerMotor.set(IntakeConstants.INTAKE_ROLLER_AGITATE_SPEED);
  }

  public void setIntakeSpeedManual(double speed) {
    _intakeRollerMotor.set(speed);
  }

  public void rotateIntakeOnce() {
    _intakeRollerMotor.setControl(_positionMotionMagicVoltage.withPosition(_intakeRollerMotor.get() + 1));
  }

  public void rotateIntakeOnceBackwards() {
    _intakeRollerMotor.setControl(_positionMotionMagicVoltage.withPosition(_intakeRollerMotor.get() - 1));
  }

  private TalonFXConfiguration createTalonFXConfigurationObjectForIntake() {
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    var motionMagicConfigs = talonFXConfiguration.MotionMagic;
    motionMagicConfigs.MotionMagicAcceleration = 400; // Target acceleration of 400 rps/s (0.25 seconds to max)
    motionMagicConfigs.MotionMagicJerk = 4000; // Target jerk of 4000 rps/s/s (0.1 seconds)
    talonFXConfiguration.Slot0 = slot0ConfigsIntakeRoller;
    talonFXConfiguration.Slot1 = slot1ConfigsIntakeRoller;

    talonFXConfiguration.Feedback.SensorToMechanismRatio = IntakeConstants.GEAR_RATIO_ROLLER;
    return talonFXConfiguration;
  }

  @AutoLogOutput
  public double getIntakeFollowerMotorPower() {
    return _intakeFollowerMotor.getVelocity().getValueAsDouble();
  }

  @AutoLogOutput
  public double getIntakeMotorPower() {
    return _intakeRollerMotor.getVelocity().getValueAsDouble();
  }

  @AutoLogOutput
  public double getIntakePosition() {
    return _intakeRollerMotor.getPosition().getValueAsDouble();
  }

}
