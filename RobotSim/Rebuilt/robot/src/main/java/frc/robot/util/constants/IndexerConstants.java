// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.constants;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.Slot1Configs;

/** Add your docs here. */
public class IndexerConstants {

// FOR THROUGHPUT TESTING
  public static final double FEED_SPINDEXER_SPEED = -80;
  public static final double FEED_KICKER_SPEED = 80;

  public static final double EJECT_SPINDEXER_SPEED = 40;
  public static final double EJECT_KICKER_SPEED = -20;

  public static final double STOP_SPINDEXER_SPEED = 0;
  public static final double STOP_KICKER_SPEED = 0;
  public static final double MOTION_MAGIC_ACCELERATION = 400;
  public static final double MOTION_MAGIC_CRUISE_VELOCITY = 20;
  public static final double STATOR_CURRENT_LIMIT = 80;
  public static final double SUPPLY_CURRENT_LIMIT = 80;

  public static Slot0Configs getSlot0ConfigsIndexer() {
      var slot0 = new Slot0Configs();

      // Position control gains (starting values)
      slot0.kS = 0.48; // Add 0.25 V output to overcome static friction
      slot0.kV = 0; // A velocity target of 1 rps results in 0.12 V output
      slot0.kA = 0; // An acceleration of 1 rps/s requires 0.01 V output
      slot0.kP = 0; // An error of 1 rps results in 0.11 V output
      slot0.kI = 0; // no output for integrated error
      slot0.kD = 0; // no output for error derivative
      return slot0;
      }

  public static Slot1Configs getSlot1ConfigsIndexer() {
      var slot1 = new Slot1Configs();

      // Position control gains (starting values)
      slot1.kS = 4.5; // Add 0.25 V output to overcome static friction
      slot1.kV = 0.175; // A velocity target of 1 rps results in 0.12 V output
      slot1.kA = 0; // An acceleration of 1 rps/s requires 0.01 V output
      slot1.kP = 010; // An error of 1 rps results in 0.11 V output
      slot1.kI = 0; // no output for integrated error
      slot1.kD = 0; // no output for error derivative
      return slot1;
      }

}
