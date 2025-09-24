package org.firstinspires.ftc.teamcode.opmode.test;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.utils.hardware.GamePadController;
import org.firstinspires.ftc.teamcode.utils.hardware.HardwareCreator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * This is a test program for tuning any servo's positions.
 */
@Config
@TeleOp(group = "Test")
@Disabled
public class CRServoTest extends LinearOpMode {
    public static String NAME = "CRservo";
    public static boolean REVERSED = false;
    public static HardwareCreator.ServoType SERVO_TYPE = HardwareCreator.ServoType.AXON;
    public static double POWER = 0.0;
    private List<String> servoNames;
    private static int servoIndex = -1;

    @Override
    public void runOpMode() throws InterruptedException {

        // Communicate to dashboard
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        // Pull a list of all the servos from the configuration
        servoNames = new ArrayList<>(hardwareMap.crservo.size());
        hardwareMap.crservo.entrySet().forEach(entry -> servoNames.add(entry.getKey()));
        Collections.sort(servoNames);
        if (!servoNames.contains(NAME)) servoIndex = -1; // reset index if dashboard changed it

        // Create our controller interface
        GamePadController g1 = new GamePadController(gamepad1);

        // Get input
        while (opModeInInit()) {
            // Control servo selection
            g1.update();
            if (g1.leftBumperOnce()) {
                servoIndex = Range.clip(servoIndex - 1, 0, servoNames.size() - 1);
                NAME = servoNames.get(servoIndex);
            }
            if (g1.rightBumperOnce()) {
                servoIndex = Range.clip(servoIndex + 1, 0, servoNames.size() - 1);
                NAME = servoNames.get(servoIndex);
            }
            // Control reverse
            if (g1.aOnce()) REVERSED = !REVERSED;
            // Control init position
            double joystick = -g1.right_stick_y;

            if (Math.abs(joystick) > 0.01) POWER = Range.clip(POWER + 0.0001*Math.pow(joystick, 3), -1.0, 1.0);
            if (g1.rightStickButtonOnce()) POWER = 0.5;

            // Telemetry state and instructions
            telemetry.addLine("~ Use bumpers to scroll through servo list");
            telemetry.addLine("~ Use A to reverse the servo");
            telemetry.addLine("~ Use right joystick to adjust the init power");
            telemetry.addLine();
            if (!servoNames.contains(NAME)) telemetry.addLine("*** THIS SERVO DOES NOT EXIST ***");
            telemetry.addData("Servo name", NAME);
            telemetry.addData("Servo direction", (REVERSED ? "REVERSE" : "FORWARD"));
            telemetry.addData("Servo type", SERVO_TYPE);
            telemetry.addData("Init Power", String.format("%3.3f",POWER));
            telemetry.update();
        }

        // Exit immediately if stopped
        if (isStopRequested()) return;

        // Create the servo
        CRServo servo = HardwareCreator.createCRServo(hardwareMap, NAME, SERVO_TYPE);

        // Game loop
        while (!isStopRequested()) {
            // Update controller
            g1.update();

            // Control position
            double joystick = -g1.right_stick_y;

            if (Math.abs(joystick) > 0.01)
                POWER = Range.clip(POWER + 0.001*Math.pow(joystick, 3), -1, 1);

            if (g1.dpadUpOnce()) POWER = Range.clip(POWER + 0.01, -1, 1);
            if (g1.dpadDownOnce()) POWER = Range.clip(POWER - 0.01, -1, 1);

            // Set position
            servo.setPower(POWER);
            //servo.setDirection(REVERSED? CRServo.Direction.REVERSE : CRServo.Direction.FORWARD);

            // Telemetry state and instructions
            telemetry.addLine("~ Adjust CR servo power with the dpad or right joystick");
            telemetry.addLine();
            telemetry.addData("Power", String.format("%3.3f",servo.getPower()));
            telemetry.addData("Servo name", NAME);
            telemetry.addData("Servo direction", (REVERSED ? "REVERSE" : "FORWARD"));
            telemetry.addData("Servo type", SERVO_TYPE);
            telemetry.update();
        }
    }
}
