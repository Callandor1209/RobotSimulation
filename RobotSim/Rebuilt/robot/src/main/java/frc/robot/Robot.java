// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import java.io.IOException;

import org.littletonrobotics.junction.LoggedRobot;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.networktables.NT4Publisher;
import org.littletonrobotics.junction.wpilog.WPILOGWriter;
import org.photonvision.PhotonCamera;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.Utils;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;
import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.pathfinding.LocalADStar;
import com.pathplanner.lib.pathfinding.Pathfinding;

import edu.wpi.first.wpilibj.BuiltInAccelerometer;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.GenericHID.RumbleType;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.commands.drivetrain.DriveTwoInchesRobotRelativeCommand;
import frc.robot.commands.drivetrain.DrivetrainDefaultCommand;
import frc.robot.commands.hood.HoodDefaultCommand;
import frc.robot.commands.hood.HoodGoToPositionCommand;
import frc.robot.commands.hood.HoodGoToTreeMapPositionCommand;
import frc.robot.commands.hood.HoodManualCommand;
import frc.robot.commands.indexer.IndexerEjectCommand;
import frc.robot.commands.indexer.IndexerFeedCommand;
import frc.robot.commands.intake.IntakeAgitateOnlyCommand;
import frc.robot.commands.intake.IntakeExtendPivotCommand;
import frc.robot.commands.intake.IntakeForwardCommand;
import frc.robot.commands.intake.IntakePivotDefaultCommand;
import frc.robot.commands.intake.IntakePivotManualCommand;
import frc.robot.commands.intake.IntakeRetractPivotCommand;
import frc.robot.commands.intake.IntakeReverseCommand;
import frc.robot.commands.intake.IntakeRollerAgitateCommand;
import frc.robot.commands.intake.IntakeRollerManualCommand;
import frc.robot.commands.multi.TurretOverrideCommand;
import frc.robot.commands.shooter.ShooterDefaultCommand;
import frc.robot.commands.shooter.ShooterRunAtSpeedCommand;
import frc.robot.commands.turret.TurretGoToAngleCommand;
import frc.robot.commands.turret.TurretHubTrackingCommand;
import frc.robot.commands.turret.TurretManualCommand;
import frc.robot.subsystems.AdjustableHoodSubsystem;
import frc.robot.subsystems.AutoChooserReactSubsystem;
import frc.robot.subsystems.ClimberSubsystem;
import frc.robot.subsystems.DrivetrainSubsystem;
import frc.robot.subsystems.IndexerSubsystem;
import frc.robot.subsystems.IntakePivotSubsystem;
import frc.robot.subsystems.IntakeRollerSubsystem;
import frc.robot.subsystems.PathPlannerConfigurator;
import frc.robot.subsystems.ReactDashSubsystem;
import frc.robot.subsystems.ShooterSubsystem;
import frc.robot.subsystems.TeleopDashboardSubsystem;
import frc.robot.subsystems.TurretSubsystem;
import frc.robot.subsystems.VisionLocalizationSubsystem;
import frc.robot.tests.TestOrchestrator;
import frc.robot.util.Field.FieldZones;
import frc.robot.util.GameStates;
import frc.robot.util.MechanismSim;
import frc.robot.util.MotorSimTalonFX;
import frc.robot.util.NetworkTables;
import frc.robot.util.constants.Constants;
import frc.robot.util.constants.HoodConstants;
import frc.robot.util.constants.TunerConstantsBotC;

/**
 * The methods in this class are called automatically corresponding to each
 * mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the
 * package after creating
 * this project, you must also update the Main.java file in the project.
 */
public class Robot extends LoggedRobot {

  public static final CANBus CAN = new CANBus("canivore");
  public static DriverStation.Alliance allianceColor = Alliance.Blue;

