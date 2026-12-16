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
import com.ctre.phoenix6.sim.ChassisReference;
import com.ctre.phoenix6.sim.TalonFXSimState.MotorType;

import edu.wpi.first.math.interpolation.InterpolatingDoubleTreeMap;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.simulation.DCMotorSim;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.RobotMap;
import frc.robot.util.MotorSimTalonFX;
import frc.robot.util.ShootOnTheMoveLogic;
import frc.robot.util.constants.HoodConstants;

public class AdjustableHoodSubsystem extends SubsystemBase {
  private CANcoder _CANcoder = new CANcoder(RobotMap.HOOD_CANCODER_ID, Robot.CAN);
  private TalonFX _hoodMotor = new TalonFX(RobotMap.ADJUSTABLE_HOOD_MOTOR_CAN_ID, Robot.CAN);
  private Slot0Configs _pidConfig = HoodConstants.getSlot0Configs();
  private final TalonFXConfiguration talonFXConfiguration = this.createTalonFXConfigurationObject();
  // private final CANcoderConfiguration _CANcoderConfiguration = this.createCANcoderConfigurationObject();
  //private InterpolatingDoubleTreeMap angleToPositionMap = new InterpolatingDoubleTreeMap();
  //private InterpolatingDoubleTreeMap positionToAngleMap = new InterpolatingDoubleTreeMap();
  // private InterpolatingDoubleTreeMap angleToPositionMap = new
  // InterpolatingDoubleTreeMap();
  // private InterpolatingDoubleTreeMap positionToAngleMap = new
  // InterpolatingDoubleTreeMap();
  private InterpolatingDoubleTreeMap distanceToPositionMap = new InterpolatingDoubleTreeMap();

  private MotionMagicVoltage _motionMagicVoltage = new MotionMagicVoltage(0);

  private MotorSimTalonFX hoodSim;

  private DCMotorSim _hoodMotorSim;
  private double _targetPosition;


  private CANcoderConfiguration createCANcoderConfigurationObject() {
    CANcoderConfiguration cc_cfg = new CANcoderConfiguration();
    cc_cfg.MagnetSensor.withMagnetOffset(Robot.isSimulation() ? 0 : HoodConstants.MAGNET_OFFSET);
    return cc_cfg;
  }



  private TalonFXConfiguration createTalonFXConfigurationObject() {
    TalonFXConfiguration talonFXConfiguration = new TalonFXConfiguration();

    talonFXConfiguration.MotionMagic.MotionMagicAcceleration = HoodConstants.MOTION_MAGIC_ACCELERATION;
    talonFXConfiguration.MotionMagic.MotionMagicCruiseVelocity = HoodConstants.MOTION_MAGIC_CRUISE_VELOCITY;
    talonFXConfiguration.Slot0 = _pidConfig;

    talonFXConfiguration.Feedback.FeedbackRemoteSensorID = _CANcoder.getDeviceID();
    talonFXConfiguration.Feedback.FeedbackSensorSource = FeedbackSensorSourceValue.FusedCANcoder;
    talonFXConfiguration.Feedback.RotorToSensorRatio = HoodConstants.ROTOR_TO_SENSOR_RATIO;
    talonFXConfiguration.Feedback.SensorToMechanismRatio = HoodConstants.SENSOR_TO_MECHANISM_RATIO; 

    talonFXConfiguration.Audio.BeepOnBoot = false;
    talonFXConfiguration.Audio.BeepOnConfig = false;

    talonFXConfiguration.MotorOutput.NeutralMode = NeutralModeValue.Brake;

    talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitEnable = true;
    talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitEnable = true;
    talonFXConfiguration.SoftwareLimitSwitch.ForwardSoftLimitThreshold = HoodConstants.FORWARD_SOFT_LIMIT_POSITION;
    talonFXConfiguration.SoftwareLimitSwitch.ReverseSoftLimitThreshold = HoodConstants.REVERSE_SOFT_LIMIT_POSITION;

    talonFXConfiguration.CurrentLimits.StatorCurrentLimitEnable = true;
    talonFXConfiguration.CurrentLimits.StatorCurrentLimit = HoodConstants.STATOR_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimit = HoodConstants.SUPPLY_CURRENT_LIMIT;
    talonFXConfiguration.CurrentLimits.SupplyCurrentLimitEnable = true;
    return talonFXConfiguration;
  }

