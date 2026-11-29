package org.firstinspires.ftc.teamcode;

import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.DegreesPerSecond;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.DegreesPerSecondPerSecond;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.FieldTilesPerSecond;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.FieldTilesPerSecondPerSecond;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.InchesPerSecond;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.Seconds;

import au.edu.sa.mbhs.studentrobotics.bunyipslib.BunyipsOpMode;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.RobotConfig;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.external.control.pid.PIDFController;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Measure;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Time;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.hardware.IMUEx;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.hardware.Motor;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.hardware.ServoEx;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.localization.PinpointLocalizer;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.roadrunner.parameters.DriveModel;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.roadrunner.parameters.MecanumGains;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.roadrunner.parameters.MotionProfile;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.subsystems.Actuator;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.subsystems.Switch;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.subsystems.drive.MecanumDrive;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.tasks.groups.ParallelTaskGroup;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.tasks.groups.SequentialTaskGroup;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;

public class ApartmentBot extends RobotConfig {
    public static class Hardware {
        /**
         * Control 0: frontLeft
         */
        public DcMotor fl;

        /**
         * Control 3: frontRight
         */
        public DcMotor fr;

        /**
         * Control 2: backLeft
         */
        public DcMotor bl;

        /**
         * Control 1: backRight
         */
        public DcMotor br;


        /**
         * Expansion 0: intake
         */
        public DcMotor intake;

        /**
         * Expansion 3: output
         */
        public Motor output;


        /**
         * Control 5: preventer
         */
        public ServoEx preventer;
//        /**
//         * ???: depol
//         */
//        public CRServo depollinator;


        /**
         * Internally connected
         */
        public IMUEx imu;


        /**
         * Expansion 0: pinpoint
         */
        public GoBildaPinpointDriver pinpoint;
    }

    /**
     * 4-Wheels MecanumDrive
     */
    public MecanumDrive drive;

    /**
     * Intake Actuator
     */
    public Actuator intake;

    /**
     * Output Actuator
     */
    public Actuator output;

    /**
     * Preventer Switch
     */
    public Switch preventer;

//    /**
//     * Depollinator Actuator
//     */
//    public Actuator depollinator;

    public double kP = 1;
    public double kI = 0;
    public double kD = 0;
    public double kF = 0.98;

    public double outputPower = 0.7;
    public Measure<Time> outputChargeTime = Seconds.of(3);

    public final Hardware hw = new Hardware();

    /**
     * SequentialTaskGroup that launches the collected pollen.
     */
    public SequentialTaskGroup launch;

    /**
     * Variation on the launch SequentialTaskGroup that skips closing the preventer at the beginning,
     * charging the flywheel,
     * and closing the preventer at the end.
     * All these actions must be done outside of this SequentialTaskGroup for it to be used.
     */
    public SequentialTaskGroup quickLaunch;

    /**
     * ParallelTaskGroup that ejects all collected field elements out the intake.
     */
    public ParallelTaskGroup eject;

    public final double width = 15;
    public final double length = 16;
    /**
     * Distance between the centre of the robot and its corners.
     */
    public final double diagonal = 0.5 * Math.sqrt(Math.pow(width, 2) + Math.pow(length, 2));

