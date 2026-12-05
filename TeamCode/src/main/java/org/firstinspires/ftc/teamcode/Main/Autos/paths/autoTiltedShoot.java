package org.firstinspires.ftc.teamcode.Main.Autos.paths;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Main.Autos.Subclasses.AutoCommands;
import org.firstinspires.ftc.teamcode.Pedropathing.Constants;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Util.enums.SIDE;

@Autonomous(name = "auto_TiltedShoot", group = "Autonomous")
public class autoTiltedShoot extends LinearOpMode {

    private AutoCommands commands = new AutoCommands(hardwareMap);
    private Follower follower;
    private Shooter shooter;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(83, 8, 90);
    private final Pose path1 = poseFactory.of(129.0129, 18.0227, 270);
    private final Pose path1Control1 = poseFactory.of(83.154, 43.2637, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                instant(() -> {
                    shooter.shoot(SIDE.LEFT);
                }),
                waitMs(5000),
                instant(() -> {
                    shooter.shoot(SIDE.RIGHT);
                }),
                waitMs(5000),
                follow(follower, path1())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        shooter = new Shooter(hardwareMap, commands.getTransfer());
        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();
            shooter.tick();
            commands.getTransfer().tick();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).constant(path1);
    }
}
