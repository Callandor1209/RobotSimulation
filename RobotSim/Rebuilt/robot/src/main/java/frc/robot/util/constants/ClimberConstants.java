package frc.robot.util.constants;

import com.ctre.phoenix6.configs.Slot0Configs;

public class ClimberConstants {

    /* =========================
     * Mechanical Configuration
     * ========================= */

    // Gear ratio: motor rotations per mechanism rotation
    public static final double GEAR_RATIO = 12.0;

    // Moment of inertia estimate for sim (kg·m²)
    // Typical for a climber drum + load
    public static final double SIM_JKG_METERS_SQUARED = 0.02;


    /* =========================
     * Motion Magic (ROTOR UNITS)
     * ========================= */

    // Cruise velocity in ROTOR rotations per second
    // ~1.5 mech RPS × 12 = 18 rotor RPS
    public static final double MOTION_MAGIC_CRUISE_VELOCITY = 10;

    // Acceleration in ROTOR rotations per second²
    // ~8 mech RPS² × 12 = 96 rotor RPS²
    public static final double MOTION_MAGIC_ACCELERATION = 5;


    /* =========================
     * Limits (ROTOR UNITS)
     * ========================= */

    // Mechanism travel limits (mechanism rotations)
    private static final double MECH_FORWARD_LIMIT = 20.0;
    private static final double MECH_REVERSE_LIMIT = 0.0;

    // Converted to rotor units
    public static final double FORWARD_SOFT_LIMIT_POSITION =
            MECH_FORWARD_LIMIT * GEAR_RATIO;

    public static final double REVERSE_SOFT_LIMIT_POSITION =
            MECH_REVERSE_LIMIT * GEAR_RATIO;


    /* =========================
     * Current Limits
     * ========================= */

    public static final double SUPPLY_CURRENT_LIMIT = 30.0;
    public static final double STATOR_CURRENT_LIMIT = 40.0;


    /* =========================
     * Feedback Ratios
     * ========================= */

    // Rotor → sensor conversion (Falcon integrated sensor)
    public static final double ROTOR_TO_SENSOR_RATIO = GEAR_RATIO;

    // Sensor → mechanism (we are commanding rotor units)
    public static final double SENSOR_TO_MECHANISM_RATIO = 1.0;


    /* =========================
     * Slot 0 Configuration
     * ========================= */

    public static Slot0Configs getSlot0Configs() {
        var slot0 = new Slot0Configs();

        // Position control gains (starting values)
        slot0.kP = 10;
        slot0.kI = 0.0;
        slot0.kD = 0;

        return slot0;
    }
}