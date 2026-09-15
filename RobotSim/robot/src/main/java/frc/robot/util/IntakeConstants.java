// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import com.ctre.phoenix6.configs.Slot0Configs;

/** Add your docs here. */
public class IntakeConstants {
 
    public static final double INTAKE_FORWARD_SPEED = -0.4;
    public static final double INTAKE_REVERSE_SPEED = .4;

    public static final double GEAR_RATIO_ROLLER = 2;

    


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
}
