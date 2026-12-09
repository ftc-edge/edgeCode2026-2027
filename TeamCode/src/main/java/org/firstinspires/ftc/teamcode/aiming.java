package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

@TeleOp
public class aiming extends OpMode {
    Servo rotateServo;
    Servo hoodAngleServo;
    GoBildaPinpointDriver pinpoint;

    boolean right_bumper;
    boolean left_bumper;

    float RedGoal1X = 60;
    float RedGoal1Y = 54;
    float RedGoal2X = 60;
    float RedGoal2Y = 90;

//    float BlueGoal1X = 84;
//    float BlueGoal1Y = 90;
//    float BlueGoal2X = 84;
//    float BlueGoal2Y = 54;

    float HiveHeight = 138;

    public void init(){

        rotateServo = hardwareMap.get(Servo.class, "rotateServo");
        hoodAngleServo = hardwareMap.get(Servo.class, "hoodAngleServo");

        boolean right_bumper = gamepad1.right_bumper;
        boolean left_bumper = gamepad1.left_bumper;

        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setOffsets(0,17.5, DistanceUnit.CM);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);

        pinpoint.resetPosAndIMU();

            Pose2D startingPosition = new Pose2D(DistanceUnit.CM, 330, 200, AngleUnit.RADIANS, 0);

    }

    public void autoAimRed(){
        //This is so you can switch which goal you're aiming at

        if (right_bumper){
            //aim at the hive that starts up
            rotateServo.setPosition((Math.atan((Math.abs(RedGoal1X - pinpoint.getPosX(DistanceUnit.CM))/Math.abs(RedGoal1Y-pinpoint.getPosY(DistanceUnit.CM)))))/360);
            hoodAngleServo.setPosition(Math.atan(HiveHeight / (Math.hypot(Math.abs(RedGoal1X - pinpoint.getPosX(DistanceUnit.CM)),Math.abs(RedGoal1Y-pinpoint.getPosY(DistanceUnit.CM)))))/360);
        }
        if (left_bumper){
            //aim at the hive that starts down
            rotateServo.setPosition((Math.atan((Math.abs(RedGoal2X- pinpoint.getPosX(DistanceUnit.CM))/Math.abs(RedGoal2Y-pinpoint.getPosY(DistanceUnit.CM)))))/360);
            hoodAngleServo.setPosition(Math.atan(HiveHeight / (Math.hypot(Math.abs(RedGoal2X - pinpoint.getPosX(DistanceUnit.CM)),Math.abs(RedGoal2Y-pinpoint.getPosY(DistanceUnit.CM)))))/360);
        }

    }


    public void loop(){
        autoAimRed();
        pinpoint.update();
    }

}