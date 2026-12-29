//package org.firstinspires.ftc.teamcode.starter;
//
//
//import com.pedropathing.follower.Follower;
//import com.pedropathing.math.Pose;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
//
//import org.firstinspires.ftc.robotcore.external.matrices.VectorF;
//import org.firstinspires.ftc.teamcode.mechanisms.AutoAlign;
//import org.firstinspires.ftc.teamcode.mechanisms.Camera;
//import org.firstinspires.ftc.teamcode.mechanisms.Constants;
//import org.firstinspires.ftc.teamcode.mechanisms.starter.StarterIntake;
//import org.firstinspires.ftc.teamcode.mechanisms.starter.StarterShooter;
//
//
//@TeleOp(name = "Mecanum")
//public class mecanum extends OpMode {
//
//    private Follower robot;
//
//    // Motor Inputs
//    private double forward;
//    private double strafe;
//    private double rotate;
//
//    private double arrowSpeed = Constants.arrowSpeed;
//
//    boolean autoAlign;
//
//
//    // Make robot move slow, except for when turbo button is pressed
//
//    @Override
//    public void init() {
//        robot = Constants.create(hardwareMap);
//
//        robot.setPose(new Pose(0, 0, 0));
//        StarterIntake.init(hardwareMap, gamepad1, telemetry, "intake");
//        StarterShooter.init(hardwareMap, gamepad1, telemetry, "shooter");
//        AutoAlign.init(telemetry);
//
//        // Remember to initialize camera
//        Camera.init("camera", hardwareMap, telemetry, true);
//        telemetry.update();
//    }
//
//    @Override
//    public void loop() {
//        telemetry.addData("Auto Align: ", autoAlign);
//
//        forward = -gamepad1.left_stick_y * drive_speed + dpad_speed * ((gamepad1.dpad_up ? arrowSpeed : 0) -
//                (gamepad1.dpad_down ? arrowSpeed : 0));
//        strafe = -gamepad1.left_stick_x * drive_speed - dpad_speed * ((gamepad1.dpad_right ? arrowSpeed : 0) -
//                (gamepad1.dpad_left ? arrowSpeed : 0));
//        rotate = gamepad1.right_stick_x * drive_speed;
//
//        if (gamepad1.crossWasReleased()) {
//            autoAlign = !autoAlign;
//
//        }
//
//
//        if (autoAlign) {
//            Camera.scoringTag("blue").ifPresent((tag) -> {
//                forward = AutoAlign.forward(tag);
//                rotate = AutoAlign.rotate(tag);
//                strafe = AutoAlign.strafe(tag);
//                telemetry.addData("matrix", tag.rawPose.R);
//
//                VectorF normal = tag.rawPose.R.getColumn(2);
//                normal = new VectorF(normal.get(0), normal.get(1), 0);
//                VectorF range = new VectorF((float) tag.ftcPose.x, (float) tag.ftcPose.y, 0);
//                double dot = normal.dotProduct(range);
//                double normal_magnitude = normal.magnitude();
//                double range_magnitude = range.magnitude();
//
//
//                double angle = Math.acos(dot/(normal_magnitude*range_magnitude));
//
//                telemetry.addData("X", tag.ftcPose.x);
//                telemetry.addData("Y", tag.ftcPose.y);
//                telemetry.addData("Z", tag.ftcPose.y);
//                telemetry.addData("Roll", tag.ftcPose.roll);
//                telemetry.addData("Pitch", tag.ftcPose.pitch);
//                telemetry.addData("Yaw", tag.ftcPose.yaw);
//                telemetry.addLine();
//                telemetry.addData("Angle", angle);
//                telemetry.addData("Camera Vector", range.toString());
//                telemetry.addData("Strafe", strafe);
//            });
//        }
//
//        robot.manual(
//                forward,
//                strafe,
//                -rotate
//        );
//
//        // Updating mechanisms
//        StarterIntake.on();
//        robot.update();
//        StarterShooter.on();
//
//        // Updating telemetry
//        // This puts all of the telemetry updates on the driver station.
//        // It clears all of the previous telemetry.
//        telemetry.update();
//
//
//    }
//}