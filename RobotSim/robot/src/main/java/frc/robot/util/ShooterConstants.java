package frc.robot.util;

import com.ctre.phoenix6.configs.Slot0Configs;

public class ShooterConstants {
     
    public static final double SHOOTER_FORWARD_SPEED = -.9;
    public static final double SHOOTER_REVERSE_SPEED = .9;

    public static final double GEAR_RATIO_SHOOTER = 2;

        public static Slot0Configs getSlot0ConfigsShooter() {
        var slot0 = new Slot0Configs();

        // Position control gains (starting values)
        slot0.kS = 0.25; // Add 0.25 V output to overcome static friction
        slot0.kV = 0.06; // A velocity target of 1 rps results in 0.12 V output
        slot0.kA = 0.01; // An acceleration of 1 rps/s requires 0.01 V output
        slot0.kP = 0.11; // An error of 1 rps results in 0.11 V output
        slot0.kI = 0.0; // no output for integrated error
        slot0.kD = 0; // no output for error derivative
        return slot0;
    }
}
