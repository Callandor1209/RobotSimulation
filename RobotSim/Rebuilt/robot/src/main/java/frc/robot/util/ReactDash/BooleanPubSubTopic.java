package frc.robot.util.ReactDash;

import edu.wpi.first.networktables.BooleanPublisher;
import edu.wpi.first.networktables.BooleanSubscriber;
import edu.wpi.first.networktables.NetworkTableInstance;

/** Add your docs here. */
public class BooleanPubSubTopic {
  private BooleanSubscriber _sub;
  private BooleanPublisher _pub;
  private boolean _cache;

  public BooleanPubSubTopic(String topicPath, boolean defaultValue) {
    var subTopicPath = ReactDashConstants.RobotSubscribeBasePath + topicPath;
    var pubTopicPath = ReactDashConstants.RobotPublishBasePath + topicPath;
    _sub = NetworkTableInstance.getDefault().getBooleanTopic(subTopicPath).subscribe(defaultValue);
    _pub = NetworkTableInstance.getDefault().getBooleanTopic(pubTopicPath).publish();
    _cache = defaultValue;
  }

  public boolean getValue() {
    return _cache;
  }

  public void periodic() {
    _cache = _sub.get();
    _pub.set(_cache);
  }
}