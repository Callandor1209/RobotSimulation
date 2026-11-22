package frc.robot.tests;

import frc.robot.subsystems.*;

public class ShooterSubsystemTests {
  public static void runTests() {
    ShooterSubsystemTests.distanceToShotSpeedTest();
  }

  public static void distanceToShotSpeedTest() {
    var subsystem = new ShooterSubsystem();
    for (int i = 1; i <= 3; i++) {
      System.out.println(subsystem.getShooterSpeedForDistance(i));
    }
  }
}