  public static final SwerveRequest.FieldCentric SWERVE_REQUEST_DRIVE = new SwerveRequest.FieldCentric()
      .withDriveRequestType(DriveRequestType.OpenLoopVoltage); // Use open-loop control for drive motors
  public static final SwerveRequest.SwerveDriveBrake SWERVE_REQUEST_BRAKE = new SwerveRequest.SwerveDriveBrake();
  public static final DrivetrainSubsystem DRIVETRAIN_SUBSYSTEM = TunerConstantsBotC.createDrivetrain();
    public static final NetworkTables NETWORK_TABLES = new NetworkTables().withAdvantageKitLogging();
  public static final CommandXboxController DRIVER_CONTROLLER = new CommandXboxController(
      RobotMap.DRIVE_CONTROLLER_PORT);
  public static final CommandXboxController OPERATOR_CONTROLLER = new CommandXboxController(
      RobotMap.OPERATOR_CONTROLLER_PORT);
  public static final TeleopDashboardSubsystem TELEOP_DASHBOARD_SUBSYSTEM = new TeleopDashboardSubsystem();
  public static final ReactDashSubsystem REACT_DASH_SUBSYSTEM = new ReactDashSubsystem();
  public static final TurretSubsystem TURRET_SUBSYSTEM = new TurretSubsystem();
  public static final ClimberSubsystem CLIMBER_SUBSYSTEM = new ClimberSubsystem();
  public static final BuiltInAccelerometer ACCELEROMETER = new BuiltInAccelerometer();
  public static boolean CUT_POWER = false;
  public static boolean CUT_SHOOT_POWER = false;

  public static double SHOOT_OFFSET = 0;
  public static double HOOD_OFFSET = 0;
  public static double TURRET_OFFSET = 0;

  public static final VisionLocalizationSubsystem VISION_LOCALIZATION_SUBSYSTEM = new VisionLocalizationSubsystem();
  public static final SwerveRequest.ApplyRobotSpeeds PATH_APPLY_ROBOT_SPEEDS = new SwerveRequest.ApplyRobotSpeeds();
  public static final IntakeRollerSubsystem INTAKE_ROLLER_SUBSYSTEM = new IntakeRollerSubsystem();
  public static final IntakePivotSubsystem INTAKE_PIVOT_SUBSYSTEM = new IntakePivotSubsystem();
  public static final IndexerSubsystem INDEXER_SUBSYSTEM = new IndexerSubsystem();
  public static final ShooterSubsystem SHOOTER_SUBSYSTEM = new ShooterSubsystem();
  public static final AdjustableHoodSubsystem ADJUSTABLE_HOOD_SUBSYSTEM = new AdjustableHoodSubsystem();
  public static final PathPlannerConfigurator PATHPLANNER_CONFIG = new PathPlannerConfigurator();
  public static final AutoChooserReactSubsystem AUTO_CHOOSER_REACT_SUBSYSTEM = new AutoChooserReactSubsystem();


  public static boolean isIntaking = false;
  public final static FieldZones FIELD_ZONES = new FieldZones();

  private Command autoCommand;

  /**
   * This function is run when the robot is first started up and should be used
   * for any
   * initialization code.
   * 
   */





  private double startTime;
  private double endTime = 0.0;

  public double timesRun = 0;

  public Timer periodicTimer = new Timer();

  public static double lastLoopTime = 0;
  public Robot() {

    super(0.02);
    

      if(isSimulation()){
      ProcessBuilder pb = new ProcessBuilder("py", "-u", "C:\\RobotSimulation\\RobotSim\\sim\\main.py").inheritIO();
      try {
        pb.start();
        // int exitCode = pb.start().waitFor();
        // if(exitCode != 0){
        //   System.out.println("The simulation failed to start");
        // }
        System.out.println("Java: Hello Python");
      } catch (IOException e) {
        e.printStackTrace();
        System.out.println("Failed");
      }

    }
      periodicTimer.start();

    Pathfinding.setPathfinder(new LocalADStar());

    Logger.recordMetadata("ProjectName", "MyProject"); // Set a metadata value

    if (isReal()) {
      Logger.addDataReceiver(new NT4Publisher());
      Logger.addDataReceiver(new WPILOGWriter("/home/lvuser/logs/ak"));
    } else {
      Logger.addDataReceiver(new NT4Publisher());
    }

    Logger.start();

                if (Utils.isSimulation()) {
              //setUseTiming(false);
            DRIVETRAIN_SUBSYSTEM.startSimThread();
        } 

    configureDriveControllerBindings();
    // configureTuningControllerBindings();
    configureOperatorControllerBindings();
    configureMechanismDefaultCommands();

    //configureTurretPID();
    //configureTurret();
  }

