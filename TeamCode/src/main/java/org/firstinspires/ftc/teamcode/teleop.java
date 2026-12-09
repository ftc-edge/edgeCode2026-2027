package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;
import com.qualcomm.hardware.lynx.LynxModule;
import org.firstinspires.ftc.robotcore.external.navigation.Position;


import java.util.List;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

@TeleOp
public class teleop extends OpMode {
    public final static boolean traditionalMove = true;
    public final static float turretRangeDeg = 355f;
    public static float StartX = 0;
    public static float StartY = 120;
    public static float StartHead = 180;
    public static float[] leftGoalPos = new float[]{-30, 30};
    public static float[] rightGoalPos = new float[]{30, 30};
    public static float[] targetGoalPos;

    //Virtual Goal components; tuning necessary
    static final double shotLatency = 0.05;
    static final double flightTimeBase = 0.20;
    static final double flightTimePerCM = 0.0039;
    static final int iterations = 3;
    double virtualGoalDist;

    float intakeFactor = 1f;
    float isIntaking = 1;
    float reverseFactor = 1;
    String warningString = "";
    DcMotor intake;
    DcMotorEx flywheel;
    DcMotor FRmotor;
    DcMotor FLmotor;
    DcMotor BRmotor;
    DcMotor BLmotor;
    DcMotor kick;

    Servo gate;
    Servo turret;
    Servo inverseTurret;
    Servo flower;
    Servo inverseFlower;


    float targetSpeed = 0.5f;
    final float targetIncrement = 0.005f;
    ElapsedTime openTimer = new ElapsedTime();
    final float maxOpenTime = 5f;

    Gamepad prevGamepad1 = new Gamepad();

    GoBildaPinpointDriver imu;

    Limelight3A limelight;

    List<LynxModule> hubModules;
    ElapsedTime calibrationTimer = new ElapsedTime();
    ElapsedTime limelightCorrectionTimer = new ElapsedTime();
    final double limelightCorrectionInterval = 0.5;
    final double limelightOffsetX = 0; // field frame offset, cm
    final double limelightOffsetY = 0;
    boolean startPoseApplied = false;
    Pose2D startPose;

    @Override
    public void init() {
        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setDirection(DcMotorSimple.Direction.REVERSE );

        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);

        FRmotor = hardwareMap.get(DcMotor.class, "FRmotor");
        FRmotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        FRmotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        FRmotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        FRmotor.setDirection(DcMotorSimple.Direction.FORWARD);


        FLmotor = hardwareMap.get(DcMotor.class, "FLmotor");
        FLmotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        FLmotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        FLmotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        FLmotor.setDirection(DcMotorSimple.Direction.REVERSE);

        BRmotor = hardwareMap.get(DcMotor.class, "BRmotor");
        BRmotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        BRmotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        BRmotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BRmotor.setDirection(DcMotorSimple.Direction.FORWARD);

        BLmotor = hardwareMap.get(DcMotor.class, "BLmotor");
        BLmotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        BLmotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        BLmotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BLmotor.setDirection(DcMotorSimple.Direction.REVERSE);

        kick = hardwareMap.get(DcMotor.class, "kick");
        kick.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        kick.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        kick.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        kick.setDirection(DcMotorSimple.Direction.FORWARD);

        //gate = hardwareMap.get(Servo.class, "gate");

        turret = hardwareMap.get(Servo.class, "turret");

        inverseTurret = hardwareMap.get(Servo.class, "inverseTurret");

        flower = hardwareMap.get(Servo.class, "flower");
        inverseFlower = hardwareMap.get(Servo.class, "inverseFlower");

