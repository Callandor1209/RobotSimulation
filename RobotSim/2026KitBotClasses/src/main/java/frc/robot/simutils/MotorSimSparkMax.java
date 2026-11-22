// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.simutils;

import java.util.function.DoubleSupplier;

import com.revrobotics.sim.SparkMaxSim;
import com.revrobotics.spark.SparkMax;

import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StructPublisher;
import frc.robot.Robot;

/** Add your docs here. */
public class MotorSimSparkMax {

    private String name;
    private SparkMaxSim motor;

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

    boolean success = false;

    NetworkTableInstance inst = NetworkTableInstance.getDefault();
    NetworkTable table = inst.getTable("Sim Logging Table");

    public MotorSimSparkMax(String name, SparkMaxSim motor, double gearRatio, double numberOfMotors, DCMotor typeOfMotor) {
        this.name = name;
        this.motor = motor;
        this.gearRatio = gearRatio;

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

        this.motor.iterate(motorVelocity.get() * gearRatio / (2 * Math.PI) * 60, 12, 0.004);
        this.motor.setBusVoltage(12);
        this.motorVoltage.set(this.motor.getAppliedOutput() * motor.getBusVoltage());  

        this.motor.setPosition(motorPosition.get() * gearRatio / (2 * Math.PI));
        this.motor.setVelocity(motorVelocity.get() * gearRatio / (2 * Math.PI) * 60);;
    }

    public String getName(){
        return name;
    }

    public SparkMaxSim getSparkMaxSim(){
        return this.motor;
    }


}
