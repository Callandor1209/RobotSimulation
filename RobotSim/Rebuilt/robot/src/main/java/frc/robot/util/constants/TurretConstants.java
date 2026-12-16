package frc.robot.util.constants;

import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;

import com.ctre.phoenix6.configs.Slot0Configs;

import frc.robot.Robot;

public class TurretConstants {

  public static final double MOTION_MAGIC_ACCELERATION = 200;
  public static final double MOTION_MAGIC_CRUISE_VELOCITY = 100;
  public static final double FORWARD_SOFT_LIMIT_POSITION = .615;
  public static final double REVERSE_SOFT_LIMIT_POSITION = -.397;
  public static final double STATOR_CURRENT_LIMIT = 50;
  public static final double SUPPLY_CURRENT_LIMIT = 15;
  public static final double ENCODER_TO_TURRET_RATIO = 1.0;
  public static final LoggedNetworkNumber TURRET_OFFSET = new LoggedNetworkNumber("/Tuning/turretOffset", -10);
  public static final LoggedNetworkNumber SOTM_MULTIPLIER = new LoggedNetworkNumber("/Tuning/SOTMMultiplier", 1.15);

  public static final double TURRET_OVERRIDE_POSITION = -168;
  public static final double SETPOINT_DEGREES_DIFF = 30;
  public static final double MAGNET_OFFSET = -.218506;
  public static final double ROTOR_TO_SENSOR_RATIO = 5.5;
  public static final double TURNING_OFFSET_VALUE = 30;


  public static Slot0Configs getSlot0Configs() {
    var slot0Config = new Slot0Configs();
    slot0Config.kP = 30;
    slot0Config.kD = 1;
    slot0Config.kG = 0;
    slot0Config.kS = .4;

    return slot0Config;
  }

}