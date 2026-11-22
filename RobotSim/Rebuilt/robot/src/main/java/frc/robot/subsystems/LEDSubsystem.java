// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Meters;
import static edu.wpi.first.units.Units.MetersPerSecond;
import static edu.wpi.first.units.Units.Seconds;

import org.littletonrobotics.junction.Logger;

import edu.wpi.first.units.measure.Distance;
import edu.wpi.first.wpilibj.AddressableLED;
import edu.wpi.first.wpilibj.AddressableLEDBuffer;
import edu.wpi.first.wpilibj.AddressableLEDBufferView;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.LEDPattern;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj.util.Color;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.util.constants.Constants;
import static edu.wpi.first.units.Units.Percent;

public class LEDSubsystem extends SubsystemBase {
  // creating LED patterns
  /* 
  LEDPattern red = LEDPattern.solid(Color.kRed);
  LEDPattern orange = LEDPattern.solid(Color.kOrange);
  LEDPattern yellow = LEDPattern.solid(Color.kYellow);
  LEDPattern green = LEDPattern.solid(Color.kGreen);
  LEDPattern blinkingGreen = green.blink(Seconds.of(0.1));
  LEDPattern blue = LEDPattern.solid(Color.kDeepSkyBlue);
  LEDPattern purple = LEDPattern.solid(Color.kPurple);
  LEDPattern white = LEDPattern.solid(Color.kBlanchedAlmond);
  public final LEDPattern m_rainbow = LEDPattern.rainbow(255, 128);
  public static final Distance kLedSpacing = Meters.of(1 / 120.0);
  Double speed = 0.3;
  LEDPattern scrollingRainbow = m_rainbow.scrollAtAbsoluteSpeed(MetersPerSecond.of(speed), kLedSpacing);
  String color = "";
  */

private static final int kLength = 60; 

  private final AddressableLED m_led;
  private final AddressableLEDBuffer m_ledBuffer;

  private LEDState ledState = LEDState.BLACK;


  private enum LEDState {
    PURPLE(LEDPattern.solid(Color.kPurple).atBrightness(Percent.of(Constants.BRIGHTNESS_LED))),
    SCROLLING_RAINBOW(LEDPattern.rainbow(255, 128).scrollAtAbsoluteSpeed(MetersPerSecond.of(.5), Meters.of(1 / 74.0))),
    BLACK(LEDPattern.solid(Color.kBlack).atBrightness(Percent.of(Constants.BRIGHTNESS_LED))),
    WHITE(LEDPattern.solid(Color.kWhite).atBrightness(Percent.of(Constants.BRIGHTNESS_LED))),
    GREEN(LEDPattern.solid(Color.kGreen).atBrightness(Percent.of(Constants.BRIGHTNESS_LED))),
    RED(LEDPattern.solid(Color.kRed).atBrightness(Percent.of(Constants.BRIGHTNESS_LED)));

    private AddressableLEDBuffer m_ledBuffer = new AddressableLEDBuffer(kLength);
  

    private LEDState(LEDPattern ledPattern) {
      ledPattern.applyTo(m_ledBuffer);
    }

    public AddressableLEDBuffer getLEDBuffer() {
      return m_ledBuffer;
    }
  }

  /** Creates a new LEDSubsystem. */
  public LEDSubsystem() {
    m_led = new AddressableLED(0);
    m_ledBuffer = new AddressableLEDBuffer(kLength);
    m_led.setLength(m_ledBuffer.getLength());
    m_led.setData(m_ledBuffer);
    m_led.start();
  }

  @Override
  public void periodic() {
    boolean isDisabled = DriverStation.isDisabled();
    if (isDisabled) {
      ledState = LEDState.SCROLLING_RAINBOW;
      setScrollingRainbow();
    }
    else if (Robot.ADJUSTABLE_HOOD_SUBSYSTEM.isHoodAtTargetExtentionAccordingToTreeMap()){
      setLeds(LEDState.PURPLE);
    }
    else if (Robot.ADJUSTABLE_HOOD_SUBSYSTEM.isHoodRetracted()){
      setLeds(LEDState.GREEN);
    }
    else{
      setLeds(LEDState.RED);
    }
    if (isDisabled || Robot.isSimulation()) {
      sendToSmartDashboard();
    }
  }

    private void setLeds(LEDState newState) {
    if (newState != ledState) {
      ledState = newState;
      m_led.setData(ledState.getLEDBuffer());
    }
  }

  private void sendToSmartDashboard(){
    int length = m_ledBuffer.getLength();
    String[] data = new String[length];
    for (var i = 0; i < length; i++) {
      data[i] = m_ledBuffer.getLED8Bit(i).toHexString();
    }

    SmartDashboard.putStringArray("LEDSubsystem/ledData", data);
  }

  private void setScrollingRainbow() {
      // all hues at maximum saturation and half brightness
    final LEDPattern m_rainbow = LEDPattern.rainbow(255, 128);

    // Our LED strip has a density of 120 LEDs per meter
    final Distance kLedSpacing = Meters.of(1 / 74.0);

    // Create a new pattern that scrolls the rainbow pattern across the LED strip, moving at a speed
    // of 1 meter per second.
    final LEDPattern m_scrollingRainbow =
      m_rainbow.scrollAtAbsoluteSpeed(MetersPerSecond.of(.5), kLedSpacing);

    // Apply the LED pattern to the data buffer
     m_scrollingRainbow.applyTo(m_ledBuffer);

    // Write the data to the LED strip
    m_led.setData(m_ledBuffer);
  }
}