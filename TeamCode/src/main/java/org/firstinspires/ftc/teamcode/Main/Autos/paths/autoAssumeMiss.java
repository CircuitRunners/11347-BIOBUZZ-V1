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

@Autonomous(name = "auto_AssumeMiss", group = "Autonomous")
public class autoAssumeMiss extends LinearOpMode {

    private AutoCommands commands;
    private Shooter shooter;
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(86.6308, 133, 90);
    private final Pose startpostoshootpos = poseFactory.of(83, 133, 90);
    private final Pose shootposto4intakeStart = poseFactory.of(83, 133, 90);
    private final Pose shootposto4intake = poseFactory.of(130.6085, 129.3691, 65);
    private final Pose shootposto4intakeControl1 = poseFactory.of(97.3439, 124.6866, 0);
    private final Pose point34intaketoengageStart = poseFactory.of(130.6085, 129.3691, 65);
    private final Pose point34intaketoengage = poseFactory.of(133, 132.5, 90);
    private final Pose point34intaketoengageControl1 = poseFactory.of(131.3443, 129.5123, 0);
    private final Pose enagagetoshoot = poseFactory.of(83, 133, 90);
    private final Pose shoottoflowerStart = poseFactory.of(83, 133, 90);
    private final Pose shoottoflower = poseFactory.of(116.4977, 94.5, 0);
    private final Pose shoottoflowerControl1 = poseFactory.of(84.6461, 126.4053, 0);
    private final Pose shoottoflowerControl2 = poseFactory.of(74.5953, 127.4203, 0);
    private final Pose shoottoflowerControl3 = poseFactory.of(116.9415, 135.388, 0);
    private final Pose flowerproc = poseFactory.of(127, 94.5, 0);
    private final Pose penStroke = poseFactory.of(127, 94.5, 0);
    private final Pose penStrokeThrough1 = poseFactory.of(127, 94.5, 0);
    private final Pose penStrokeThrough2 = poseFactory.of(127, 96, 0);
    private final Pose penStrokeThrough3 = poseFactory.of(127, 93, 0);
    private final Pose penStrokeThrough4 = poseFactory.of(127, 96, 0);
    private final Pose flowerbackStart = poseFactory.of(127, 94.5, 0);
    private final Pose flowerback = poseFactory.of(116.5, 94.5, 270);
    private final Pose flowertotiltedStart = poseFactory.of(116.5, 94.5, 0);
    private final Pose flowertotilted = poseFactory.of(83.1286, 8.1066, 270);
    private final Pose flowertotiltedControl1 = poseFactory.of(125.3549, 0, 0);
    private final Pose flowertotiltedControl2 = poseFactory.of(80.5121, 46.7796, 0);
    private final Pose point10 = poseFactory.of(128.9448, 24.9829, 270);
    private final Pose point10Control1 = poseFactory.of(80.5083, 35.5969, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, startpostoshootpos()),
                instant(() -> {
                    shooter.shoot(SIDE.LEFT);
                }),
                waitMs(5000),
                instant(() -> {
                    shooter.shoot(SIDE.RIGHT);
                }),
                waitMs(5000),
                follow(follower, shootposto4intake()),
                commands.transferOn(),
                follow(follower, path34intaketoengage()),
                follow(follower, enagagetoshoot()),
                commands.transferStop(),
                instant(() -> {
                    shooter.shoot(SIDE.LEFT);
                }),
                waitMs(5000),
                instant(() -> {
                    shooter.shoot(SIDE.RIGHT);
                }),
                waitMs(5000),
                follow(follower, shoottoflower()),
                commands.flowerDown(),
                commands.transferOn(),
                follow(follower, flowerproc()),
                follow(follower, penStroke()),
                follow(follower, flowerback()),
                commands.flowerUp(),
                follow(follower, flowertotilted()),
                instant(() -> {
                    shooter.shoot(SIDE.LEFT);
                }),
                waitMs(5000),
                instant(() -> {
                    shooter.shoot(SIDE.RIGHT);
                }),
                waitMs(5000),
                follow(follower, path10())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        commands = new AutoCommands(hardwareMap);
        shooter = new Shooter(hardwareMap, commands.getTransfer());
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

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

    public Path startpostoshootpos() {
        return Paths.line(start, startpostoshootpos).constant(startpostoshootpos);
    }

    public Path shootposto4intake() {
        return Paths.curve(shootposto4intakeStart, shootposto4intakeControl1, shootposto4intake).linear(shootposto4intakeStart, shootposto4intake);
    }

    public Path path34intaketoengage() {
        return Paths.curve(point34intaketoengageStart, point34intaketoengageControl1, point34intaketoengage).linear(point34intaketoengageStart, point34intaketoengage);
    }

    public Path enagagetoshoot() {
        return Paths.line(point34intaketoengage, enagagetoshoot).constant(enagagetoshoot);
    }

    public Path shoottoflower() {
        return Paths.curve(shoottoflowerStart, shoottoflowerControl1, shoottoflowerControl2, shoottoflowerControl3, shoottoflower).linear(shoottoflowerStart, shoottoflower);
    }

    public Path flowerproc() {
        return Paths.line(shoottoflower, flowerproc).constant(flowerproc);
    }

    public Path penStroke() {
        return Paths.through(flowerproc, penStrokeThrough1, penStrokeThrough2, penStrokeThrough3, penStrokeThrough4, penStroke).constant(penStroke);
    }

    public Path flowerback() {
        return Paths.line(flowerbackStart, flowerback).linear(flowerbackStart, flowerback);
    }

    public Path flowertotilted() {
        return Paths.curve(flowertotiltedStart, flowertotiltedControl1, flowertotiltedControl2, flowertotilted).linear(flowertotiltedStart, flowertotilted);
    }

    public Path path10() {
        return Paths.curve(flowertotilted, point10Control1, point10).constant(point10);
    }
}
