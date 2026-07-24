// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLogOutput;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.MotionMagicVelocityVoltage;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.TalonFX;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.RobotMap;
import frc.robot.util.IntakeConstants;

public class IntakeRollerSubsystem extends SubsystemBase {
  /** Creates a new IntakeRollerSubsystem. */

  private TalonFX _intakeRollerMotor = new TalonFX(RobotMap.intakeMotorID);

  private Slot0Configs slot0ConfigsIntakeRoller = IntakeConstants.getSlot0ConfigsIntake();

  private MotionMagicVelocityVoltage _velocityMotionMagicVoltage = new MotionMagicVelocityVoltage(0).withSlot(0);
  private MotionMagicVoltage _positionMotionMagicVoltage = new MotionMagicVoltage(0).withSlot(1);

  
  public IntakeRollerSubsystem() {
    _intakeRollerMotor.getConfigurator().apply(createTalonFXConfigurationObjectForIntake());

  }


  private TalonFXConfiguration createTalonFXConfigurationObjectForIntake() {
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    var motionMagicConfigs = talonFXConfiguration.MotionMagic;
    motionMagicConfigs.MotionMagicAcceleration = 400; // Target acceleration of 400 rps/s (0.25 seconds to max)
    motionMagicConfigs.MotionMagicJerk = 4000; // Target jerk of 4000 rps/s/s (0.1 seconds)
    talonFXConfiguration.Slot0 = slot0ConfigsIntakeRoller;

    talonFXConfiguration.Feedback.SensorToMechanismRatio = IntakeConstants.GEAR_RATIO_ROLLER;
    return talonFXConfiguration;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
  }

  public void setIntakeMotorSpeed(double speed) {
    _intakeRollerMotor.set(speed);
  }

  public void stopIntakeMotor() {
    _intakeRollerMotor.set(0);
  }

  @AutoLogOutput
  public double getIntakeMotorPower() {
    return _intakeRollerMotor.getVelocity().getValueAsDouble();
  }
}
