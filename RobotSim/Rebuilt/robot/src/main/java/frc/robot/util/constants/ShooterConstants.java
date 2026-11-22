package frc.robot.util.constants;

import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;

import com.ctre.phoenix6.configs.Slot0Configs;

import frc.robot.Robot;

public class ShooterConstants {

  public static final double STATOR_CURRENT_LIMIT = 80;
  public static final double SUPPLY_CURRENT_LIMIT = 30;

  public static final double[][] DISTANCE_SHOOTER_SPEED_PAIRS = {
      {0.92075, 45.5},
      {1.08585, 47},
      {1.3429996, 47},
      {1.4826996, 47},
      {1.6287496, 47},
      {1.7557496, 47},
      {1.9525996, 49},
      {2.1240496, 50},
      {2.2827996, 51},
      {2.4605996, 51},
      {2.6383996, 52},
      {2.8161996, 52},
      {2.9495496, 52},
      {3.0955996, 53},
      {3.2733996, 55},
      {3.4511996, 55},
      {3.5781996, 55},
      {3.7083746, 55},
      {3.9020496, 56},
      {4.0353996, 56},
      {4.1941496, 57},
      {4.3719496, 58},
      {4.5465746, 59},
      {4.6957996, 59},
      {4.8291496, 60},
      {4.9624996, 61},
      {5.1148996, 62},
      {5.3117496, 63},
      {5.4577996, 63},
      {5.6355996, 64},
      {5.8260996, 65},
      {5.9721496, 66},
      {6.1245496, 66},
      {6.3721996, 67.5},
  };

  public static final double[][] DISTANCE_SHOT_TIME_PAIRS = {
      {0.92075, 0.92},
      {1.08585, 0.969999999999999},
      {1.3429996, 0.98},
      {1.4826996, 1.02},
      {1.6287496, 1},
      {1.7557496, 0.98},
      {1.9525996, 0.97},
      {2.1240496, 1.04},
      {2.2827996, 1.09},
      {2.4605996, 1.02},
      {2.6383996, 1.06},
      {2.8161996, 1.07},
      {2.9495496, 1.05},
      {3.0955996, 1.08},
      {3.2733996, 1.01},
      {3.4511996, 1.1},
      {3.5781996, 1.06},
      {3.7083746, 1.07},
      {3.9020496, 1.05},
      {4.0353996, 1.05},
      {4.1941496, 1.08},
      {4.3719496, 1.04},
      {4.5465746, 1.08},
      {4.6957996, 1.12},
      {4.8291496, 1.04},
      {4.9624996, 1.12},
      {5.1148996, 1.11},
      {5.3117496, 1.07},
      {5.4577996, 1.06},
      {5.6355996, 1.11},
      {5.8260996, 1.09},
      {5.9721496, 1.06},
      {6.1245496, 1.1},
      {6.3721996, 1.13},
  };

  public static final double SHOOTER_OVERRIDE_SPEED = 30.75;
  public static final double DISTANCE_OVERRIDE = 4.150;

  public static final double IS_AT_TARGET_SPEED_BUFFER = .5;
  // public static final double TARGET_SPEED_SHOOTING = 30;
  public static final LoggedNetworkNumber TARGET_SPEED_SHOOTING = new LoggedNetworkNumber("/Tuning/TargetSpeed", 30);

  // 45 full court shot
  public static final double REVERSE_SPEED = 0;
  public static final double MOTION_MAGIC_ACCELERATION = 400;
  public static final double MOTION_MAGIC_CRUISE_VELOCITY = 100;
  public static final LoggedNetworkNumber PHASE_DELAY = new LoggedNetworkNumber("/Tuning/PhaseDelay", 0.3);
  public static final double SHOOT_OFFSET = 0.5;

  public static double SHOOT_SPEED_DIFF_MAX = 1;

  public static Slot0Configs getSlot0Configs() {
    var slot0Config = new Slot0Configs();
    slot0Config.kP = 12;
    slot0Config.kS = 2.05;
    slot0Config.kV = 0.2;
    slot0Config.kD = 0;
    if (Robot.isSimulation()) {
      slot0Config.kP = 10;
      slot0Config.kG = 0;
      slot0Config.kD = 0;
    }

    return slot0Config;
  }

}