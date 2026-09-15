// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLogOutput;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.DutyCycleOut;
import com.ctre.phoenix6.controls.MotionMagicVelocityVoltage;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.wpilibj.motorcontrol.Talon;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.IntakeConstants;
import frc.robot.util.MotorSim;

public class IntakeRollerSubsystem extends SubsystemBase {
  /** Creates a new IntakeRollerSubsystem. */

  private TalonFX _intakeRollerMotor = new TalonFX(RobotMap.intakeMotorID, Robot.CAN);

  private MotorSim intakeSim;

  private Slot0Configs slot0ConfigsIntakeRoller = IntakeConstants.getSlot0ConfigsIntake();

  private MotionMagicVelocityVoltage _velocityMotionMagicVoltage = new MotionMagicVelocityVoltage(0).withSlot(0);

  
  public IntakeRollerSubsystem() {
    _intakeRollerMotor.getConfigurator().apply(createTalonFXConfigurationObjectForIntake());

    var status = _intakeRollerMotor.getConfigurator().apply(createTalonFXConfigurationObjectForIntake());
System.out.println("intake apply status: " + status);


var readback = new TalonFXConfiguration();
_intakeRollerMotor.getConfigurator().refresh(readback);
System.out.println("intake peakFwd=" + readback.MotorOutput.PeakForwardDutyCycle
    + " peakRev=" + readback.MotorOutput.PeakReverseDutyCycle);
System.out.println("intake device id=" + _intakeRollerMotor.getDeviceID());

    if(!Robot.isReal()){
      intakeSim = new MotorSim("intake", _intakeRollerMotor, 2);
    }

  }


  private TalonFXConfiguration createTalonFXConfigurationObjectForIntake() {
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    var motionMagicConfigs = talonFXConfiguration.MotionMagic;
    motionMagicConfigs.MotionMagicAcceleration = 400; // Target acceleration of 400 rps/s (0.25 seconds to max)
    motionMagicConfigs.MotionMagicJerk = 4000; // Target jerk of 4000 rps/s/s (0.1 seconds)
    talonFXConfiguration.Slot0 = slot0ConfigsIntakeRoller;

    talonFXConfiguration.Feedback.SensorToMechanismRatio = IntakeConstants.GEAR_RATIO_ROLLER;

    var motorOutput = talonFXConfiguration.MotorOutput;
    motorOutput.PeakForwardDutyCycle = 1.0;
    motorOutput.PeakReverseDutyCycle = -1.0;   // negative for reverse
    motorOutput.NeutralMode = NeutralModeValue.Brake; // if you want it
    return talonFXConfiguration;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    intakeSim.updateMotor();
  }

public void setIntakeMotorSpeed(double speed) {
    _intakeRollerMotor.setControl(new DutyCycleOut(speed).withEnableFOC(false));
}

  public void stopIntakeMotor() {
    _intakeRollerMotor.set(0);
  } 
 
  @AutoLogOutput
  public double getIntakeMotorPower() {
    return _intakeRollerMotor.get();
  }


  public TalonFX getTalonFX() {
    return _intakeRollerMotor;
  }
}