    @Override
    protected void onRuntime() {
        hw.fl = getHardware("frontLeft", DcMotorEx.class, (d) -> {
            d.setDirection(DcMotor.Direction.REVERSE);
            d.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        });
        hw.fr = getHardware("frontRight", DcMotorEx.class, (d) -> {
            d.setDirection(DcMotor.Direction.FORWARD);
            d.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        });
        hw.bl = getHardware("backLeft", DcMotorEx.class, (d) -> {
            d.setDirection(DcMotor.Direction.REVERSE);
            d.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        });
        hw.br = getHardware("backRight", DcMotorEx.class, (d) -> {
            d.setDirection(DcMotor.Direction.FORWARD);
            d.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        });

        hw.intake = getHardware("intake", DcMotorEx.class, (d) -> {
            d.setDirection(DcMotor.Direction.REVERSE);
            d.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        });
        hw.output = getHardware("output", Motor.class, (d) -> {
            d.setDirection(DcMotor.Direction.FORWARD);
            d.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            d.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

            PIDFController pidf = new PIDFController(kP, kI, kD, kF);
            d.setRunUsingEncoderController(1, 2100, pidf); // theoretically 2707 tps w/ no load

            BunyipsOpMode.ifRunning(o -> o.onActiveLoop(() -> {
                pidf.setCoefficients(kP, kI, kD, kF);

                o.telemetry.addData("currentVelocity", d.getVelocity());
                o.telemetry.addData("targetVelocity", pidf.getSetpoint());
            }));
        });

        hw.preventer = getHardware("preventer", ServoEx.class, (d) -> {
            d.setDirection(Servo.Direction.REVERSE);
            d.scaleRange(0, 1);
            d.setEndToEndTime(Seconds.of(0.8));
        });

//        hw.depollinator = getHardware("depol", CRServo.class, (d) -> {
//            d.setDirection(DcMotorSimple.Direction.FORWARD);
//        });

        hw.imu = getHardware("imu", IMUEx.class, (d) ->
                d.lazyInitialize(new IMU.Parameters(new RevHubOrientationOnRobot(
                        RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
                        RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
                ))));

        hw.pinpoint = getHardware("pinpoint", GoBildaPinpointDriver.class);

        //TODO: Fix whatever is making it turn slightly while driving straight and retune

        //For tuning, what needs to be done is:
        // ForwardPushTest (setInPerTick)
        // ForwardRampLogger (setKs, setKv)
        // LateralRampLogger (setLateralInPerTick)
        // AngularRampLogger (setTrackWidthTicks and setParYTicks, setPerpXTicks)
        // LocalizationTest
        // ManualFeedforwardTuner (tune kS, kV. setKa)
        // ManualFeedbackTuner (setAxialGain, setLateralGain, setHeadingGain)
        // OPTIONAL: Adjust constraints using LocalizationTest
        DriveModel driveModel = new DriveModel.Builder()
                .setInPerTick((142-length)/64089) //0.001966016
                .setLateralInPerTick(1)
                .setTrackWidthTicks(1)
                .build();
        MotionProfile motionProfile = new MotionProfile.Builder()
                .setKv(0.00032420949555215107)
                .setKs(1.8241831742619636)
                .setKa(1)
//                .setMaxWheelVel(FieldTilesPerSecond.of(1))
//                .setMinProfileAccel(FieldTilesPerSecondPerSecond.of(1))
//                .setMaxProfileAccel(FieldTilesPerSecondPerSecond.of(1))
//                .setMaxAngVel(DegreesPerSecond.of(1))
//                .setMaxAngAccel(DegreesPerSecondPerSecond.of(1))
                .build();
        MecanumGains mecanumGains = new MecanumGains.Builder()
                .setAxialGain(3.5)
                .setLateralGain(3.5)
                .setHeadingGain(2)
                .build();
        PinpointLocalizer.Params localiserParams = new PinpointLocalizer.Params.Builder()
                .setParYTicks(1)
                .setPerpXTicks(1)
                .setInitialParDirection(GoBildaPinpointDriver.EncoderDirection.FORWARD)
                .setInitialPerpDirection(GoBildaPinpointDriver.EncoderDirection.FORWARD)
                .build();

        drive = new MecanumDrive(driveModel, motionProfile, mecanumGains, hw.fl, hw.bl, hw.br, hw.fr, IMUEx.none(), hardwareMap.voltageSensor)
                .withLocalizer(new PinpointLocalizer(driveModel, localiserParams, hw.pinpoint))
                .withName("drive");

        intake = new Actuator(hw.intake)
                .withName("intakeSub");

        output = new Actuator(hw.output)
                .withName("outputSub");

        //TODO: test if this still works after reversing hw.preventer rather than adding bounds here
        preventer = new Switch(hw.preventer)
                .withName("preventerSub");

//        depollinator = new Actuator(hw.depollinator)
//                .withName("depollinatorSub");

        launch = new SequentialTaskGroup(
                preventer.tasks.close(),
                output.tasks.runFor(outputChargeTime, outputPower),
                output.tasks.control(() -> outputPower).until(preventer.tasks.open()),
                output.tasks.runFor(Seconds.of(1.5), outputPower).with(intake.tasks.runFor(Seconds.of(1.5), 1)),
                preventer.tasks.close()
        );

        quickLaunch = new SequentialTaskGroup(
                output.tasks.control(() -> outputPower).until(preventer.tasks.open()),
                output.tasks.runFor(Seconds.of(1.5), outputPower).with(intake.tasks.runFor(Seconds.of(1.5), 1))
        );

        eject = new ParallelTaskGroup(
                intake.tasks.runFor(Seconds.of(2), -1)
        );
    }
}
