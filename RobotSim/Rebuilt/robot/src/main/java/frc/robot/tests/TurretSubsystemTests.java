package frc.robot.tests;

import frc.robot.subsystems.*;

public class TurretSubsystemTests {
  public static void runTests() {
    TurretSubsystemTests.negativeLimitTest();
  }

  public static void negativeLimitTest() {
    var subsystem = new TurretSubsystem();
    var internalRotation = 0;
    var externalTarget = 220;
    
    var internalTarget = subsystem._calculateInternalRotationalTarget(internalRotation, externalTarget);// call private class method
    System.out.println(internalTarget);
    if (internalTarget == -140) {
      System.out.println("negativeLimitTest succeeded");
    } else {
      System.out.println("negativeLimitTest failed");
    }
  }
}
