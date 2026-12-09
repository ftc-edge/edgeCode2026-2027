package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;

@TeleOp
public class turretReset extends OpMode {
    ServoImplEx turretRight;
    ServoImplEx turretLeft;
    @Override
    public void init() {
        turretRight = hardwareMap.get(ServoImplEx.class, "turret");
        turretLeft = hardwareMap.get(ServoImplEx.class, "inverseTurret");

        turretRight.setPwmRange(new PwmControl.PwmRange(500, 2500));
        turretLeft.setPwmRange(new PwmControl.PwmRange(500, 2500));
        turretRight.setPosition(0.5);
        turretLeft.setPosition(0.5);
    }

    @Override
    public void loop() {
        turretRight.setPosition(0.5);
        turretLeft.setPosition(0.5);
    }
}
