package org.firstinspires.ftc.teamcode.opmode.test;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.utils.control.PIDCoefficients;
import org.firstinspires.ftc.teamcode.utils.hardware.HardwareCreator;
import org.firstinspires.ftc.teamcode.utils.hardware.MotorWithPID;

@Config
@TeleOp(group = "Test")
public class MotorPIDTest extends LinearOpMode {
    public static PIDCoefficients outtakePID = new PIDCoefficients(0.0225, 0.0005, 0.0005);

    MotorWithPID slide;
    DcMotorEx vertSlideR;

    public static int SLIDE_MOTOR_POSITION = 0;

    private static int SLIDE_MOTOR_INTERNAL_PIDF_POSITION = 0;

    private static double RTP_P = 0.0;

    @Override
    public void runOpMode() throws InterruptedException {

        this.slide = new MotorWithPID(HardwareCreator.createMotor(hardwareMap, "vert_slide_l"), outtakePID);
        this.slide.setMaxPower(0.95);
        DcMotorEx slideMotor = this.slide.getMotor();
        slideMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        slideMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        vertSlideR = hardwareMap.get(DcMotorEx.class, "vert_slide_r");
        vertSlideR.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        vertSlideR.setDirection(DcMotorSimple.Direction.FORWARD);

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        waitForStart();

        ElapsedTime timer = null; //new ElapsedTime(ElapsedTime.Resolution.MILLISECONDS);

        int previousTarget = 0;

        while (!isStopRequested()) {

            if(SLIDE_MOTOR_INTERNAL_PIDF_POSITION != 0) {
                slideMotor.setTargetPosition(SLIDE_MOTOR_INTERNAL_PIDF_POSITION);
                slideMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                slideMotor.setPower(0.9);
                //vertSlideR.setPower(slideMotor.getPower());
                //vertSlideR.setPower(this.slide.getPower());
                //vertSlideM.setPower(this.slide.getPower());

            } else if(SLIDE_MOTOR_POSITION >= 0 && SLIDE_MOTOR_POSITION != previousTarget) {
                slideMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                this.slide.setTargetPosition(SLIDE_MOTOR_POSITION);

                if(SLIDE_MOTOR_POSITION <previousTarget) {
                    this.slide.setMaxPower(0.6);
                } else {
                    this.slide.setMaxPower(0.98);
                }

                previousTarget = SLIDE_MOTOR_POSITION;
                timer =new ElapsedTime(ElapsedTime.Resolution.MILLISECONDS);
            }

            this.slide.update();
            vertSlideR.setPower(this.slide.getPower());

            if(RTP_P > 0.0) {
                slideMotor.setPositionPIDFCoefficients(RTP_P);
            }

            PIDFCoefficients rtpCoeffs = slideMotor.getPIDFCoefficients(DcMotor.RunMode.RUN_TO_POSITION);

            telemetry.addData("slide motor target position: ", slide.getTargetPosition());
            telemetry.addData("slide motor current position: ", slide.getCurrentPosition());

            telemetry.addData("slide motor internal motor target position: ", slideMotor.getTargetPosition());
            telemetry.addData("slide motor internal motor position: ", slideMotor.getCurrentPosition());

            telemetry.addData("slide R motor position: ", vertSlideR.getCurrentPosition());

            telemetry.addData("slide motor power Left: ", slideMotor.getPower());
            telemetry.addData("slide motor power Right: ", vertSlideR.getPower());

            telemetry.addData("RTP Coefficients: ",  rtpCoeffs.toString());

            if(!this.slide.isBusy() && timer != null) {
                telemetry.addData("Elapsed time (ms) ", timer.milliseconds());
                timer = null;
            }

            telemetry.update();

        }
    }
}
