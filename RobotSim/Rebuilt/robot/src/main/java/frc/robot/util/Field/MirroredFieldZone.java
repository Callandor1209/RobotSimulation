// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util.Field;

import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import frc.robot.util.Field.FieldZones.Zones;

/** Add your docs here. */
public class MirroredFieldZone {
    
    private FieldZone blueFieldZone;
    private FieldZone redFieldZone;

    //square
    public MirroredFieldZone(String name, Translation2d bottomRight, Translation2d topLeft, Zones zone){
        blueFieldZone = new FieldZone(name, Alliance.Blue, bottomRight,topLeft, zone);
        redFieldZone = new FieldZone(name, Alliance.Red, FieldMeasurements.flip(bottomRight), FieldMeasurements.flip(topLeft), zone);
    }

    //circle
    public MirroredFieldZone(String name, double radius, Translation2d center, Zones zone){
        blueFieldZone = new FieldZone(name, Alliance.Blue,center, radius , zone);
        redFieldZone = new FieldZone(name, Alliance.Red, FieldMeasurements.flip(center), radius, zone);
    }

    //No shape 
    public MirroredFieldZone(String name, Zones zone){
        blueFieldZone = new FieldZone(name, Alliance.Blue, zone);
        redFieldZone = new FieldZone(name, Alliance.Red, zone);
    }

    public FieldZone getRedFieldZone(){
        return redFieldZone;
    }

    public FieldZone getBlueFieldZone(){
        return blueFieldZone;
    }


}
