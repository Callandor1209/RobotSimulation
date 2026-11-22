// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

/** Add your docs here. */
public class RobotMap {

  public static final int OPERATOR_CONTROLLER_PORT = 5;
  public static final int DRIVE_CONTROLLER_PORT = 0;

  // Drivetrain
  // module order is (Front Left, Front Right, Back Left, Back Right)
  // module order is ---FL,FR,BL,BR
  // drive motors are --21,22,23,24
  // steer motors are --31,32,33,34
  // steer encoders are 41,42,43,44

  // Climber
  public static final int CLIMBER_MOTOR_CAN_ID = 51;

  // Intake
  public static final int INTAKE_PIVOT_MOTOR_CAN_ID = 10;
  public static final int INTAKE_ROLLER_MOTOR_CAN_ID = 13;
  public static final int INTAKE_FOLLOWER_MOTOR_CAN_ID = 14;

  // Indexer
  public static final int INDEXER_SPINDEXER_MOTOR_CAN_ID = 60;
  public static final int INDEXER_KICKER_MOTOR_CAN_ID = 61;

  // Turret
  public static final int TURRET_MOTOR_CAN_ID = 5;
  public static final int SHOOTER_MOTOR_CAN_ID = 6;
  public static final int ADJUSTABLE_HOOD_MOTOR_CAN_ID = 8;

  // Shooter
  public static final int SHOOTER_FOLLOWER_MOTOR_CAN_ID = 56;
  public static final int TURRET_CANCODER_ID = 19;
  public static final int HOOD_CANCODER_ID = 18;
  public static final int INTAKE_CANCODER_ID = 17;
}
