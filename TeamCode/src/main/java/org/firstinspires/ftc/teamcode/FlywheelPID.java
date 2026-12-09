//NGL I just copied from Google AI, but I'm going to work on fine-tuning it//

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp
public class FlywheelPID extends LinearOpMode {

    // To tune set Kf to 0 then test Kp by changing value little by little so that it recovers quickly and does not go crazy after each shot//

    private DcMotorEx flywheel;
    DcMotor intake;

    // Tuning Constants (Start with kF, then add kP)
    public static double kF = 0.00035; // Feedforward: 1.0 / max motor velocity in ticks/sec
    public static double kP = 0.0015;      // Proportional: boosts power when speed drops

    // Target speed in encoder ticks per second
    public static double targetVelocity = 1800.0;

    double stickValLeft = gamepad1.left_stick_y * .0001;
    double stickValRight = gamepad1.right_stick_y * .0001;

    @Override
    public void runOpMode() {
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");

        // Use RUN_WITHOUT_ENCODER so our custom loop controls motor voltage directly
        flywheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // Reverse if your flywheel spins backward with positive power
        // flywheel.setDirection(DcMotorSimple.Direction.REVERSE);

        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.right_trigger > 0.1) {
                double currentVelocity = flywheel.getVelocity();
                double error = targetVelocity - currentVelocity;

                // Calculate Feedforward + Proportional power
                double power = (targetVelocity * kF) + (error * kP);

                // Clamp power between -1.0 and 1.0
                power = Math.max(-1.0, Math.min(1.0, power));
                flywheel.setPower(power);
                intake.setPower(1);
                kF += stickValLeft;
                kP += stickValRight;
            } else {
                flywheel.setPower(0);
            }

            // Telemetry for tuning
            telemetry.addData("Target Velocity", targetVelocity);
            telemetry.addData("Current Velocity", flywheel.getVelocity());
            telemetry.addData("kF value", kF);
            telemetry.addData("kP value", kP);
            telemetry.update();
        }
    }
}