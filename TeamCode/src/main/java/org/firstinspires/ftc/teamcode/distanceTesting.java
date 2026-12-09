package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.Rev2mDistanceSensor;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp
public class distanceTesting extends OpMode {
    DcMotorEx flywheel;

    DcMotor intake;
    DcMotor kick;
    float changeFactor = 0.001f;
    float currentPower = 0.5f;

    @Override
    public void init() {
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        kick = hardwareMap.get(DcMotor.class, "kick");
    }

    @Override
    public void loop() {
        intake.setPower(1);
        kick.setPower(1);
        currentPower += gamepad1.right_trigger * changeFactor;
        currentPower -= gamepad1.left_trigger * changeFactor;
        flywheel.setPower(currentPower);

        telemetry.addLine(String.valueOf(currentPower));
        telemetry.update();
    }
}
