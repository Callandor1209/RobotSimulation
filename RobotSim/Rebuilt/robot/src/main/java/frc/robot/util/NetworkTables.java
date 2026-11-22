// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

import java.util.ArrayList;

import org.littletonrobotics.junction.Logger;

import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.Pigeon2;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.sim.ChassisReference;
import com.ctre.phoenix6.swerve.SwerveModule;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.networktables.DoubleArrayPublisher;
import edu.wpi.first.networktables.DoubleArraySubscriber;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StringArrayPublisher;
import edu.wpi.first.networktables.StringArraySubscriber;
import edu.wpi.first.networktables.StructSubscriber;
import frc.robot.Robot;

/** Add your docs here. */
public class NetworkTables {
    //This class is for anything going between Python and Java, all Subscribers and Publishers go through here
    //Any variables the rest of the robot code needs should be public in this class

    DoublePublisher totalTime;
    DoubleArrayPublisher steerVoltages;
    DoubleArrayPublisher driveVoltages;

    DoubleArraySubscriber steerPositions;
    DoubleArraySubscriber steerVelocities;

    DoubleArraySubscriber drivePositions;
    DoubleArraySubscriber driveVelocities;

    StructSubscriber<Pose3d> robotPosition;

    Pigeon2 pigeon2 = Robot.DRIVETRAIN_SUBSYSTEM.getPigeon2();

    ArrayList<Double> steerVoltageArray = new ArrayList<>();
    ArrayList<Double> driveVoltageArray = new ArrayList<>();

    NetworkTableInstance inst = NetworkTableInstance.getDefault();
    NetworkTable table = inst.getTable("Sim Logging Table");

    private ArrayList<String> subsystemArray = new ArrayList<>();
    private StringArrayPublisher  subsystemArrayPub;

    private ArrayList<Double> gearRatioArray = new ArrayList<>();
    private DoubleArrayPublisher gearRatioPub;

    public NetworkTables() {

        subsystemArrayPub = table.getStringArrayTopic("subsystemArray").publish();
        gearRatioPub = table.getDoubleArrayTopic("gearRatioArray").publish();

        totalTime = table.getDoubleTopic("totalTime").publish();

        steerVoltages = table.getDoubleArrayTopic("steerVoltages").publish();
        driveVoltages = table.getDoubleArrayTopic("driveVoltages").publish();

        steerPositions = table.getDoubleArrayTopic("steerPositions").subscribe(new double[] {0,0,0,0});

        steerVelocities = table.getDoubleArrayTopic("steerVelocities").subscribe(new double[] {0,0,0,0});

        drivePositions = table.getDoubleArrayTopic("drivePositions").subscribe(new double[] {0,0,0,0});

        driveVelocities = table.getDoubleArrayTopic("driveVelocities").subscribe(new double[] {0,0,0,0});

        robotPosition = table.getStructTopic("robotPosition", Pose3d.struct).subscribe(new Pose3d());
    }

    public void periodic() {
        totalTime.set(Robot.lastLoopTime);

       subsystemArrayPub.set(subsystemArray.toArray(new String[0]));
       gearRatioPub.set(gearRatioArray.stream().mapToDouble(Double::doubleValue).toArray());

       
        Pose3d robotPos = robotPosition.get();

        pigeon2.getSimState().setSupplyVoltage(12);
        pigeon2.getSimState().setRawYaw(Math.toDegrees(robotPos.getRotation().getZ()));

        //Flush last so this loop's values go out now instead of next loop
        inst.flush();
    }

    public Pose2d getSimTruePose(){
        Pose3d robotPos = robotPosition.get();
        return new Pose2d(robotPos.getX(), robotPos.getY(), new Rotation2d(robotPos.getRotation().getZ()));
    }


    @Deprecated
    private void logSwerveModules(){
        //DO NOT USE THIS 
        //Simply for posterities sake or something like that I guess, can delete later
        SwerveModule[] modules = Robot.DRIVETRAIN_SUBSYSTEM.getModules();

         //System.out.println(modules[0].getSteerMotor().getPosition());

        double[] steerPos = steerPositions.get();
        double[] steerVel = steerVelocities.get();
        double[] drivePos = drivePositions.get();
        double[] driveVel = driveVelocities.get();  

        Pose3d robotPos = robotPosition.get();

        pigeon2.getSimState().setSupplyVoltage(12);
        pigeon2.getSimState().setRawYaw(Math.toDegrees(robotPos.getRotation().getZ()));


        
 
        for(int i = 0; i < modules.length; i++){
            TalonFX steer = (TalonFX) modules[i].getSteerMotor();
            TalonFX drive = (TalonFX) modules[i].getDriveMotor();
            CANcoder encoder = (CANcoder) modules[i].getEncoder();
            if(i == 1 || i == 3){
                drive.getSimState().Orientation = ChassisReference.Clockwise_Positive;

            }
            else{
                drive.getSimState().Orientation = ChassisReference.CounterClockwise_Positive;
            }
            steer.getSimState().Orientation = ChassisReference.CounterClockwise_Positive    ;
            encoder.getSimState().Orientation = ChassisReference.CounterClockwise_Positive  ;
            steer.getSimState().setSupplyVoltage(12);
            steer.getSimState().setRawRotorPosition(steerPos[i] * 21.4286 / (2 * Math.PI));
            steer.getSimState().setRotorVelocity(steerVel[i]  * 21.4286 / (2 * Math.PI));
            drive.getSimState().setSupplyVoltage(12);
            drive.getSimState().setRawRotorPosition(drivePos[i] * 6.75 / (2 * Math.PI));
            drive.getSimState().setRotorVelocity(driveVel[i] *  6.75 / (2 * Math.PI));
            encoder.getSimState().setSupplyVoltage(12);
            encoder.getSimState().setRawPosition(steerPos[i] / (2 * Math.PI));
            encoder.getSimState().setVelocity(steerVel[i] / (2 * Math.PI));
            steerVoltageArray.add(steer.getSimState().getMotorVoltage());
            driveVoltageArray.add(drive.getSimState().getMotorVoltage());
        }
        double[] steerVolts = steerVoltageArray.stream().mapToDouble(Double::doubleValue).toArray();
        double[] driveVolts = driveVoltageArray.stream().mapToDouble(Double::doubleValue).toArray();
        steerVoltages.set(steerVolts);
        driveVoltages.set(driveVolts);
        driveVoltageArray.clear();   
        steerVoltageArray.clear();

        
    }

    public void registerSubsystem(String name, double gearRatio){
        subsystemArray.add(name);
        gearRatioArray.add(gearRatio);
    }

    //The decided way of logging swerves will be fl fr bl br (in accordance with the Phoenix CTRE method of logging )
}