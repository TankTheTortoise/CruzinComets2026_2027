package org.firstinspires.ftc.teamcode.mechanisms.mini;


import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.mechanisms.ServoMechanics;


public class MiniIntake {

     boolean intakeRunning = false;
    private final DcMotorEx outside_intake;
    private final DcMotorEx inside_intake;
    private final Gamepad gamepad1;
    private final Telemetry subTelemetry;
    private  final ServoMechanics barrier = new ServoMechanics();

    private  boolean servoTurned;


    public MiniIntake(HardwareMap hwMap, Gamepad gamepad, Telemetry telemetry, String outsideIntakeName, String insideIntakeName) {


        /*
         *
         * Servos are essentially small motors with two modes: servo mode and continuous rotation mode.
         * As of 12/3/2026 we are using Dual Mode GoBilda Servos.
         * In Servo Mode, they can turn up to 300 degrees accurately.
         * In Continuous Rotation Mode, they can be powered between [-1.0, 1.0] for backwards and forwards.
         *
         * The servos we use are much weaker than motors, so we use them for weak tasks
         *
         * */

        // The left and right servos are on the sides of the intake to funnel the balls in
        // The transition servo hits the ball in towards the shooter
        barrier.init(hwMap, "barrier");


        // Here we define the intake motor to be of type DC (Direct Current) Motor Extended class with some deviceName.
        // It is extended so we can control the motor with velocity and encoders.
        outside_intake = hwMap.get(DcMotorEx.class, outsideIntakeName);
        inside_intake = hwMap.get(DcMotorEx.class, insideIntakeName);
        // This sets the encoder count to 0.
        outside_intake.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        inside_intake.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        // Now the motor will run based on the encoder now
        outside_intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        inside_intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        /*
         * How encoders work.
         * When a motor turns, the motor counts how much it has turned. It counts in terms of ticks.
         * The Gobilda motors we use count 28 ticks per full rotation.
         * By using the encoder and the clock on the robot, we can make the motor turn at some exact velocity (ticks/second)
         *
         * If we do not use encoders, the natural variation in the voltage source
         *       and factory defects will cause the motors to run at an unwanted speed.
         *
         * */


        subTelemetry = telemetry;
        gamepad1 = gamepad;
        servoTurned = false;

        subTelemetry.addLine("Initialized");


    }

    public void on() {

        subTelemetry.addLine("Hold right trigger to turn on intake");
        subTelemetry.addLine("Toggle right bumper to lift rod.");


        // If the right bumper on the gamepad is pressed down,
        // the intake motor and servos will be turned ON or OFF
        if (gamepad1.right_trigger_pressed) {
            outside_intake.setVelocity(5000);
            inside_intake.setVelocity(5000);


        } else {
            outside_intake.setVelocity(0);
            inside_intake.setVelocity(0);
        }

        // If the left bumper is pressed, we toggle the transition ON or OFF
        if (gamepad1.rightBumperWasReleased()) {
            // If we want to run the transition, turn it on to full power
            // Else, turn it off
            servoTurned = !servoTurned;
        }

        if (servoTurned) {
            barrier.setServoRotation(45.0);
            subTelemetry.addLine("Up");

        } else {
            barrier.setServoRotation(0.0);
        }
    }

    public  Command turnOn() {
        return instant(() -> {
            outside_intake.setVelocity(5000);
            inside_intake.setVelocity(5000);
        });

    }

    public  Command turnOff(){
        return instant(() -> {
            outside_intake.setVelocity(0);
            inside_intake.setVelocity(0);
        });
    }

    public  Command liftArm() {
        return instant(() -> {
            barrier.setServoRotation(45.0);

        });
    }

    public  Command lowerArm() {
        return instant(() -> {
            barrier.setServoRotation(0.0);

        });

    }
}