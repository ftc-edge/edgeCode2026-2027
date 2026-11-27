package org.firstinspires.ftc.teamcode.auto;

import android.content.res.AssetManager;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

public class blueAuto extends OpMode {
    private YAIBAONNX model;
    private GoBildaPinpointDriver imu;
    public static final double modelPosScale = 0.000625;
    private double targetAngle = 0;
    private double targetX, targetY;
    private double robotX, robotY;
    public Pose2D startPose;
    public float stageX;
    public float stageY;
    public int stageActive;
    public float currentHeading;
    AssetManager assetManager;

    public enum autoStage{
        shoot
    }

    public autoStage currentStage;
    public float DTT;
    public boolean arrived;

    //components
    DcMotor FRmotor;
    DcMotor FLmotor;
    DcMotor BRmotor;
    DcMotor BLmotor;
    DcMotorEx flywheel;
    DcMotor intake;
    Servo gate;
    Servo turret;

    public static float[] leftGoalPos = new float[]{0, 0};
    public static float[] rightGoalPos = new float[]{0, 0};
    public static float[] targetGoalPos;
    //Virtual Goal components; tuning necessary
    static final double shotLatency = 0.05;
    static final double flightTimeBase = 0.20;
    static final double flightTimePerInch = 0.010;
    static final int iterations = 3;
    double virtualGoalDist;
    public final static float turretRangeDeg = 355f;

    Limelight3A limelight;


    //coordinates
    double StartX;
    double StartY;
    double StartHead;


    private void stateMachine(){
        switch(currentStage){
            case shoot:
                gate.setPosition(1);
        }
    }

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

        try {
            // Load AI model
            model = new YAIBAONNX(hardwareMap.appContext.getAssets());
            telemetry.addData("Status", "Model loaded successfully");
            telemetry.addData("initial position", imu.getPosition().getX(DistanceUnit.CM));
            telemetry.update();
        } catch (Exception e) {
            telemetry.addData("Error", "Failed to load model: " + e.getMessage());
            telemetry.update();
            return;
        }
    }

    @Override
    public void loop() {
        float[] actions = buildObservations();
        double forward = actions[1];
        double strafe = actions[0];
        double rotation = actions[2];

        FLmotor.setPower(forward + strafe + rotation);
        FRmotor.setPower(forward - strafe - rotation);
        BLmotor.setPower(forward - strafe + rotation);
        BRmotor.setPower(forward + strafe - rotation);

        intake.setPower(1);
    }

    private float[] buildObservations() {
        float[] obs = new float[9];

        // 1. Target - Robot (Matches Unity: targetPos - transform.localPosition)
        // 2. Axis Swap: FTC X is Forward (Unity Z), FTC Y is Lateral (Unity X)
        // 3. Handedness: FTC +Y is Left, Unity +X is Right. So negate the Lateral axis.
        double relLateral = -(targetY - robotY);
        double relForward = (targetX - robotX);

        DTT = (float) Math.hypot(relLateral, relForward);

        obs[0] = (float) relLateral; // AI Slot 0: Lateral (Unity X)
        obs[1] = (float) relForward; // AI Slot 1: Forward (Unity Z)

        // 4. Heading: Both must be negated to convert FTC CCW to Unity CW
        obs[2] = (float)Math.sin(-currentHeading);
        obs[3] = (float)Math.cos(-currentHeading);

        obs[4] = (float)Math.sin(-targetAngle);
        obs[5] = (float)Math.cos(-targetAngle);

        obs[6] = stageActive; // stageActive
        obs[7] = stageX;
        obs[8] = stageY;

        return obs;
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
