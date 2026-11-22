// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import java.util.function.DoubleSupplier;

import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.sim.ChassisReference;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StructPublisher;
import frc.robot.Robot;

/** Add your docs here. */
public class MotorSimTalonFX {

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

        if(!success){
            try{
            Robot.NETWORK_TABLES.registerSubsystem(name, gearRatio);
            success = true;
            }catch (NullPointerException e){
                System.out.println(e);
            }
        }

        this.motor.getSimState().setSupplyVoltage(12);

        if(this.FOC == true){
             //Talon is controlling current, so turn that current into the voltage that would make it at this speed
            double torqueCurrent = this.motor.getSimState().getTorqueCurrent();   //amps, one motor
            double rotorSpeed = motorVelocity.get() * gearRatio;                  //rad/s at the motor
            double volts = typeOfMotor.getVoltage(typeOfMotor.KtNMPerAmp * torqueCurrent * numberOfMotors, rotorSpeed);
            this.motorVoltage.set(Math.max(-12, Math.min(12, volts)));            //can't go past the battery
            System.out.println(torqueCurrent  + "   " +volts);
        }
        else{
        this.motorVoltage.set(this.motor.getSimState().getMotorVoltage());
        }


        this.motor.getSimState().setRawRotorPosition(motorPosition.get() * gearRatio / (2 * Math.PI));
        this.motor.getSimState().setRotorVelocity(motorVelocity.get() * gearRatio / (2 * Math.PI));

        if (encoder != null) {
            this.encoder.getSimState().setSupplyVoltage(12);
            this.encoder.getSimState().setRawPosition(motorPosition.get() / (2 * Math.PI) * encoderToMechanismRatio);
            this.encoder.getSimState().setVelocity(motorVelocity.get() / (2 * Math.PI) * encoderToMechanismRatio);
        }
    }

    public String getName(){
        return name;
    }

    public TalonFX getTalonFX(){
        return this.motor;
    }


}