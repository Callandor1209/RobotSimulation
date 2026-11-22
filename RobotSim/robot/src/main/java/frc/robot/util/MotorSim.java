// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import java.util.function.DoubleSupplier;

import com.ctre.phoenix6.hardware.TalonFX;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import frc.robot.Robot;

/** Add your docs here. */
public class MotorSim {

    private String name;
    private DCMotor motor;

    DoublePublisher motorVoltage;
    DoubleSubscriber motorPosition;
    DoubleSubscriber motorVelocity;

    String posTopic;
    String voltTopic;
    String velTopic;

    double gearRatio;

    boolean success = false;

    NetworkTableInstance inst = NetworkTableInstance.getDefault();
    NetworkTable table = inst.getTable("Sim Logging Table");

    public MotorSim(String name, DCMotor motor, double gearRatio, double numberOfMotors) {
        this.name = name;
        this.motor = motor;
        this.gearRatio = gearRatio;

        posTopic = name + "Position";
        voltTopic = name + "Voltage";
        velTopic = name + "Velocity";

        motorPosition = table.getDoubleTopic(posTopic).subscribe(0);
        motorVelocity = table.getDoubleTopic(velTopic).subscribe(0);

        motorVoltage = table.getDoubleTopic(voltTopic).publish();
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
        this.motorVoltage.set(this.motor.getSimState().getMotorVoltage());  

        this.motor.getSimState().setRawRotorPosition(motorPosition.get() * gearRatio / (2 * Math.PI));
        this.motor.getSimState().setRotorVelocity(motorVelocity.get() * gearRatio / (2 * Math.PI));
    }

    public String getName(){
        return name;
    }

    public TalonFX getTalonFX(){
        return this.motor;
    }


}
