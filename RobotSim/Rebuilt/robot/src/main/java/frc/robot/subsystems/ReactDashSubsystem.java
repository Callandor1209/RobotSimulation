package frc.robot.subsystems;

import edu.wpi.first.networktables.BooleanPublisher;
import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.IntegerPublisher;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StringPublisher;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Robot;
import frc.robot.util.Field.FieldZones.Zones;
import frc.robot.util.GameStates;
import frc.robot.util.ShootOnTheMoveLogic;

public class ReactDashSubsystem extends SubsystemBase {
  public static final String AUTO_TAB_NAME = "Autonomous";
  public static final String TELEOP_TAB_NAME = "Teleop";
  public static final NetworkTable ReactDash = NetworkTableInstance.getDefault().getTable("ReactDash");

  private StringPublisher _goTotabPub;
  private IntegerPublisher _locationPub;

  private BooleanPublisher _joystick0Pub;
  private BooleanPublisher _joystick2Pub;
  private BooleanPublisher _joystick3Pub;
  private BooleanPublisher _intakePub;
  private StringPublisher _zonePub;

  private BooleanPublisher _cameraFL;
  private BooleanPublisher _cameraFR;
  private BooleanPublisher _cameraBL;
  private BooleanPublisher _cameraBR;
  private BooleanPublisher _cameraTracking;

  private DoublePublisher _intakeRollerSpeed;
  private DoublePublisher _timeLeft;

  private StringPublisher _currentShift;
  private StringPublisher _firstShift;

  private StringPublisher _currentHood;
  private StringPublisher _currentShoot;

  private DoublePublisher _shootOffset;
  private DoublePublisher _hoodOffset;

  private DoublePublisher _turretOffset;

  public ReactDashSubsystem() {
    var autoTable = ReactDashSubsystem.ReactDash.getSubTable("Main");
    _goTotabPub = autoTable.getStringTopic("rpub/goTotab").publish();
    _locationPub = autoTable.getIntegerTopic("rpub/driverStation").publish();

    _joystick0Pub = autoTable.getBooleanTopic("rpub/joystick0").publish();
    _joystick2Pub = autoTable.getBooleanTopic("rpub/joystick2").publish();
    _joystick3Pub = autoTable.getBooleanTopic("rpub/joystick3").publish();

    _intakePub = autoTable.getBooleanTopic("rpub/intake").publish();
    _zonePub = autoTable.getStringTopic("rpub/zone").publish();

    _cameraFL = autoTable.getBooleanTopic("rpub/cameraFL").publish();
    _cameraFR = autoTable.getBooleanTopic("rpub/cameraFR").publish();
    _cameraBL = autoTable.getBooleanTopic("rpub/cameraBL").publish();
    _cameraBR = autoTable.getBooleanTopic("rpub/cameraBR").publish();
    _cameraTracking = autoTable.getBooleanTopic("rpub/cameraTracking").publish();

    _firstShift = autoTable.getStringTopic("rpub/firstShift").publish();

    _currentHood = autoTable.getStringTopic("rpub/currentHood").publish();
    _currentShoot = autoTable.getStringTopic("rpub/currentShoot").publish();

    _intakeRollerSpeed = autoTable.getDoubleTopic("rpub/intakeSpeed").publish();

    _timeLeft = autoTable.getDoubleTopic("rpub/timeLeft").publish();
    _currentShift = autoTable.getStringTopic("rpub/currentShift").publish();

    _shootOffset = autoTable.getDoubleTopic("rpub/shootOffset").publish();
    _hoodOffset = autoTable.getDoubleTopic("rpub/hoodOffset").publish();

    _turretOffset = autoTable.getDoubleTopic("rpub/turretOffset").publish();

  }

  private double[] getSpot() {
    return new double[] {
        (double) Robot.DRIVETRAIN_SUBSYSTEM.getPose().getX(),
        (double) Robot.DRIVETRAIN_SUBSYSTEM.getPose().getY()
    };
  }

  @Override
  public void periodic() {
    _locationPub.set(DriverStation.getLocation().orElse(0));
    _joystick0Pub.set(DriverStation.getStickButtonCount(0) > 0);
    _joystick3Pub.set(DriverStation.getStickButtonCount(5) > 0);
    _intakePub.set(Robot.INTAKE_ROLLER_SUBSYSTEM.isIntaking());
    _zonePub.set(Robot.FIELD_ZONES.getCurrentZone() == null ? Zones.ALLIANCE_ZONE.name()
        : Robot.FIELD_ZONES.getCurrentZone().name());
    _cameraFL.set(Robot.VISION_LOCALIZATION_SUBSYSTEM.getFrontLeftCameraIsConnected());
    _cameraFR.set(Robot.VISION_LOCALIZATION_SUBSYSTEM.getFrontRightCameraIsConnected());
    _cameraBL.set(Robot.VISION_LOCALIZATION_SUBSYSTEM.getBackLeftCameraIsConnected());
    _cameraBR.set(Robot.VISION_LOCALIZATION_SUBSYSTEM.getBackRightCameraIsConnected());
    _cameraTracking.set(Robot.VISION_LOCALIZATION_SUBSYSTEM.trackingCameraConnected());

    _intakeRollerSpeed.set(Robot.INTAKE_ROLLER_SUBSYSTEM.getIntakeMotorPower());

    _timeLeft.set(GameStates.getTimeLeftInShift());
    _currentShift.set(GameStates.currentShift.toString());

    setHoodAndShootThings();

    _shootOffset.set(Robot.SHOOT_OFFSET);
    _hoodOffset.set(Robot.HOOD_OFFSET);
  }

  private void setHoodAndShootThings() {
    double distance = ShootOnTheMoveLogic.getEstimatedDistance();

    double speed = Robot.SHOOTER_SUBSYSTEM.getShooterSpeedForDistance(distance);
    String formatted = String.format("%.3f", speed);
    _currentShoot.set(formatted);

    double position = Robot.ADJUSTABLE_HOOD_SUBSYSTEM.getPositionFromDistance(distance);
    String positionFormat = String.format("%.3f", position);
    _currentHood.set(positionFormat);
  }

  public void SwitchTab(String tab) {
    _goTotabPub.set(tab);
  }

  public void setFirstShift(Boolean blue) {
    if (blue && Robot.allianceColor == DriverStation.Alliance.Blue) {
      _firstShift.set("Y");
    } else if (!blue && Robot.allianceColor == DriverStation.Alliance.Red) {
      _firstShift.set("Y");
    } else {
      _firstShift.set("N");
    }
  }
}
