package frc.robot.subsystems;

import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.util.Field.FieldZones.Zones;
import frc.robot.util.GameStates.CurrentShift;
import frc.robot.util.GameStates.FeedMode;
import frc.robot.util.GameStates.HoodMode;
import frc.robot.util.GameStates.ScoreMode;
import frc.robot.util.GameStates.TurretMode;
import frc.robot.util.ReactDash.BooleanPubSubTopic;
import frc.robot.util.ReactDash.DoublePubSubTopic;
import frc.robot.util.ReactDash.StringPubSubTopic;

public class TeleopDashboardSubsystem extends SubsystemBase {

  private BooleanPubSubTopic _mechanismOverride = new BooleanPubSubTopic("/Teleop/mechanismAutoOverride", false);
  private BooleanPubSubTopic _intakeLimitOverride = new BooleanPubSubTopic("/Teleop/intakeLimitOverride", false);
  private BooleanPubSubTopic _turretLimitOverride = new BooleanPubSubTopic("/Teleop/turretLimitOverride", false);
  private BooleanPubSubTopic _hoodLimitOverride = new BooleanPubSubTopic("/Teleop/hoodLimitOverride", false);

  private BooleanPubSubTopic _shiftOverride = new BooleanPubSubTopic("/Teleop/shiftOverride", false);
  private BooleanPubSubTopic _feedMode = new BooleanPubSubTopic("/Teleop/feedMode", false);
  private BooleanPubSubTopic _scoreMode = new BooleanPubSubTopic("/Teleop/shootMode", false);
  private StringPubSubTopic _shift = new StringPubSubTopic("/Teleop/shift", "T");
  private BooleanPubSubTopic _hood = new BooleanPubSubTopic("/Teleop/hood", true);
  private BooleanPubSubTopic _turretOn = new BooleanPubSubTopic("/Teleop/turretOn", true);

  private BooleanPubSubTopic _turretOverride = new BooleanPubSubTopic("/Teleop/turretOverride", false);
  private StringPubSubTopic _turretMode = new StringPubSubTopic("/Teleop/turretMode", "G");

  private BooleanPubSubTopic _zoneOverride = new BooleanPubSubTopic("/Teleop/zoneOverride", false);
  private StringPubSubTopic _zoneMode = new StringPubSubTopic("/Teleop/zone", "A");

  private DoublePubSubTopic _driveAutoSpeed = new DoublePubSubTopic("/Teleop/driveSpeed", 0);
  private StringPubSubTopic _driveDirection = new StringPubSubTopic("/Teleop/directionDrive", "F");

  private BooleanPubSubTopic _driveOverride = new BooleanPubSubTopic("/Teleop/overridedriveSpeed", false);

  private DoublePubSubTopic _hoodPosition = new DoublePubSubTopic("/Teleop/hoodPosition", 0);
  private BooleanPubSubTopic _hoodPositionOverride = new BooleanPubSubTopic("/Teleop/overridehoodPosition", false);

  private DoublePubSubTopic _shootSpeed = new DoublePubSubTopic("/Teleop/shootSpeed", 0);
  private BooleanPubSubTopic _shootSpeedOverride = new BooleanPubSubTopic("/Teleop/overrideshootSpeed", false);

  private BooleanPubSubTopic _turnOn = new BooleanPubSubTopic("/Teleop/turnOn", true);

  private BooleanPubSubTopic _shootAutoOn = new BooleanPubSubTopic("/Teleop/shootAutoOn", true);

  private BooleanPubSubTopic _backupShoot = new BooleanPubSubTopic("/Teleop/backup", false);

  private BooleanPubSubTopic _brownoutDrive = new BooleanPubSubTopic("/Teleop/brownoutDrive", false);
  private BooleanPubSubTopic _intakeExtend = new BooleanPubSubTopic("/Teleop/intakeExtend", false);

  public TeleopDashboardSubsystem() {
  }