  public void configureTuningControllerBindings() {
    DRIVETRAIN_SUBSYSTEM.setDefaultCommand(new DrivetrainDefaultCommand());

    DRIVER_CONTROLLER.start().and(DRIVER_CONTROLLER.back())
        .onTrue(new InstantCommand(() -> DRIVETRAIN_SUBSYSTEM.zeroGyroscope()));

    DRIVER_CONTROLLER.rightTrigger()
        .whileTrue(new InstantCommand(() -> CUT_POWER = true)).whileFalse(new InstantCommand(() -> CUT_POWER = false));

    DRIVER_CONTROLLER.povUp().onTrue(new DriveTwoInchesRobotRelativeCommand('F'));
    DRIVER_CONTROLLER.povDown().onTrue(new DriveTwoInchesRobotRelativeCommand('B'));
    DRIVER_CONTROLLER.povLeft().onTrue(new DriveTwoInchesRobotRelativeCommand('L'));
    DRIVER_CONTROLLER.povRight().onTrue(new DriveTwoInchesRobotRelativeCommand('R'));

    // DRIVER_CONTROLLER.leftTrigger().whileTrue(new
    // TuningRevThenIndexToShootCommand());
    DRIVER_CONTROLLER.a().whileTrue(new HoodGoToPositionCommand(() -> HoodConstants.POSITION_TUNING.getAsDouble()));
    ADJUSTABLE_HOOD_SUBSYSTEM.setDefaultCommand(new HoodDefaultCommand());
    // DRIVER_CONTROLLER.a().whileTrue(new HoodGoToPositionCommand(() ->
    // HoodConstants.POSITION_TUNING.getAsDouble()));
    // DRIVER_CONTROLLER.leftTrigger().whileTrue(new
    // TuningRevThenIndexToShootCommand());
    // ADJUSTABLE_HOOD_SUBSYSTEM.setDefaultCommand(new HoodDefaultCommand());
  }

  public void configureTurretPID() {
    DRIVER_CONTROLLER.x().whileTrue(new TurretGoToAngleCommand(0));
    DRIVER_CONTROLLER.y().whileTrue(new TurretGoToAngleCommand(180));
    DRIVER_CONTROLLER.a().whileTrue(new TurretGoToAngleCommand(90));

    // Manual control of turret
    DRIVER_CONTROLLER.rightTrigger()
        .and(() -> Math.abs(DRIVER_CONTROLLER.getLeftX()) > .1)
        .whileTrue(new TurretManualCommand(() -> DRIVER_CONTROLLER.getLeftX() / 5));
  }

