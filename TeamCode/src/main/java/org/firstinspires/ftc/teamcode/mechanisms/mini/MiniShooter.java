package org.firstinspires.ftc.teamcode.mechanisms.mini;


import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.Telemetry;



/*
This mechanism lets the Shooter be controlled without having the code in the main file.


 */

public class MiniShooter {
     boolean shooter_on = false;


    private final DcMotorEx shooter; // This is the shooter motor

    private  double rps = 0; // This is the default speed in rotations per second
    private final  double ticks_per_rotation = 28; // How many encoder ticks per one full rotation

    private final int direction = 1; // Direction of shooter speed adjustment. Positive is forward. Negative is backword

    private final Gamepad gamepad1; // The black gamepad attached to the driver station
    private final Telemetry subtelemetry; // If the telemetry does not have a different name, it will crash the program

    public MiniShooter(HardwareMap hwMap, Gamepad gamepad, Telemetry telemetry, String deviceName) {
        shooter_on=false;
        subtelemetry = telemetry; // Use the main telemetry as subtelemetry
        gamepad1 = gamepad; // Use the main gamepad in this file

        shooter = hwMap.get(DcMotorEx.class, deviceName); // Initialize motor encoder

        shooter.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // Set encoder count to 0
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER); // Start using encoder to control velocity
        double f = 32767.0 / 2800.0;
        double p = 0.1 * f;
        double i = 0.1 * p;
        double d = 0;
        shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, i, d, f));


    }

    public  void on() {

        if (gamepad1.circleWasReleased()){
            shooter_on = !shooter_on;
        }
        if (shooter_on){
            rps=100;
        }else{
            rps=0;
        }

//        if (gamepad1.dpadUpWasReleased()) { // Press Dpad Up to speed up motor
//            rps += 5; // Increase speed
//        } else if (gamepad1.dpadDownWasReleased()) { // Press Dpad Down to slow down motor
//            rps -= 5;
//        }




        // Display data
        // TODO Fix subtelemetry overriding external telemetry
//        subtelemetry.addData("Motor Velocity", shooter.getVelocity()); // Display real velocity of motor
//        subtelemetry.addData("RPS", rps); // Display target rotations per second
//        subtelemetry.addData("Target Velocity", rps * ticks_per_rotation); // Display the velocity that the motor should be at



        /*
        The motor's velocity is measured in ticks.
        So we need to convert rotations per second into ticks per second.
        Therefore, we multiply by ticks per rotation.

        Rotations     Ticks         Ticks
        ---------- * --------  =    --------
           Second    Rotation        Second
         */
        shooter.setVelocity(rps * ticks_per_rotation); // Velocity is speed but with a direction (Forward or backwards)
    }


    public Command turnOn() {

        return instant(() -> {
            shooter.setVelocity(2000);
        });

    }

    public  Command turnOff(){
        return instant(() -> {
            shooter.setVelocity(0);
        });
    }
}