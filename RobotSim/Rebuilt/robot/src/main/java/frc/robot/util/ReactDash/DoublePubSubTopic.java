package frc.robot.util.ReactDash;

import edu.wpi.first.networktables.DoublePublisher;
import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.NetworkTableInstance;

/** Add your docs here. */
public class DoublePubSubTopic {
  private DoubleSubscriber _sub;
  private DoublePublisher _pub;
  private double _cache;

  public DoublePubSubTopic(String topicPath, double defaultValue) {
    var subTopicPath = ReactDashConstants.RobotSubscribeBasePath + topicPath;
    var pubTopicPath = ReactDashConstants.RobotPublishBasePath + topicPath;
    _sub = NetworkTableInstance.getDefault().getDoubleTopic(subTopicPath).subscribe(defaultValue);
    _pub = NetworkTableInstance.getDefault().getDoubleTopic(pubTopicPath).publish();
    _cache = defaultValue;
  }

  public double getValue() {
    return _cache;
  }

  public void periodic() {
    _cache = _sub.get();
    _pub.set(_cache);
  }
}