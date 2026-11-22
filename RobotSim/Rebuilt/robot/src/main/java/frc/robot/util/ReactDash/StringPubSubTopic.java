package frc.robot.util.ReactDash;

import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.StringPublisher;
import edu.wpi.first.networktables.StringSubscriber;

/** Add your docs here. */
public class StringPubSubTopic {
  private StringSubscriber _sub;
  private StringPublisher _pub;
  private String _cache;

  public StringPubSubTopic(String topicPath, String defaultValue) {
    var subTopicPath = ReactDashConstants.RobotSubscribeBasePath + topicPath;
    var pubTopicPath = ReactDashConstants.RobotPublishBasePath + topicPath;
    _sub = NetworkTableInstance.getDefault().getStringTopic(subTopicPath).subscribe(defaultValue);
    _pub = NetworkTableInstance.getDefault().getStringTopic(pubTopicPath).publish();
    _cache = defaultValue;
  }

  public String getValue() {
    return _cache;
  }

  public void periodic() {
    _cache = _sub.get();
    _pub.set(_cache);
  }
}