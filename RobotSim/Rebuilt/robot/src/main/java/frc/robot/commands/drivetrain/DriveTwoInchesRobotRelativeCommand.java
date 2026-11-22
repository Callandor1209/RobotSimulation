package frc.robot.commands.drivetrain;

import org.littletonrobotics.junction.Logger;

import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Transform2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Robot;

public class DriveTwoInchesRobotRelativeCommand extends Command {
    private Pose2d _targetPose;
    private Timer _timer = new Timer();
    private final double _twoInchesInMeters = 0.0508; // corect value is 0.0508
    // private final double _twoInchesInMeters = 1;
    private PIDController _drivePID = new PIDController(12, 0, 0);
    double xSpeed = 0;
    double ySpeed = 0;
    char _direction;
    boolean isMovingInVX;

    /**
     * @param direction F for forward, B for backward, L for left, and R for right
     */
    public DriveTwoInchesRobotRelativeCommand(char direction) {
        addRequirements(Robot.DRIVETRAIN_SUBSYSTEM);
        _direction = direction;
        _timer.start();
    }

    @Override
    public void initialize() {
        isMovingInVX = false;
        _timer.reset();

        switch (_direction) {
            case 'F':
                _targetPose = Robot.DRIVETRAIN_SUBSYSTEM.getTargetPoseFromRobotRelativeChange(_twoInchesInMeters, 0);
                break;
            case 'B':
                _targetPose = Robot.DRIVETRAIN_SUBSYSTEM.getTargetPoseFromRobotRelativeChange(-_twoInchesInMeters, 0);
                break;
            case 'L':
                _targetPose = Robot.DRIVETRAIN_SUBSYSTEM.getTargetPoseFromRobotRelativeChange(0, _twoInchesInMeters);
                break;
            case 'R':
                _targetPose = Robot.DRIVETRAIN_SUBSYSTEM.getTargetPoseFromRobotRelativeChange(0, -_twoInchesInMeters);
                break;
            default:
                throw new IllegalArgumentException("Invalid direction");
        }

        Logger.recordOutput("Command/DriveTwoInchesRobotRelativeCommand timeout", false);
        if (_direction == 'F' || _direction == 'B') {
            isMovingInVX = true;
        } else {
            isMovingInVX = false;
        }
    }

    @Override
    public void execute() {
        double[] speeds = Robot.DRIVETRAIN_SUBSYSTEM.calculateSpeeds(_targetPose, _drivePID);
        ChassisSpeeds speed = new ChassisSpeeds(speeds[0], speeds[1], 0);
        Logger.recordOutput("Speeds", speed);
        Robot.DRIVETRAIN_SUBSYSTEM.driveAutoWithFeedforward(
                ChassisSpeeds.fromFieldRelativeSpeeds(speed, Robot.DRIVETRAIN_SUBSYSTEM.getGyroscopeRotation()), 0,
                isMovingInVX);
    }

    @Override
    public void end(boolean interrupted) {
    }

    @Override
    public boolean isFinished() {
        Transform2d pose = Robot.DRIVETRAIN_SUBSYSTEM.getPose().minus(_targetPose);
        if (_timer.get() > 1 || (Math.abs(pose.getX()) < 0.00254 && Math.abs(pose.getY()) < 0.00254)) { // 1/10 of an
                                                                                                        // inch
            if (_timer.get() > 1) {
                Logger.recordOutput("Command/DriveTwoInchesRobotRelativeCommand timeout", true);
            }
            System.out.println("Final drive two inches pose: " + Robot.DRIVETRAIN_SUBSYSTEM.getPose());
            return true;
        }
        return false;
    }
}