  @Override
  public void robotInit() {

    // Intake extended trigger
    new Trigger(() -> isIntaking)
        .whileTrue(new IntakeForwardCommand());

    // Override intake limits
    new Trigger(() -> TELEOP_DASHBOARD_SUBSYSTEM.getIntakeLimitOverride())
        .onTrue(new InstantCommand(() -> INTAKE_PIVOT_SUBSYSTEM.suspendLimits()))
        .onFalse(new InstantCommand(() -> INTAKE_PIVOT_SUBSYSTEM.restoreLimits()));

    // Override hood limits
    new Trigger(() -> TELEOP_DASHBOARD_SUBSYSTEM.getHoodLimitOverride())
        .onTrue(new InstantCommand(() -> ADJUSTABLE_HOOD_SUBSYSTEM.suspendLimits()))
        .onFalse(new InstantCommand(() -> ADJUSTABLE_HOOD_SUBSYSTEM.restoreLimits()));

    // Override turret limits
    new Trigger(() -> TELEOP_DASHBOARD_SUBSYSTEM.getTurretLimitOverride())
        .onTrue(new InstantCommand(() -> TURRET_SUBSYSTEM.suspendLimits()))
        .onFalse(new InstantCommand(() -> TURRET_SUBSYSTEM.restoreLimits()));

    new Trigger(() -> GameStates.shouldRumble())
        .onTrue(new InstantCommand(() -> DRIVER_CONTROLLER.setRumble(RumbleType.kBothRumble, .2)))
        .onFalse(new InstantCommand(() -> DRIVER_CONTROLLER.setRumble(RumbleType.kBothRumble, 0)));

    new Trigger(() -> GameStates.shouldRumble())
        .onTrue(new InstantCommand(() -> OPERATOR_CONTROLLER.setRumble(RumbleType.kBothRumble, .2)))
        .onFalse(new InstantCommand(() -> OPERATOR_CONTROLLER.setRumble(RumbleType.kBothRumble, 0)));

    // new Trigger(() -> TELEOP_DASHBOARD_SUBSYSTEM.getAutoScore() && canScore())
    // .whileTrue(new IndexerFeedCommand());
  }

  private boolean canScore() {
    return canShootRotationCheck() && GameStates.hubActive()
        && ADJUSTABLE_HOOD_SUBSYSTEM.isHoodAtTargetExtentionAccordingToTreeMap() && canShootSpeed();
  }

  private boolean canShootSpeed() {
    boolean accelX = Math.abs(ACCELEROMETER.getX() * 9.8) < Constants.ACCEL_LIMIT;
    boolean accelY = Math.abs(ACCELEROMETER.getY() * 9.8) < Constants.ACCEL_LIMIT;

    boolean velX = Math.abs(DRIVETRAIN_SUBSYSTEM.getSpeeds().vxMetersPerSecond) < Constants.VEL_LIMIT;
    boolean velY = Math.abs(DRIVETRAIN_SUBSYSTEM.getSpeeds().vxMetersPerSecond) < Constants.VEL_LIMIT;

    return accelX && accelY && velX && velY;
  }

  private void configureDriveControllerBindings() {
    DRIVETRAIN_SUBSYSTEM.setDefaultCommand(new DrivetrainDefaultCommand());
    DRIVER_CONTROLLER.start().and(DRIVER_CONTROLLER.back())
        .onTrue(new InstantCommand(() -> DRIVETRAIN_SUBSYSTEM.zeroGyroscope()));

    DRIVER_CONTROLLER.rightTrigger()
        .whileTrue(new InstantCommand(() -> CUT_POWER = true)).whileFalse(new InstantCommand(() -> CUT_POWER = false));

    DRIVER_CONTROLLER.povUp().onTrue(new DriveTwoInchesRobotRelativeCommand('F'));
    DRIVER_CONTROLLER.povDown().onTrue(new DriveTwoInchesRobotRelativeCommand('B'));
    DRIVER_CONTROLLER.povLeft().onTrue(new DriveTwoInchesRobotRelativeCommand('L'));
    DRIVER_CONTROLLER.povRight().onTrue(new DriveTwoInchesRobotRelativeCommand('R'));

    DRIVER_CONTROLLER.leftBumper().onTrue(new InstantCommand(() -> changeIsIntaking()));

    // Intake extension buttons
    DRIVER_CONTROLLER.x().whileTrue(new IntakeExtendPivotCommand());
    DRIVER_CONTROLLER.y().whileTrue(new IntakeRetractPivotCommand());

    // Reverse buttons
    DRIVER_CONTROLLER.a().whileTrue(new IntakeReverseCommand());
    DRIVER_CONTROLLER.b().whileTrue(new IndexerEjectCommand());

    DRIVER_CONTROLLER.leftTrigger()
        .whileTrue((new IntakeAgitateOnlyCommand()).alongWith(new IntakeRollerAgitateCommand()));

    DRIVER_CONTROLLER.rightBumper().whileTrue(new InstantCommand(() -> CUT_SHOOT_POWER = true))
        .whileFalse(new InstantCommand(() -> CUT_SHOOT_POWER = false));
  }

