// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.util;

/** Add your docs here. */
public class encoderReconstructionLogic {

  private double encoderToWrappedRadians(double encoderValue) {
    double radians = encoderValue * 2 * Math.PI;
    while (radians > Math.PI) {
      radians -= 2 * Math.PI;
    }
    while (radians < -Math.PI) {
      radians += 2 * Math.PI;
    }
    return radians;
  }

}
