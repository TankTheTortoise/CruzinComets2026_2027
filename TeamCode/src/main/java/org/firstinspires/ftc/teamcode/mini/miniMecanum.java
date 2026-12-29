package org.firstinspires.ftc.teamcode.mini;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.matrices.VectorF;
import org.firstinspires.ftc.teamcode.mechanisms.AutoAlign;
import org.firstinspires.ftc.teamcode.mechanisms.Camera;
import org.firstinspires.ftc.teamcode.mechanisms.Constants;
import org.firstinspires.ftc.teamcode.mechanisms.mini.MiniIntake;
import org.firstinspires.ftc.teamcode.mechanisms.mini.MiniShooter;

@TeleOp(name = "miniMecanum")// declares the name for the robot
public class miniMecanum extends OpMode {// starts the class and puts it into OpMode
    private Follower robot; // declares the instance var from follower to be "robot"
    private MiniIntake intake; // declares the instance var from follower to be "robot"
    private MiniShooter shooter; // declares the instance var from follower to be "robot"
    private AutoAlign autoAlign; // declares the instance var from follower to be "robot"
    private double forward; // robot moves forward with the speed of forward every loop
    private double strafe; // robot strafes with the speed of strafe every loop
    private double rotate;// robot rotates every loop with the speed of rotate

    boolean autoAlignOn; // Whether auto align is on or off.

    double speed = Constants.slow_speed;


    @Override // Tell java to use our code instead of the built in code from the inherited class 'OpMode'
    public void init() { // starts the init class that doesnt return anything
        robot = Constants.create(hardwareMap); // assigns robot to the answer from the create method in Constants with hardwareMap

        robot.setPose(new Pose(0, 0, 0)); // sets the Pose to 0
        intake = new MiniIntake(hardwareMap, gamepad1, telemetry, "outside","inside"); // calls MiniIntake to run inIt
        shooter = new MiniShooter(hardwareMap, gamepad1, telemetry, "shooter"); // calls MiniShooter which runs the init method
        autoAlign = new AutoAlign(telemetry); // calls autoAlign to access init method

        // Remember to initialize camera
        Camera.init("camera", hardwareMap, telemetry, false); // goes to the camera class to set the values
        telemetry.update(); // calls update
    }

    @Override
    public void loop() { // new non static class

        if (gamepad1.leftStickButtonWasPressed()){
            speed = Constants.turbo_speed;
        }else{
            speed = Constants.slow_speed;
        }

        telemetry.addData("Auto Align: ", autoAlignOn); // adds data to auto align from telemetry

        forward = -gamepad1.left_stick_y  + ((gamepad1.dpad_up ? 1 : 0) -
                (gamepad1.dpad_down ? 1 : 0)); // makes the robot go forward
        strafe = -gamepad1.left_stick_x  -  ((gamepad1.dpad_right ? 1 : 0) -
                (gamepad1.dpad_left ? 1 : 0));// makes the robot turn
        rotate = gamepad1.right_stick_x; // makes the robot turn to have the right angle

        // Slow down the robot if turbo mode is off, else let it remain fast if turbo mode is on
        forward*=speed;
        strafe*=speed;
        rotate*=speed;

        if (gamepad1.crossWasReleased()) { // if the cross is pressed, autoAlign is not true
            autoAlignOn = !autoAlignOn;
        }


        if (autoAlignOn) { // if autoAlign is activated,
            Camera.scoringTag("blue").ifPresent((tag) -> {// if the april tag is seen make the robot move to shoot
                forward = autoAlign.forward(tag);
                rotate = autoAlign.rotate(tag);
                strafe = autoAlign.strafe(tag);
                telemetry.addData("matrix", tag.rawPose.R);

                VectorF normal = tag.rawPose.R.getColumn(2);
                normal = new VectorF(normal.get(0), normal.get(1), 0);
                VectorF range = new VectorF((float) tag.ftcPose.x, (float) tag.ftcPose.y, 0);
                double dot = normal.dotProduct(range);
                double normal_magnitude = normal.magnitude();
                double range_magnitude = range.magnitude();


                double angle = Math.acos(dot / (normal_magnitude * range_magnitude));

                // adds names to the different buttons on the robot

                telemetry.addData("X", tag.ftcPose.x);
                telemetry.addData("Y", tag.ftcPose.y);
                telemetry.addData("Z", tag.ftcPose.y);
                telemetry.addData("Roll", tag.ftcPose.roll);
                telemetry.addData("Pitch", tag.ftcPose.pitch);
                telemetry.addData("Yaw", tag.ftcPose.yaw);
                telemetry.addLine();
                telemetry.addData("Angle", angle);
                telemetry.addData("Camera Vector", range.toString());
                telemetry.addData("Strafe", strafe);
            });



        }

        robot.manual(
                forward,
                strafe,
                -rotate
        );

        // calls methods to access on and update
        intake.on();
        shooter.on();
        robot.update();


        telemetry.update();
    }
}
