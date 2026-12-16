// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import java.util.ArrayList;

import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.sim.ChassisReference;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StructPublisher;
import edu.wpi.first.wpilibj.simulation.BatterySim;
import edu.wpi.first.wpilibj.simulation.RoboRioSim;

/** Add your docs here. */
public class MotorSimTalonFX {

    //Battery: every simulated Talon's supply current comes out of one 12 V battery, so the voltage sags
    //by I*R and the charge runs down over a match. Call MotorSimTalonFX.updateBattery() once per loop.
    private static final ArrayList<MotorSimTalonFX> allMotors = new ArrayList<>();
    private static final double BATTERY_CAPACITY = 18.0 * 3600;   //amp-seconds (18 Ah)
    private static final double BATTERY_RESISTANCE = 0.020;       //ohms: battery + wiring + breaker (WPILib default)
    private static final double BASE_CURRENT = 3.0;               //amps for the roboRIO, radio, CANcoders, lights
    private static final double LOOP_TIME = 0.02;                 //seconds between updateBattery() calls
    private static double batteryCharge = 1.0;                    //1.0 = fresh off the charger

    private String name;
    private TalonFX motor;
    private CANcoder encoder;

    DoublePublisher motorVoltage;
    DoubleSubscriber motorPosition;
    DoubleSubscriber motorVelocity;
    StructPublisher<DCMotor> motorType;
    DoublePublisher numMotors;

    String posTopic;
    String voltTopic;
    String velTopic;
    String typeTopic;
    String numberTopic;

    double gearRatio;

    DCMotor typeOfMotor;

    int numberOfMotors;

    double encoderToMechanismRatio;

    boolean success = false;
    boolean FOC = false;

    NetworkTableInstance inst = NetworkTableInstance.getDefault();
    NetworkTable table = inst.getTable("Sim Logging Table");

    public MotorSimTalonFX(String name, TalonFX motor, double gearRatio, int numberOfMotors, DCMotor typeOfMotor) {
        this(name,motor,gearRatio,numberOfMotors,typeOfMotor, ChassisReference.CounterClockwise_Positive);
    }

    public MotorSimTalonFX(String name, TalonFX motor, double gearRatio, int numberOfMotors, DCMotor typeOfMotor, ChassisReference orientation) {
        this.name = name;
        this.motor = motor;
        this.gearRatio = gearRatio;
        this.typeOfMotor = typeOfMotor;
        this.numberOfMotors = numberOfMotors;

        posTopic = name + "Position";
        voltTopic = name + "Voltage";
        velTopic = name + "Velocity";
        typeTopic = name + "Type";
        numberTopic = name + "Number";



        motorPosition = table.getDoubleTopic(posTopic).subscribe(0);
        motorVelocity = table.getDoubleTopic(velTopic).subscribe(0);

        numMotors = table.getDoubleTopic(numberTopic).publish();

        motorVoltage = table.getDoubleTopic(voltTopic).publish();

        motorType = table.getStructTopic(typeTopic, DCMotor.struct).publish();
        motorType.set(typeOfMotor);
        numMotors.set(numberOfMotors);

        motor.getSimState().Orientation = orientation;
        NetworkTables.registerSubsystem(name, gearRatio, this); 
        allMotors.add(this);
    }


    public MotorSimTalonFX withCANcoder(CANcoder encoder, ChassisReference orientation, double encoderToMechanismRatio){
        this.encoder = encoder;
        this.encoderToMechanismRatio = encoderToMechanismRatio;
        encoder.getSimState().Orientation = orientation;
        return this;
    }

    public MotorSimTalonFX withFOC(){
        this.FOC = true;
        return this;
    }

    public void updateMotor(){

        double battery =  RoboRioSim.getVInVoltage();
        this.motor.getSimState().setSupplyVoltage(battery);

        if(this.FOC == true){
             //Talon is controlling current, so turn that current into the voltage that would make it at this speed
            double torqueCurrent = this.motor.getSimState().getTorqueCurrent();   //amps, one motor
            double rotorSpeed = motorVelocity.get() * gearRatio;                  //rad/s at the motor
            double volts = typeOfMotor.getVoltage(typeOfMotor.KtNMPerAmp * torqueCurrent * numberOfMotors, rotorSpeed);
            this.motorVoltage.set(Math.max(-battery, Math.min(battery, volts)));  //can't go past the battery
        }
        else{
        this.motorVoltage.set(this.motor.getSimState().getMotorVoltage());
        }


        this.motor.getSimState().setRawRotorPosition(motorPosition.get() * gearRatio / (2 * Math.PI));
        this.motor.getSimState().setRotorVelocity(motorVelocity.get() * gearRatio / (2 * Math.PI));

        if (encoder != null) {
            this.encoder.getSimState().setSupplyVoltage(battery);
            this.encoder.getSimState().setRawPosition(motorPosition.get() / (2 * Math.PI) * encoderToMechanismRatio);
            this.encoder.getSimState().setVelocity(motorVelocity.get() / (2 * Math.PI) * encoderToMechanismRatio);
        }
    }

    public double getSupplyCurrent(){
        //one simulated Talon stands in for all the motors on this mechanism
        return this.motor.getSimState().getSupplyCurrent() * numberOfMotors;
    }

    public static void updateBattery(){
        double totalCurrent = BASE_CURRENT;
        for (MotorSimTalonFX sim : allMotors) {
            totalCurrent += sim.getSupplyCurrent();
        }
        totalCurrent = Math.max(0, totalCurrent);

        batteryCharge = Math.max(0, batteryCharge - totalCurrent * LOOP_TIME / BATTERY_CAPACITY);
        //resting voltage of a lead-acid battery: 11.8 V empty, 12.9 V full
        double restVoltage = 11.8 + 1.1 * batteryCharge;

        RoboRioSim.setVInVoltage(BatterySim.calculateLoadedBatteryVoltage(restVoltage, BATTERY_RESISTANCE, totalCurrent));
    }

    public static double getBatteryCharge(){
        return batteryCharge;
    }

    public String getName(){
        return name;
    }

    public TalonFX getTalonFX(){
        return this.motor;
    }


}