  private void populateDistanceToPositionMap() {
    var array = HoodConstants.DISTANCE_POSITION_PAIRS;
    for (int i = 0; i < array.length; i++) {
      distanceToPositionMap.put(array[i][0], array[i][1]);
    }
  }

  @AutoLogOutput
  public double getPositionFromDistance(double distance) {

    double position = distanceToPositionMap.get(distance);
    return position + Robot.HOOD_OFFSET;
  }

  public void setTargetPosition(double position) {
    this._targetPosition = position;
  }

  @AutoLogOutput
  public double getTargetPosition() {
    return this._targetPosition;
  }

  @AutoLogOutput
  public double getPower() {
    return _hoodMotor.get();
  }

  @AutoLogOutput
  public double getPosition() {
    return _hoodMotor.getPosition().getValueAsDouble();
  }

  /*
   * @AutoLogOutput
   * public double getAngle() {
   * double angle = getAngleFromPosition(this.getPosition());
   * return angle;
   * }
   */

  public void goToPosition(double position) {
    _targetPosition = position;
    _hoodMotor.setControl(_motionMagicVoltage.withPosition(position));
    this.setTargetPosition(position);
  }

  /*
   * public void goToAngle(double angle) {
   * this.goToPosition(getPositionFromAngle(angle));
   * }
   */

  public void goToTarget() {
    this.goToPosition(_targetPosition);
  }

  public void incrementPosition(double increment) {
    setTargetPosition(getTargetPosition() + increment);
  }

  public void suspendLimits() {
    var talonFXConfigurationL = this.createTalonFXConfigurationObject();
    talonFXConfigurationL.SoftwareLimitSwitch.ForwardSoftLimitEnable = false;
    talonFXConfigurationL.SoftwareLimitSwitch.ReverseSoftLimitEnable = false;

    _hoodMotor.getConfigurator().apply(talonFXConfigurationL);
  }

  public void restoreLimits() {
    var talonFXConfigurationL = this.createTalonFXConfigurationObject();
    _hoodMotor.getConfigurator().apply(talonFXConfigurationL);
  }

  public void setPowerManually(DoubleSupplier power) {
    _hoodMotor.set(power.getAsDouble());
  }

  public void StopHood() {
    _hoodMotor.stopMotor();
  }

  @AutoLogOutput
  public boolean isHoodAtTargetExtentionAccordingToTreeMap() {
    if (Math.abs(getPosition()
        - getPositionFromDistance(ShootOnTheMoveLogic.getEstimatedDistance())) < HoodConstants.IS_AT_SETPOINT_BUFFER) {
      return true;
    }
    return false;
  }

  public boolean isHoodRetracted() {
    if (Math.abs(getPosition()
        - HoodConstants.HOOD_RETRACTED_POSITION) < HoodConstants.IS_AT_SETPOINT_BUFFER) {
      return true;
    }
    return false;
  }

  @Override
  public void simulationPeriodic() {
  }

  /** Creates a new AdjustableHoodSubsystem. */
  public AdjustableHoodSubsystem() {

    _hoodMotor.getConfigurator().apply(talonFXConfiguration);
    _hoodMotor.setPosition(0);
//    _CANcoder.getConfigurator().apply(_CANcoderConfiguration);
    _CANcoder.getConfigurator().apply(createCANcoderConfigurationObject());

        if (Robot.isSimulation()) {

    hoodSim = new MotorSimTalonFX("hood",_hoodMotor, -72.8,1, DCMotor.getKrakenX44(1)).withCANcoder(_CANcoder, ChassisReference.CounterClockwise_Positive, -72.8/ HoodConstants.ROTOR_TO_SENSOR_RATIO);
    hoodSim.getTalonFX().getSimState().setMotorType(MotorType.KrakenX44);
        }
    // populateAngleToPositionMap();
    // populatePositionToAngleMap();
    populateDistanceToPositionMap();
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    Logger.recordOutput("CANCoder Position", _CANcoder.getPosition().getValueAsDouble());
    Logger.recordOutput("CANCoder Absolute Position", _CANcoder.getAbsolutePosition().getValueAsDouble());


  }

}