        imu = hardwareMap.get(GoBildaPinpointDriver.class, "imu");
        imu.setOffsets(7, -16, DistanceUnit.CM);
        imu.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        imu.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.REVERSED);


        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();

        startPose = new Pose2D(DistanceUnit.CM, StartX, StartY, AngleUnit.DEGREES, StartHead);
        //imu.setPosition(startPose);
        calibrationTimer.reset();

        targetGoalPos = rightGoalPos;

        //gate.setPosition(0);
        turret.setPosition(0.5);
        inverseTurret.setPosition(0.5);

        hubModules = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hubModule : hubModules) {
            hubModule.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }
    }

    @Override
    public void init_loop() {
        imu.update();
        boolean deviceReady = imu.getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY;
        if (deviceReady && !startPoseApplied) {
            imu.setPosition(startPose);
            imu.update();
            startPoseApplied = Math.abs(imu.getPosX(DistanceUnit.CM) - StartX) < 1
                    && Math.abs(imu.getPosY(DistanceUnit.CM) - StartY) < 1;
        }
        telemetry.addData("Device status", imu.getDeviceStatus());
        telemetry.addData("Start pose applied", startPoseApplied);
        telemetry.addData("RobotX", imu.getPosX(DistanceUnit.CM));
        telemetry.addData("RobotY", imu.getPosY(DistanceUnit.CM));
        telemetry.update();
    }

    @Override
    public void loop() {
//        if(!startPoseApplied && calibrationTimer.seconds() > 0.5){
//            imu.setPosition(startPose);
//            startPoseApplied = true;
//        }
        for (LynxModule hubModule : hubModules) {
            hubModule.clearBulkCache();
        } //clears out unnecessary bulk in update, makes loops faster and more responsive
        imu.update();
        toggleCheck();
        intake.setPower(intakeFactor * isIntaking * reverseFactor);
        move();
        //limelightOdometry();
        turretSpin();
        servoTest();
        manualFlywheel();

        if(kick.getPower() >= 0.5){
                warningString +=
                "///    KICK IS ON    ///\n" +
                "=========================";
            if(openTimer.seconds() > maxOpenTime){
                openTimer.reset();
                kick.setPower(0);
            }
        }

        else if(kick.getPower() <= 0.1) warningString +=
                "|||   KICK IS OFF  |||\n" +
                "=========================";
        telemetry.addLine(warningString);
        telemetry.addLine(String.valueOf(flywheel.getPower()));

        telemetry.addLine("RobotX: " + imu.getPosX(DistanceUnit.CM) + ", RobotY: " + imu.getPosY(DistanceUnit.CM));
        telemetry.addLine("TargetX: " + targetGoalPos[0] + "TargetY: " + targetGoalPos[1]);
        telemetry.update();

        prevGamepad1.copy(gamepad1);
    }

    private void toggleCheck(){
        if(gamepad1.left_bumper && !prevGamepad1.left_bumper) {
            if(isIntaking == 0) isIntaking = 1;
            else{
                isIntaking = 0;
            }
        }
        if(gamepad1.right_bumper && !prevGamepad1.right_bumper){
            reverseFactor *= -1;
        }

        if(isIntaking == 1 && reverseFactor == 1) warningString =
                "=========================\n" +
                ">>> INTAKE IS FORWARD >>>\n" +
                "=========================";
        else if(isIntaking == 1 && reverseFactor == -1) warningString =
                "=========================\n" +
                "<<< INTAKE IS REVERSE <<<\n" +
                "=========================";
        else warningString =
                "=========================\n" +
                "||| INTAKE IS STOPPED |||\n" +
                "=========================";
    }

    void manualFlywheel(){
        targetSpeed += targetIncrement * gamepad1.right_trigger;
        targetSpeed -= targetIncrement * gamepad1.left_trigger;
        if(targetSpeed > 1) targetSpeed = 1;
        if(targetSpeed < 0) targetSpeed = 0;
        flywheel.setPower(targetSpeed);

        if(gamepad1.a){
            kick.setPower(1);
            openTimer.reset();
        }
        if(gamepad1.b){
            kick.setPower(0);
        }
    }

    void move(){
        double forward = 0;
        double strafe = 0;
        if(traditionalMove){
            forward = gamepad1.left_stick_x;
            strafe = -gamepad1.left_stick_y;
        }else{
            //field based driving, heading is independent of robot motion
            double headingRadians = imu.getHeading(AngleUnit.RADIANS);
            double fieldForward = gamepad1.left_stick_x;
            double fieldStrafe = -gamepad1.left_stick_y;

            forward = fieldForward * Math.cos(headingRadians) - fieldStrafe * Math.sin(headingRadians);
            strafe = fieldForward * Math.sin(headingRadians) + fieldStrafe * Math.cos(headingRadians);
        }
        double turn = gamepad1.right_stick_x;
        double denominator = Math.max((Math.abs(forward) + Math.abs(strafe) + Math.abs(turn)), 1.0f);
        FLmotor.setPower((forward + strafe + turn)/denominator);
        FRmotor.setPower((forward - strafe - turn)/denominator);
        BLmotor.setPower((forward - strafe + turn)/denominator);
        BRmotor.setPower((forward + strafe - turn)/denominator);

    }

    void turretSpin(){
        if(gamepad1.dpad_left) {
            targetGoalPos = leftGoalPos;
        }else if(gamepad1.dpad_right){
            targetGoalPos = rightGoalPos;
        }

        double robotX = imu.getPosY(DistanceUnit.CM);
        double robotY = imu.getPosX(DistanceUnit.CM);
        double robotVelocityX = imu.getVelY(DistanceUnit.CM);
        double robotVelocityY = imu.getVelX(DistanceUnit.CM);

        double goalX = targetGoalPos[0];
        double goalY = targetGoalPos[1];

        double virtualGoalX = goalX;
        double virtualGoalY = goalY;


        for (int i = 0; i < iterations; i++) {
            double distanceToVirtualGoal = Math.hypot(virtualGoalX - robotX, virtualGoalY - robotY);
            double flightTime = getFlightTime(distanceToVirtualGoal) + shotLatency;
            virtualGoalX = goalX - robotVelocityX * flightTime;
            virtualGoalY = goalY - robotVelocityY * flightTime;
        }
        //essentially average out a virtual goal position. more iterations is slower but obviously more accurate. can tune if we decide to.
        virtualGoalDist = Math.hypot(virtualGoalX - robotX, virtualGoalY - robotY);

        telemetry.addLine("VirtualX: " + virtualGoalX + ", VirtualY: " + virtualGoalY);

        double fieldAngle = Math.toDegrees(Math.atan2(virtualGoalY - robotY, virtualGoalX - robotX));
        double targetAngle = AngleUnit.normalizeDegrees(fieldAngle - imu.getHeading(AngleUnit.DEGREES));

        turret.setPosition(1-Range.clip(0.5 + targetAngle / turretRangeDeg, 0, 1));
        inverseTurret.setPosition(turret.getPosition());
    }

    double getFlightTime(double distanceCM) {
        return flightTimeBase + flightTimePerCM * distanceCM;
    }

    void limelightOdometry() {
        if (limelightCorrectionTimer.seconds() < limelightCorrectionInterval) return;
        LLResult result = limelight.getLatestResult();
        if (result != null && result.isValid() && result.getStaleness() < 50) {
            Position limelightPosition = result.getBotpose().getPosition().toUnit(DistanceUnit.CM);
            imu.setPosition(new Pose2D(DistanceUnit.CM,
                    limelightPosition.x + limelightOffsetX,
                    limelightPosition.y + limelightOffsetY,
                    AngleUnit.DEGREES, imu.getHeading(AngleUnit.DEGREES)));
            limelightCorrectionTimer.reset();
        }
    }

    public void servoTest(){
        if(gamepad1.dpad_right){
            flower.setPosition(1);
            inverseFlower.setPosition(0);
        }
        if(gamepad1.dpad_left){
            turret.setPosition(1);
            inverseTurret.setPosition(1);
        }
    }

    @Override
    public void stop(){
        limelight.stop();
    }
}
