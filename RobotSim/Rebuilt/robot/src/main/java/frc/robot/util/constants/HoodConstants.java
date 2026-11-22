package frc.robot.util.constants;

import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.signals.StaticFeedforwardSignValue;

import edu.wpi.first.units.measure.Time;
import frc.robot.Robot;

public class HoodConstants {

  public static final double STATOR_CURRENT_LIMIT = 25;
  public static final double SUPPLY_CURRENT_LIMIT = 25;
  public static final double MOTION_MAGIC_ACCELERATION = 80;
  public static final double MOTION_MAGIC_CRUISE_VELOCITY = 50;

  public static final LoggedNetworkNumber POSITION_TUNING = new LoggedNetworkNumber("/Tuning/Position", .8);

  public static Slot0Configs getSlot0Configs() {
    var slot0Config = new Slot0Configs();
    slot0Config.kP = 10;
    slot0Config.kD = 0.03;
    slot0Config.kG = 0.1;
    slot0Config.kS = 0.4;
    slot0Config.StaticFeedforwardSign = StaticFeedforwardSignValue.UseClosedLoopSign;

    return slot0Config;
  }

  public static final double[][] DISTANCE_POSITION_PAIRS = {
      {0.92075, 0.09},
      {1.08585, 0.18},
      {1.3429996, 0.18},
      {1.4826996, 0.3},
      {1.6287496, 0.33},
      {1.7557496, 0.35},
      {1.9525996, 0.35},
      {2.1240496, 0.35},
      {2.2827996, 0.4},
      {2.4605996, 0.425},
      {2.6383996, 0.45},
      {2.8161996, 0.475},
      {2.9495496, 0.5},
      {3.0955996, 0.5},
      {3.2733996, 0.5},
      {3.4511996, 0.575},
      {3.5781996, 0.575},
      {3.7083746, 0.6},
      {3.9020496, 0.65},
      {4.0353996, 0.65},
      {4.1941496, 0.7},
      {4.3719496, 0.75},
      {4.5465746, 0.75},
      {4.6957996, 0.75},
      {4.8291496, 0.8},
      {4.9624996, 0.82},
      {5.1148996, 0.85},
      {5.3117496, 0.9},
      {5.4577996, 0.9},
      {5.6355996, 0.95},
      {5.8260996, 0.95},
      {5.9721496, 1},
      {6.1245496, 1},
      {6.3721996, 1},
  };

  public static final double FORWARD_SOFT_LIMIT_POSITION = 1;
  public static final double REVERSE_SOFT_LIMIT_POSITION = 0.01;
  public static final Time TIMEOUT_AFTER_SECONDS = null;
  public static final double IS_AT_SETPOINT_BUFFER = 0.075;
  public static final double HOOD_RETRACTED_POSITION = 0.01;
  public static final double HOOD_PRESET_POSITION = 5.0;
  public static final double ENCODER_TO_HOOD_RATIO = 144;
  public static final double HOOD_OVERRIDE_POSITION = 1.570;
  public static final double ROTOR_TO_SENSOR_RATIO = 23.86887939800691;

  public static final double SENSOR_TO_MECHANISM_RATIO = 1 / 4.0;
  public static final double MAGNET_OFFSET = -.154;

}
