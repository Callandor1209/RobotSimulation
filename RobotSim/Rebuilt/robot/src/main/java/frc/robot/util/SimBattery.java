// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import java.util.ArrayList;
import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.simulation.BatterySim;
import edu.wpi.first.wpilibj.simulation.RoboRioSim;

/** One simulated 12 V battery shared by every simulated motor (Talon or Spark): their supply currents add up, the
 *  voltage sags by I*R and the charge runs down over a match. Call SimBattery.update() once per robot loop.
 *  Brownout works like a roboRIO 2: below the brownout voltage (6.75 V, or whatever RobotController.setBrownoutVoltage()
 *  set) every simulated motor is cut until the battery is back above 7.5 V. */
public class SimBattery {

    private static final double CAPACITY = 18.0 * 3600;    //amp-seconds (18 Ah)
    private static final double RESISTANCE = 0.020;        //ohms: battery + wiring + breaker (WPILib default)
    private static final double BASE_CURRENT = 3.0;        //amps for the roboRIO, radio, CANcoders, lights
    private static final double RECOVER_VOLTAGE = 7.5;     //a browned out roboRIO turns the motors back on above this
    private static final boolean BATTERY_ENABLED = false;   //false for a perfect 12 V battery: no sag, no drain, no brownout
    private static final boolean BROWNOUT_ENABLED = true;  //false to let the voltage sag without ever cutting the motors

    private static final ArrayList<DoubleSupplier> currentSources = new ArrayList<>();
    private static double charge = 1.0;                    //1.0 = fresh off the charger
    private static double lastTime = -1;
    private static boolean brownedOut = false;
    private static int brownoutCount = 0;

    /** A motor sim adds itself with a supplier of its supply current in amps (all its motors together) */
    public static void addCurrentSource(DoubleSupplier supplyCurrent){
        currentSources.add(supplyCurrent);
    }

    public static void update(){
        if (!BATTERY_ENABLED) {
            RoboRioSim.setVInVoltage(12.0);
            brownedOut = false;
            return;
        }

        double now = Timer.getFPGATimestamp();
        double dt = lastTime < 0 ? 0 : Math.min(0.1, now - lastTime);   //works at any loop rate
        lastTime = now;

        double totalCurrent = BASE_CURRENT;
        for (DoubleSupplier source : currentSources) {
            totalCurrent += source.getAsDouble();
        }
        totalCurrent = Math.max(0, totalCurrent);

        charge = Math.max(0, charge - totalCurrent * dt / CAPACITY);
        //resting voltage of a lead-acid battery: 11.8 V empty, 12.9 V full
        double restVoltage = 11.8 + 1.1 * charge;

        double voltage = BatterySim.calculateLoadedBatteryVoltage(restVoltage, RESISTANCE, totalCurrent);
        RoboRioSim.setVInVoltage(voltage);

        if (BROWNOUT_ENABLED && !brownedOut && voltage < RobotController.getBrownoutVoltage()) {
            brownedOut = true;
            brownoutCount++;
            System.out.printf("SimBattery: brownout #%d at %.2f V, %.0f A%n", brownoutCount, voltage, totalCurrent);
        }
        else if (brownedOut && voltage > RECOVER_VOLTAGE) {
            brownedOut = false;
        }
    }

    /** True while the roboRIO would have the motors cut. The motor sims send 0 V and draw no current while it is. */
    public static boolean isBrownedOut(){
        return brownedOut;
    }

    public static int getBrownoutCount(){
        return brownoutCount;
    }

    public static double getVoltage(){
        return RoboRioSim.getVInVoltage();
    }

    public static double getCharge(){
        return charge;
    }
}