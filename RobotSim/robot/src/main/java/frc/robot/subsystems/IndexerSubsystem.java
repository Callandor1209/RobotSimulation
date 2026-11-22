// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLogOutput;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.DutyCycleOut;
import com.ctre.phoenix6.controls.MotionMagicVelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.IndexerConstants;
import frc.robot.util.MotorSimTalonFX;

public class IndexerSubsystem extends SubsystemBase {

    private TalonFX _indexerRollerMotor = new TalonFX(RobotMap.indexerMotorID, Robot.CAN);

  private MotorSimTalonFX indexerSim;

  private Slot0Configs slot0ConfigsIndexerRoller = IndexerConstants.getSlot0ConfigsIndexer();

  private MotionMagicVelocityVoltage _velocityMotionMagicVoltage = new MotionMagicVelocityVoltage(0).withSlot(0);
  /** Creates a new IndexerSubsystem. */
  public IndexerSubsystem() {
    _indexerRollerMotor.getConfigurator().apply(createTalonFXConfigurationObjectForIndexer());

    if(!Robot.isReal()){
      indexerSim = new MotorSimTalonFX("roller", _indexerRollerMotor, 1,1 , DCMotor.getKrakenX60(1));

    }

  }

   private TalonFXConfiguration createTalonFXConfigurationObjectForIndexer() {
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();
    var motionMagicConfigs = talonFXConfiguration.MotionMagic;
    motionMagicConfigs.MotionMagicAcceleration = 400; // Target acceleration of 400 rps/s (0.25 seconds to max)
    motionMagicConfigs.MotionMagicJerk = 4000; // Target jerk of 4000 rps/s/s (0.1 seconds)
    talonFXConfiguration.Slot0 = slot0ConfigsIndexerRoller;

    talonFXConfiguration.Feedback.SensorToMechanismRatio = IndexerConstants.GEAR_RATIO_ROLLER;

    var motorOutput = talonFXConfiguration.MotorOutput;
    motorOutput.PeakForwardDutyCycle = 1.0;
    motorOutput.PeakReverseDutyCycle = -1.0;   // negative for reverse
    motorOutput.NeutralMode = NeutralModeValue.Brake; // if you want it
    return talonFXConfiguration;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    indexerSim.updateMotor();
  }

public void setIndexerMotorSpeed(double speed) {
    _indexerRollerMotor.setControl(new DutyCycleOut(speed).withEnableFOC(false));
}

  public void stopIndexerMotor() {
    _indexerRollerMotor.set(0);
  } 
 
  @AutoLogOutput
  public double getIndexerMotorPower() {
    return _indexerRollerMotor.get();
  }


  public TalonFX getTalonFX() {
    return _indexerRollerMotor;
  }
}
