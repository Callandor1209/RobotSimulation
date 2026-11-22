// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.constants;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.Slot1Configs;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.StaticFeedforwardSignValue;

import edu.wpi.first.units.measure.Angle;
import frc.robot.Robot;

/** Add your docs here. */
public class IntakeConstants {

    public static final double EXTENDED_POSITION = .245;
    public static final double TURRET_MOVE = 0.075;
    public static final double MID_POSITION = .15;
    public static final double RETRACTED_POSITION = 0;

    // FOR AGITATE
    public static final double INTAKE_AGITATE_POSITION = 0.075;

    public static final double INTAKE_FORWARD_SPEED = -0.4;
    public static final double INTAKE_REVERSE_SPEED = .4;

    public static final double INTAKE_ROLLER_AGITATE_SPEED = -1.0;

    public static final double AT_POSITION_TOLERANCE = 0.025;

    public static final double GEAR_RATIO = 49.37;

    public static final double GEAR_RATIO_ROLLER = 2;

    public static final double SIM_JKG_METERS_SQUARED = 0.02;
    public static final double MOTION_MAGIC_CRUISE_VELOCITY = 20;

    public static final double MOTION_MAGIC_ACCELERATION = 20;       

    public static final double FORWARD_SOFT_LIMIT_POSITION = 0.245;

    public static final double REVERSE_SOFT_LIMIT_POSITION = 0;

    public static final double SUPPLY_CURRENT_LIMIT = 30.0;
    public static final double STATOR_CURRENT_LIMIT = 40.0;

    public static final double ROTOR_TO_SENSOR_RATIO = 15;

    // 15:1 motor + absolute :)

    // Sensor → mechanism (we are commanding rotor units)
    public static final double SENSOR_TO_MECHANISM_RATIO = 2.5;
    public static final double DOWN_INTAKE_FEEDFORWARD_POWER = 0;
    public static final double MAGNET_OFFSET = -0.1224;
    

    public static Slot0Configs getSlot0ConfigsIntake() {
        var slot0 = new Slot0Configs();

        // Position control gains (starting values)
        slot0.kS = 0.25; // Add 0.25 V output to overcome static friction
        slot0.kV = 0.12; // A velocity target of 1 rps results in 0.12 V output
        slot0.kA = 0.01; // An acceleration of 1 rps/s requires 0.01 V output
        slot0.kP = 0.11; // An error of 1 rps results in 0.11 V output
        slot0.kI = 0.075; // no output for integrated error
        slot0.kD = 0; // no output for error derivative
        return slot0;
    }

    public static Slot1Configs getSlot1ConfigsIntake(){
        var slot1 = new Slot1Configs();

        slot1.kP = 0;
        slot1.kI = 0;
        slot1.kD = 0;
        slot1.kS = 0;
        slot1.kV = 0;
        return slot1;
    }

    public static Slot0Configs getSlot0ConfigsIntakePivot() {
        var slot0 = new Slot0Configs();

        // Position control gains (starting values)

        // lot0.kV = 0.5;
        slot0.kP = 25;
        // slot0.kI = 0.25;
        slot0.kD = 0.0;
        slot0.kG = -0.4;
        slot0.kS = 0.11;
        slot0.GravityArmPositionOffset = 0.25;
        slot0.GravityType = GravityTypeValue.Arm_Cosine;
        slot0.StaticFeedforwardSign = StaticFeedforwardSignValue.UseClosedLoopSign;

        if (Robot.isSimulation()) {// lot0.kV = 0.5;
            slot0.kP = 5;
            // slot0.kI = 0.25;
            slot0.kD = 0.0;
        }

        return slot0;
    }

}
