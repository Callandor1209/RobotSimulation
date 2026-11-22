package frc.robot.subsystems;

import java.util.LinkedHashMap;
import java.util.Map;

import com.pathplanner.lib.commands.PathPlannerAuto;

import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.PubSubOption;
import edu.wpi.first.networktables.StringArrayPublisher;
import edu.wpi.first.networktables.StringPublisher;
import edu.wpi.first.networktables.StringSubscriber;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.WaitCommand;
import frc.robot.Robot;
import frc.robot.util.AutoMode;

public class AutoChooserReactSubsystem extends SubsystemBase {
  private final Map<String, AutoMode> _autos = new LinkedHashMap<>();

  private AutoMode _redDefault;
  private AutoMode _blueDefault;
  private Alliance _currentAlliance = null;

  private StringArrayPublisher _optionsPub;
  private StringSubscriber _selectedAutoSub;
  private StringPublisher _selectedAutoRobotPub;

  private DoubleSubscriber _autoDelaySub;
  private DoublePublisher _autoDelayRobotPub;

  private DoublePublisher _matchTimePub;
  private StringPublisher _alliancePub;

  public AutoChooserReactSubsystem() {
    var autoTable = ReactDashSubsystem.ReactDash.getSubTable("Autonomous");
    _optionsPub = autoTable.getStringArrayTopic("rpub/options").publish();
    _selectedAutoSub = autoTable.getStringTopic("dpub/selectedAuto").subscribe(null);
    _selectedAutoRobotPub = autoTable.getStringTopic("rpub/selectedAuto").publish(PubSubOption.periodic(10));

    _autoDelaySub = autoTable.getDoubleTopic("dpub/autoDelay").subscribe(0);
    _autoDelayRobotPub = autoTable.getDoubleTopic("rpub/autoDelayFromRobot").publish();

    _matchTimePub = autoTable.getDoubleTopic("rpub/matchTime").publish();
    _alliancePub = autoTable.getStringTopic("rpub/alliance").publish();

    // BLUE SIDE
    this.addBlueDefault(
        new AutoMode("B1: Depot",
            new PathPlannerAuto("Depot")));
    this.addOption(
        new AutoMode("B2: Right-2-Cycle-Middle",
            new PathPlannerAuto("Right-2-Cycle-Middle")));
    this.addOption(
        new AutoMode("B3: Left-2-Cycle-Middle",
            new PathPlannerAuto("Left-2-Cycle-Middle")));
    this.addOption(
        new AutoMode("B4: Left-1-Cycle",
            new PathPlannerAuto("Left-1-Cycle")));
    this.addOption(
        new AutoMode("B5: Right-1-Cycle",
            new PathPlannerAuto("Right-1-Cycle")));
    this.addOption(
        new AutoMode("B6: Agressive-2-Cycle-Right",
            new PathPlannerAuto("Agressive-2-Cycle-Right")));
    this.addOption(
        new AutoMode("B7: Agressive-2-Cycle-Left",
            new PathPlannerAuto("Agressive-2-Cycle-Left")));
    this.addOption(
        new AutoMode("B8: Feeding-Right-2-Cycle-Middle",
            new PathPlannerAuto("Feeding-Right-2-Cycle-Middle")));
    this.addOption(
        new AutoMode("B9: Feeding-Left-2-Cycle-Middle",
            new PathPlannerAuto("Feeding-Left-2-Cycle-Middle")));

    // RED SIDE
    this.addRedDefault(
        new AutoMode("R1: Depot",
            new PathPlannerAuto("Depot")));
    this.addOption(
        new AutoMode("R2: Right-2-Cycle-Middle",
            new PathPlannerAuto("Right-2-Cycle-Middle")));
    this.addOption(
        new AutoMode("R3: Left-2-Cycle-Middle",
            new PathPlannerAuto("Left-2-Cycle-Middle")));
    this.addOption(
        new AutoMode("R4: Left-1-Cycle",
            new PathPlannerAuto("Left-1-Cycle")));
    this.addOption(
        new AutoMode("R5: Right-1-Cycle",
            new PathPlannerAuto("Right-1-Cycle")));
    this.addOption(
        new AutoMode("R6: Agressive-2-Cycle-Right",
            new PathPlannerAuto("Agressive-2-Cycle-Right")));
    this.addOption(
        new AutoMode("R7: Agressive-2-Cycle-Left",
            new PathPlannerAuto("Agressive-2-Cycle-Left")));
    this.addOption(
        new AutoMode("R8: Feeding-Right-2-Cycle-Middle",
            new PathPlannerAuto("Feeding-Right-2-Cycle-Middle")));
    this.addOption(
        new AutoMode("R9: Feeding-Left-2-Cycle-Middle",
            new PathPlannerAuto("Feeding-Left-2-Cycle-Middle")));
  }

  private void addOption(AutoMode auto) {
    _autos.put(auto.getText(), auto);
  }

  private void addBlueDefault(AutoMode auto) {
    _blueDefault = auto;
    _autos.put(auto.getText(), auto);
  }

  private void addRedDefault(AutoMode auto) {
    _redDefault = auto;
    _autos.put(auto.getText(), auto);
  }

  private AutoMode GetAuto() {
    String selectedAuto = _selectedAutoSub.get(null);
    if (selectedAuto == null) {
      return this.GetDefaultAuto();
    }

    var chosen = _autos.getOrDefault(selectedAuto, null);
    if (chosen == null) {
      return this.GetDefaultAuto();
    }

    return chosen;
  }

  public void BuildAutoChooser(Alliance allianceColor) {
    // does nothing, here for backward compatibility
  }

  public void ShowTab() {
    Robot.REACT_DASH_SUBSYSTEM.SwitchTab(ReactDashSubsystem.AUTO_TAB_NAME);
  }

  public Command GetAutoCommand() {
    System.out.println("AUTOOO " + this.GetAuto().getText());
    return new WaitCommand(_autoDelaySub.get()).andThen(this.GetAuto().getCommand());
  }

  private AutoMode GetDefaultAuto() {
    return DriverStation.getAlliance().orElseGet(() -> Alliance.Blue) == Alliance.Blue ? _blueDefault : _redDefault;
  }

  private void UpdateAlliance(Alliance alliance) {
    var startsWith = alliance == Alliance.Blue ? "B" : "R";
    var keys = _autos.keySet().stream().filter(s -> s.startsWith(startsWith)).toArray(String[]::new);
    _optionsPub.set(keys);
    _currentAlliance = alliance;
  }

  @Override
  public void periodic() {
    var alliance = DriverStation.getAlliance().orElseGet(() -> Alliance.Blue);
    if (_currentAlliance != alliance) {
      this.UpdateAlliance(alliance);
    }

    _selectedAutoRobotPub.set(this.GetAuto().getText());
    _autoDelayRobotPub.set(_autoDelaySub.get());

    _matchTimePub.set(Timer.getMatchTime());
    _alliancePub.set(alliance.name());

  }
}