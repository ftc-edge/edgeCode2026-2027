package org.firstinspires.ftc.teamcode;
//import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
//
//import com.qualcomm.robotcore.hardware.DistanceSensor;
//
//import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
//
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class fourballstop {
//
//    // Four-ball intake limit
//    DistanceSensor intakeSensor;
//    int ballCount = 0;
//    int MAX_BALLS = 4;
//    double BALL_DETECTION_DISTANCE = 5.0; //distance from like censor to
//    // where ball would be when intook
//    boolean ballDetected = false;
//    intakeSensor = hardwareMap.get(DistanceSensor.class, "intakeSensor");
//    //this goes inside of init, thats why its giving you an error
//
//    public void init() {
//        void countBalls() {
//            double distance = intakeSensor.getDistance(DistanceUnit.CM);
//            if (distance < BALL_DETECTION_DISTANCE && !ballDetected) {
//                ballCount++;
//                ballDetected = true;
//            }
//            if (distance >= BALL_DETECTION_DISTANCE) {
//                ballDetected = false;
//            }
//            if (ballCount >= MAX_BALLS) {
//                ballCount = MAX_BALLS;
//                isIntaking = 0;
//            }
//
//            telemetry.addData("Balls in Intake", ballCount);
//        }
//        //you cant put functions inside of the init or void functions, just define them outside and call them
//    }
//    public void loop(){
//        countBalls();
//        intake.setPower(isIntaking * reverseFactor);
//        //really nice work working within the existing environment
//    }
//    private void toggleCheck(){
//        if (gamepad1.x && !prevGamepad1.x) {
//            ballCount = 0;
//            ballDetected = false;
//        }
//    }
//    private DistanceSensor intakeSensor;
//    private int ballCount = 0;
//    private final int MAX_BALLS = 4;
//    private final double BALL_DETECTION_DISTANCE = 5.0;
//    private boolean ballDetected = false;
//    Gamepad prevGamepad1 = new Gamepad();
//    DcMotor intake;
//    float isIntaking = 1;
//
//    public void init() {
//        intakeSensor = hardwareMap.get(DistanceSensor.class, "intakeSensor");
//        intake = hardwareMap.get(DcMotor.class, "intake");
//        intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
//        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//    }
//    private void countBalls() {
//        double distance = intakeSensor.getDistance(DistanceUnit.CM);
//
//        if (distance < BALL_DETECTION_DISTANCE && !ballDetected) {
//            ballCount++;
//            ballDetected = true;
//        }
//
//        if (distance >= BALL_DETECTION_DISTANCE) {
//            ballDetected = false;
//        }
//
//        if (ballCount >= MAX_BALLS) {
//            ballCount = MAX_BALLS;
//            isIntaking = 0;
//        }
//        telemetry.addData("Balls in Intake", ballCount);
//    }
//
//    public void loop() {
//        countBalls();
//        intake.setPower(isIntaking * reverseFactor);
//    }
//
//    private void toggleCheck() {
//        if (gamepad1.x && !prevGamepad1.x) {
//            ballCount = 0;
//            ballDetected = false;
//        }
//    }
}