  private void configureOperatorControllerBindings() {

    // OPERATOR_CONTROLLER.start().and(OPERATOR_CONTROLLER.back())
    // .onTrue(new InstantCommand(() -> INTAKE_PIVOT_SUBSYSTEM.resetPosition()));

    // Manual Control of intake pivot
    OPERATOR_CONTROLLER.leftTrigger()
        .and(() -> Math.abs(OPERATOR_CONTROLLER.getLeftY()) > .1)
        .whileTrue(new IntakePivotManualCommand(() -> OPERATOR_CONTROLLER.getLeftY() / -2));

    // Manual control of hood
    OPERATOR_CONTROLLER.leftTrigger()
        .and(() -> Math.abs(OPERATOR_CONTROLLER.getRightY()) > .1)
        .whileTrue(new HoodManualCommand(() -> -OPERATOR_CONTROLLER.getRightY() / 10));

    // Manual control of hood faster
    OPERATOR_CONTROLLER.leftTrigger()
        .and(() -> Math.abs(OPERATOR_CONTROLLER.getRightY()) > .1).and(OPERATOR_CONTROLLER.rightBumper())
        .whileTrue(new HoodManualCommand(() -> -OPERATOR_CONTROLLER.getRightY() / 2));

    // Manual control of turret
    OPERATOR_CONTROLLER.rightTrigger()
        .and(() -> Math.abs(OPERATOR_CONTROLLER.getLeftX()) > .1)
        .whileTrue(new TurretManualCommand(() -> OPERATOR_CONTROLLER.getLeftX() / 5));

    // Manual control of intake
    OPERATOR_CONTROLLER.rightTrigger()
        .and(() -> Math.abs(OPERATOR_CONTROLLER.getRightY()) > .1)
        .whileTrue(new IntakeRollerManualCommand(() -> OPERATOR_CONTROLLER.getRightY()));

    OPERATOR_CONTROLLER.y().whileTrue(new IndexerEjectCommand());

    OPERATOR_CONTROLLER.a().whileTrue(new TurretGoToAngleCommand(-180));

    OPERATOR_CONTROLLER.x().and(() -> TELEOP_DASHBOARD_SUBSYSTEM.getBackupShoot())
        .whileTrue(new TurretOverrideCommand());

    // Hood go to manual controls
    OPERATOR_CONTROLLER.b().and(() -> TELEOP_DASHBOARD_SUBSYSTEM.getHoodOverride())
        .whileTrue(new HoodGoToPositionCommand(() -> TELEOP_DASHBOARD_SUBSYSTEM.getHoodPosition()));

    // Hood go to shooter
    OPERATOR_CONTROLLER.rightBumper().and(() -> TELEOP_DASHBOARD_SUBSYSTEM.getShootOverride())
        .whileTrue((new ShooterRunAtSpeedCommand(() -> TELEOP_DASHBOARD_SUBSYSTEM.getShootSpeed())));

    OPERATOR_CONTROLLER.leftBumper().and(() -> canShootRotationCheck())
        .whileTrue((new IndexerFeedCommand()));

    OPERATOR_CONTROLLER.povLeft().onTrue(new InstantCommand(() -> shootIncrement(-.25)));
    OPERATOR_CONTROLLER.povRight().onTrue(new InstantCommand(() -> shootIncrement(.25)));

    OPERATOR_CONTROLLER.povUp().onTrue(new InstantCommand(() -> hoodIncrement(.05)));
    OPERATOR_CONTROLLER.povDown().onTrue(new InstantCommand(() -> hoodIncrement(-.05)));

    OPERATOR_CONTROLLER.start().onTrue(new InstantCommand(() -> turretIncrement(1)));
    OPERATOR_CONTROLLER.back().onTrue(new InstantCommand(() -> turretIncrement(-1)));
  }

