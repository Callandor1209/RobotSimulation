package frc.robot.util.ReactDash;

import edu.wpi.first.networktables.DoubleArrayPublisher;
import edu.wpi.first.networktables.DoubleArraySubscriber;
import edu.wpi.first.networktables.NetworkTableInstance;

/** Add your docs here. */
public class DoubleArrayPubSubTopic {
  private DoubleArraySubscriber _sub;
  private DoubleArrayPublisher _pub;
  private double[] _cache;

  public DoubleArrayPubSubTopic(String topicPath, double[] defaultValue) {
    var subTopicPath = ReactDashConstants.RobotSubscribeBasePath + topicPath;
    var pubTopicPath = ReactDashConstants.RobotPublishBasePath + topicPath;
    _sub = NetworkTableInstance.getDefault().getDoubleArrayTopic(subTopicPath).subscribe(defaultValue);
    _pub = NetworkTableInstance.getDefault().getDoubleArrayTopic(pubTopicPath).publish();
    _cache = defaultValue;
  }

  public double[] getValue() {
    return _cache;
  }

  public void periodic() {
    _cache = _sub.get();
    _pub.set(_cache);
  }
}