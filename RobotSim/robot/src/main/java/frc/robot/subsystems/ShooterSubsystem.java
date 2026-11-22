// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.DutyCycleOut;
import com.ctre.phoenix6.controls.MotionMagicVelocityVoltage;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.motorcontrol.Talon;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.ShooterConstants;
import frc.robot.util.MotorSimTalonFX;

public class ShooterSubsystem extends SubsystemBase {
  /** Creates a new shooterSubsystem. */

  private TalonFX _shooterMotor = new TalonFX(RobotMap.shooterMotorID, Robot.CAN);

  private MotorSimTalonFX shooterSim;

  private Slot0Configs slot0ConfigsShooter = ShooterConstants.getSlot0ConfigsShooter();

  private MotionMagicVelocityVoltage _velocityMotionMagicVoltage = new MotionMagicVelocityVoltage(0).withSlot(0);

  
  public ShooterSubsystem() {
    _shooterMotor.getConfigurator().apply(createTalonFXConfigurationObjectForshooter());

    if(!Robot.isReal()){
      shooterSim = new MotorSimTalonFX("shooter", _shooterMotor, 1, 2, DCMotor.getKrakenX44(2));
    }

  }


  private TalonFXConfiguration createTalonFXConfigurationObjectForshooter() {
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    var motionMagicConfigs = talonFXConfiguration.MotionMagic;
    motionMagicConfigs.MotionMagicAcceleration = 400; // Target acceleration of 400 rps/s (0.25 seconds to max)
    motionMagicConfigs.MotionMagicJerk = 4000; // Target jerk of 4000 rps/s/s (0.1 seconds)
    talonFXConfiguration.Slot0 = slot0ConfigsShooter;

    talonFXConfiguration.Feedback.SensorToMechanismRatio = ShooterConstants.GEAR_RATIO_SHOOTER;

    var motorOutput = talonFXConfiguration.MotorOutput;
    motorOutput.PeakForwardDutyCycle = 1.0;
    motorOutput.PeakReverseDutyCycle = -1.0;   // negative for reverse
    motorOutput.NeutralMode = NeutralModeValue.Brake; // if you want it
    return talonFXConfiguration;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    shooterSim.updateMotor();
    Logger.recordOutput("Shooter/StatorCurrent", _shooterMotor.getStatorCurrent().getValueAsDouble());
Logger.recordOutput("Shooter/SupplyVoltage", _shooterMotor.getSupplyVoltage().getValueAsDouble());
  }

public void setShooterMotorSpeed(double speed) {
    _shooterMotor.setControl(new DutyCycleOut(speed).withEnableFOC(false));
}

public void shooterMotorVelPID(double speed){
  //_shooterMotor.setControl(_velocityMotionMagicVoltage.withVelocity(speed));
}
  public void stopShooterMotor() {
    _shooterMotor.set(0);
  } 
 
  @AutoLogOutput
  public double getShooterMotorPower() {
    return _shooterMotor.get();
  }


  public TalonFX getTalonFX() {
    return _shooterMotor;
  }
}
