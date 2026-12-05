package org.firstinspires.ftc.teamcode.Main.TeleOps;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.configurables.annotations.IgnoreConfigurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;

import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Pedropathing.Constants;
import org.firstinspires.ftc.teamcode.Subsystems.Drive;
import org.firstinspires.ftc.teamcode.Subsystems.Flower;
import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Subsystems.Transfer;
import org.firstinspires.ftc.teamcode.Util.enums.GAMEPIECE;
import org.firstinspires.ftc.teamcode.Util.enums.SIDE;

import java.util.Arrays;
import java.util.List;

@Configurable
@TeleOp(name = "BIOBUZZ MainTeleOp", group = "Competition")
public class MainTeleOp extends LinearOpMode {
    @IgnoreConfigurable
    static TelemetryManager telemetryM;
    Drive drive;
    Shooter shooter;
    Flower flower;
    Transfer transfer;
    Follower follower;
    List<LynxModule> hubs;
    long lastTime = System.currentTimeMillis();
    //private Follower follower;

    GAMEPIECE[] latestRead = new GAMEPIECE[4];

    @Override
    public void runOpMode() {
        drive = new Drive(hardwareMap);
        flower = new Flower(hardwareMap);
        transfer = new Transfer(hardwareMap);
        shooter = new Shooter(hardwareMap, transfer);
        follower = Constants.create(hardwareMap);

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        telemetryM.addLine("Initialized");
        telemetryM.update(telemetry);

        transfer.blockerState(SIDE.LEFT, false);
        transfer.blockerState(SIDE.RIGHT, false);
        transfer.tick();

        hubs = hardwareMap.getAll(LynxModule.class);

        waitForStart();

        shooter.setTargetRPMDefault(SIDE.LEFT);
        shooter.setTargetRPMDefault(SIDE.RIGHT);

        while (opModeIsActive()) {
            for (LynxModule hub : hubs) {hub.clearBulkCache();}

            if(shooter.queueClear().getAsBoolean()){
                if(gamepad1.left_trigger > 0.2){transfer.transferIntakeOn();}
                else if (gamepad1.right_trigger > 0.2) {transfer.transferIntakeSpit();}
                else {transfer.transferStop();}

                if (gamepad1.crossWasPressed()){flower.flowerToggle();}

                if(gamepad1.rightBumperWasPressed()){shooter.shoot(SIDE.LEFT);}
                if(gamepad1.leftBumperWasPressed()){shooter.shoot(SIDE.RIGHT);}

                if(gamepad1.dpadDownWasPressed()){
                    shooter.spit();
                }
            }

            if(gamepad1.squareWasPressed()){
                follower.setHeading(0.0);
            }

            if(gamepad2.dpadDownWasPressed()){
                latestRead = transfer.determineShootOrder();
            }

            drive.drive(gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x, follower);

            shooter.tick();
            transfer.tick();
            follower.update();


            telemetryM.addData("Shooter Left RPM", shooter.getCurrentRPM(SIDE.LEFT));
            telemetryM.addData("Shooter Left Target", shooter.getTargetRPM(SIDE.LEFT));
            telemetryM.addData("Shooter Right RPM", shooter.getCurrentRPM(SIDE.RIGHT));
            telemetryM.addData("Shooter Right Target", shooter.getTargetRPM(SIDE.RIGHT));
            telemetryM.addData("Color Sensor", Arrays.toString(latestRead));
            telemetryM.addLine("------------------------------");
            telemetryM.addData("Loop Time", System.currentTimeMillis() - lastTime + " ms");
            telemetryM.addData("System Time", System.currentTimeMillis());
            telemetryM.addData("Queue", shooter.telemetry());
            lastTime = System.currentTimeMillis();
            telemetryM.update(telemetry);

        }
    }
}