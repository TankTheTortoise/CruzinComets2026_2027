package org.firstinspires.ftc.teamcode.mini;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.mechanisms.AutoAlign;
import org.firstinspires.ftc.teamcode.mechanisms.Camera;
import org.firstinspires.ftc.teamcode.mechanisms.Constants;
import org.firstinspires.ftc.teamcode.mechanisms.mini.MiniIntake;
import org.firstinspires.ftc.teamcode.mechanisms.mini.MiniShooter;

@Autonomous
public class miniAuton extends OpMode {
    private Follower robot; // declares the instance var from follower to be "robot"
    private MiniIntake intake;
    private MiniShooter shooter;
    private AutoAlign autoAlign;


    private final PoseFactory poseFactory = PoseFactory.degrees();

    // Poses
    private final Pose startPose = poseFactory.of(24, 24, 0);
    private final Pose scorePose = poseFactory.of(48, 48, 90);
    private final Pose parkPose = poseFactory.of(72, 48, 90);



    // Path methods
    private Path startToScore() {
        return line(startPose, scorePose).linear(startPose, scorePose);
    }

    private Path park() {
        return line(scorePose, parkPose).linear(scorePose, parkPose);
    }

    private Command autoRoutine() {
        return sequential(
                intake.turnOn(),
                intake.liftArm(),
                shooter.turnOn(),
                follow(robot, startToScore()),
                // Add mechanism commands here.
                shooter.turnOff(),
                intake.turnOff(),
                intake.lowerArm(),
                follow(robot, park())
        );
    }





    @Override
    public void init() {
        Scheduler.reset();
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
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        robot.update();
        Scheduler.execute();
        // add your other methods needed in the loop here

        telemetry.addData("X", robot.pose().x());
        telemetry.addData("Y", robot.pose().y());
        telemetry.addData("Heading", Math.toDegrees(robot.pose().heading()));
        telemetry.addData("Follower Mode", robot.mode());
        telemetry.update();
    }
}
