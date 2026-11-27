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

import java.util.List;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

@TeleOp
public class teleop extends OpMode {
    public final static boolean traditionalMove = false;
    public final static float turretRangeDeg = 355f;
    public static float StartX;
    public static float StartY;
    public static float StartHead;
    public static float[] leftGoalPos = new float[]{0, 0};
    public static float[] rightGoalPos = new float[]{0, 0};
    public static float[] targetGoalPos;

    //Virtual Goal components; tuning necessary
    static final double shotLatency = 0.05;
    static final double flightTimeBase = 0.20;
    static final double flightTimePerInch = 0.010;
    static final int iterations = 3;
    double virtualGoalDist;

    float isIntaking = 1;
    float reverseFactor = 1;
    String warningString = "";
    DcMotor intake;
    DcMotorEx flywheel;
    DcMotor FRmotor;
    DcMotor FLmotor;
    DcMotor BRmotor;
    DcMotor BLmotor;

    Servo gate;
    Servo turret;

    float targetSpeed = 1f;
    final float targetIncrement = 0.005f;
    ElapsedTime openTimer = new ElapsedTime();
    final float maxOpenTime = 1f;

    Gamepad prevGamepad1 = new Gamepad();

    GoBildaPinpointDriver imu;

    Limelight3A limelight;

    List<LynxModule> hubModules;

    @Override
    public void init() {
        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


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

        gate = hardwareMap.get(Servo.class, "gate");

        turret = hardwareMap.get(Servo.class, "turret");

        imu = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.start();

        Pose2D startPose = new Pose2D(DistanceUnit.INCH, StartX, StartY, AngleUnit.DEGREES, StartHead);
        imu.setPosition(startPose);

        targetGoalPos = rightGoalPos;

        gate.setPosition(0);
        turret.setPosition(0.5);

        hubModules = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hubModule : hubModules) {
            hubModule.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }
    }

    @Override
    public void loop() {

        for (LynxModule hubModule : hubModules) {
            hubModule.clearBulkCache();
        } //clears out unnecessary bulk in update, makes loops faster and more responsive

        toggleCheck();
            intake.setPower(isIntaking * reverseFactor);
        move();
        limelightOdometry();
        imu.update();
        turretSpin();
        manualFlywheel();

        if(gate.getPosition() >= 0.9){
                warningString +=
                "///    GATE IS OPEN    ///\n" +
                "=========================";
            if(openTimer.seconds() > maxOpenTime){
                openTimer.reset();
                gate.setPosition(0);
            }
        }

        else if(gate.getPosition() <= 0.1) warningString +=
                "|||   GATE IS CLOSED  |||\n" +
                "=========================";
        telemetry.addLine(warningString);
        telemetry.addLine(String.valueOf(flywheel.getPower()));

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
            gate.setPosition(1);
            openTimer.reset();
        }
        if(gamepad1.b){
            gate.setPosition(0);
        }
    }

    void move(){
        double forward = 0;
        double strafe = 0;
        if(traditionalMove){
            forward = -gamepad1.left_stick_y;
            strafe = gamepad1.left_stick_x;
        }else{
            //field based driving, heading is independent of robot motion
            double headingRadians = imu.getHeading(AngleUnit.RADIANS);
            double fieldForward = -gamepad1.left_stick_y;
            double fieldStrafe = gamepad1.left_stick_x;

            forward = fieldForward * Math.cos(headingRadians) + fieldStrafe * Math.sin(headingRadians);
            strafe = -fieldForward * Math.sin(headingRadians) + fieldStrafe * Math.cos(headingRadians);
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

        double xDif = targetGoalPos[0] - imu.getPosX(DistanceUnit.INCH);
        double yDif = targetGoalPos[1] - imu.getPosY(DistanceUnit.INCH);

        double robotX = imu.getPosX(DistanceUnit.INCH);
        double robotY = imu.getPosY(DistanceUnit.INCH);
        double robotVelocityX = imu.getVelX(DistanceUnit.INCH);
        double robotVelocityY = imu.getVelY(DistanceUnit.INCH);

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

        double fieldAngle = Math.toDegrees(Math.atan2(virtualGoalY - robotY, virtualGoalX - robotX));
        double targetAngle = AngleUnit.normalizeDegrees(fieldAngle - imu.getHeading(AngleUnit.DEGREES));

        turret.setPosition(Range.clip(0.5 + targetAngle / turretRangeDeg, 0, 1));
    }

    double getFlightTime(double distanceInches) {
        return flightTimeBase + flightTimePerInch * distanceInches;
    }

    void limelightOdometry(){
        LLResult result = limelight.getLatestResult();
        if(result != null && result.isValid()){
            Pose3D limelightPose = result.getBotpose();
            double x = limelightPose.getPosition().x * 39.3701;
            double y = limelightPose.getPosition().y * 39.3701;
            imu.setPosition(new Pose2D(DistanceUnit.INCH, x, y, AngleUnit.DEGREES, imu.getHeading(AngleUnit.DEGREES)));
        }
        result = null;
    }
}