  @Override
  public void periodic() {
    _shiftOverride.periodic();
    _shift.periodic();
    _feedMode.periodic();
    _scoreMode.periodic();
    _hood.periodic();

    _turretOverride.periodic();
    _turretMode.periodic();

    _driveAutoSpeed.periodic();
    _driveDirection.periodic();
    _driveOverride.periodic();

    _mechanismOverride.periodic();
    _hoodLimitOverride.periodic();
    _intakeLimitOverride.periodic();
    _turretLimitOverride.periodic();

    _zoneOverride.periodic();
    _zoneMode.periodic();
    _turretOn.periodic();

    _hoodPosition.periodic();
    _shootSpeed.periodic();

    _hoodPositionOverride.periodic();
    _shootSpeedOverride.periodic();

    _turnOn.periodic();

    _shootAutoOn.periodic();

    _backupShoot.periodic();
    _brownoutDrive.periodic();

    _intakeExtend.periodic();
  }

  public boolean getIntakeExtend() {
    return _intakeExtend.getValue();
  }

  public boolean getBrownoutDrive() {
    return _brownoutDrive.getValue();
  }


  public boolean getBackupShoot() {
    return _backupShoot.getValue();
  }

  public boolean shooterAutoOn() {
    return _shootAutoOn.getValue();
  }

  public boolean turnOn() {
    return _turnOn.getValue();
  }

  public double getHoodPosition() {
    return _hoodPosition.getValue();
  }

  public double getShootSpeed() {
    return _shootSpeed.getValue();
  }

  public boolean getHoodOverride() {
    return _hoodPositionOverride.getValue();
  }

  public boolean getShootOverride() {
    return _shootSpeedOverride.getValue();
  }

  public boolean getZoneOverride() {
    return _zoneOverride.getValue();
  }

  public Zones getFieldZone() {
    switch (_zoneMode.getValue()) {
      case "A":
        return Zones.ALLIANCE_ZONE;
      case "N":
        return Zones.NEUTRAL_ZONE;
      default:
        return Zones.ALLIANCE_ZONE;
    }
  }

  public boolean isTurretOn() {
    return _turretOn.getValue();
  }

  public boolean getMechanismOverride() {
    return _mechanismOverride.getValue();
  }

  public boolean getHoodLimitOverride() {
    return _hoodLimitOverride.getValue();
  }

  public boolean getIntakeLimitOverride() {
    return _intakeLimitOverride.getValue();
  }

  public boolean getTurretLimitOverride() {
    return _turretLimitOverride.getValue();
  }

  public boolean isDriveOverride() {
    return _driveOverride.getValue();
  }

  public boolean getTurretOverride() {
    return _turretOverride.getValue();
  }

  public TurretMode getTurretMode() {
    switch (_turretMode.getValue()) {
      case "G":
        return TurretMode.GOAL;
      case "F":
        return TurretMode.FEED;
      default:
        return TurretMode.GOAL;
    }
  }

  public ScoreMode getScoreMode() {
    return _scoreMode.getValue() ? ScoreMode.AUTO : ScoreMode.MANUAL;
  }

  public FeedMode getFeedMode() {
    return _feedMode.getValue() ? FeedMode.ALWAYS : FeedMode.MANUAL;
  }

  public boolean getHoodMode() {
    return _hood.getValue();
  }

  public CurrentShift getShift() {
    switch (_shift.getValue()) {
      case "T":
        return CurrentShift.TRANSITION;
      case "A":
        return CurrentShift.ACTIVE;
      case "I":
        return CurrentShift.INACTIVE;
      case "E":
        return CurrentShift.ENDGAME;
      default:
        return CurrentShift.UNKNOWN;
    }
  }

  public boolean shiftOverride() {
    return _shiftOverride.getValue();
  }

  public double getAutoDriveSpeed() {
    return _driveAutoSpeed.getValue();
  }

  public String getAutoDriveDirection() {
    return _driveDirection.getValue();
  }
}