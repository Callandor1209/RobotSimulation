// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.constants;
import com.ctre.phoenix6.configs.Slot0Configs;

/** Add your docs here. */
public class KickerConstants {
  public static final double MOTION_MAGIC_ACCELERATION = 400;
  public static final double MOTION_MAGIC_CRUISE_VELOCITY = 20;
  public static final double STATOR_CURRENT_LIMIT = 80;
  public static final double SUPPLY_CURRENT_LIMIT = 70;

  public static Slot0Configs getSlot0ConfigsKicker() {
      var slot0 = new Slot0Configs();

      // Position control gains (starting values)
      slot0.kS = 3; //.15; // Add 0.25 V output to overcome static friction
      slot0.kV = 0.06; //0.1125; // A velocity target of 1 rps results in 0.12 V output
      slot0.kP = 15; //5; // An error of 1 rps results in 0.11 V output
      slot0.kD = 0;

      return slot0;
      }
}