  private void shootIncrement(double num) {
    SHOOT_OFFSET += num;
    SHOOT_OFFSET = Math.round(SHOOT_OFFSET * 100.0) / 100.0;
  }

  private void turretIncrement(double num) {
    TURRET_OFFSET += num;
    TURRET_OFFSET = Math.round(SHOOT_OFFSET * 100.0) / 100.0;
  }

  private void hoodIncrement(double num) {
    HOOD_OFFSET += num;
    HOOD_OFFSET = Math.round(HOOD_OFFSET * 100.0) / 100.0;
  }

  private boolean canShootRotationCheck() {
    double joystick = DRIVER_CONTROLLER.getRightX();

    
    if (Robot.TELEOP_DASHBOARD_SUBSYSTEM.getBrownoutDrive()) {
      joystick *= Constants.BROWNOUT_DRIVE;
    } else if (Robot.CUT_POWER) {
      joystick *= Constants.CUT_POWER;
    } else if (Robot.CUT_SHOOT_POWER) {
      joystick *= Constants.CUT_SHOOT_POWER;
    }

    if (TELEOP_DASHBOARD_SUBSYSTEM.turnOn() == false)
      return true;

    return Math.abs(joystick) < Constants.ROTATION_CAP && Robot.TURRET_SUBSYSTEM.atSetpoint();
  }

  private void configureMechanismDefaultCommands() {
    TURRET_SUBSYSTEM.setDefaultCommand(new TurretHubTrackingCommand());
    INTAKE_PIVOT_SUBSYSTEM.setDefaultCommand(new IntakePivotDefaultCommand());
    ADJUSTABLE_HOOD_SUBSYSTEM.setDefaultCommand(new HoodGoToTreeMapPositionCommand());
    SHOOTER_SUBSYSTEM.setDefaultCommand(new ShooterDefaultCommand());
  }

  private void changeIsIntaking() {
    isIntaking = !isIntaking;
  }

  // Needs to be called each loop
  private void setDriverStationData() {
    allianceColor = DriverStation.getAlliance().orElseGet(() -> Alliance.Blue);
  }

  @Override
  public void robotPeriodic() {
    setDriverStationData();
    FIELD_ZONES.fieldZonesPeriodic();
    NETWORK_TABLES.logWithAK();

    CommandScheduler.getInstance().run();

    Logger.recordOutput("Drive/ModuleTargets", DRIVETRAIN_SUBSYSTEM.getState().ModuleTargets);
Logger.recordOutput("Drive/ModuleStates", DRIVETRAIN_SUBSYSTEM.getState().ModuleStates);
  }

  @Override
  public void autonomousInit() {
    INTAKE_PIVOT_SUBSYSTEM.zeroMotor();
    autoCommand = getAutonomousCommand();
    if (autoCommand != null) {
      CommandScheduler.getInstance().schedule(autoCommand);
    }
  }

  public Command getAutonomousCommand() {
    //return AUTO_CHOOSER_REACT_SUBSYSTEM.GetAutoCommand();
    // return new InstantCommand(() -> System.out.println("Hello"));
    return AutoBuilder.buildAuto("Left-2-Cycle-Middle");
  }

  @Override
  public void autonomousPeriodic() {
  }

  @Override
  public void teleopInit() {
    if (autoCommand != null) {
      autoCommand.cancel();
    }
  }

  @Override
  public void teleopPeriodic() {
    GameStates.checkState();
    GameStates.updateCurrentState();
    setDriverStationData();
  }

  @Override
  public void disabledInit() {
  }

  @Override
  public void disabledPeriodic() {
  }

  @Override
  public void testInit() {
    TestOrchestrator.runTests();
  }

  @Override
  public void testPeriodic() {
  }

  @Override
  public void simulationInit() {
    PhotonCamera.setVersionCheckEnabled(false);
  }

  @Override
  public void simulationPeriodic() {
        lastLoopTime = periodicTimer.get();
    periodicTimer.restart();
    MechanismSim.periodic();
    MotorSimTalonFX.updateBattery();
    timesRun++; 
  }


}
