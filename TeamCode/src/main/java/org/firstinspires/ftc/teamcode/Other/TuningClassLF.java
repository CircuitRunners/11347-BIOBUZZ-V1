package org.firstinspires.ftc.teamcode.Other;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.configurables.annotations.IgnoreConfigurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterLeaderFollower;
import org.firstinspires.ftc.teamcode.Subsystems.Subclasses.ShooterVelocityControllerLF;
import org.firstinspires.ftc.teamcode.Subsystems.Transfer;
import org.firstinspires.ftc.teamcode.Util.enums.GAMEPIECE;
import org.firstinspires.ftc.teamcode.Util.enums.SIDE;

import java.util.Timer;


@Configurable
@TeleOp(name = "LEADER_FOLLOWER", group = "Tuning")

public class TuningClassLF extends LinearOpMode {
    public static double RPM1 = 0;
    public static double RPM2 = 0;

    public double tick = 0;
    @IgnoreConfigurable
    static TelemetryManager telemetryM;

    @Override
    public void runOpMode(){
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        telemetryM.addLine("Testing");
        telemetryM.update(telemetry);
        Transfer transfer = new Transfer(hardwareMap);
        ShooterLeaderFollower shooter = new ShooterLeaderFollower(hardwareMap, transfer);

        waitForStart();

        while(opModeIsActive()){
            tick ++;

            if(tick > 700){
                tick = 0;
                if(shooter.getTargetRPM() == RPM1){
                    shooter.setAnyTargetRPM(RPM2);
                }else{
                    shooter.setAnyTargetRPM(RPM1);
                }
            }
            if (gamepad1.left_bumper){transfer.transferStop();}
            if(gamepad1.right_bumper){transfer.transferTransferOn();}

            shooter.setShooterGains();

            shooter.setCompression(SIDE.LEFT, GAMEPIECE.POLLEN);
            shooter.setCompression(SIDE.RIGHT, GAMEPIECE.NECTAR);
            shooter.tick();

            telemetryM.setUpdateInterval(5);

            telemetryM.addLine("---------------------");
            telemetryM.addData("Shooter Target RPM", shooter.getTargetRPM());
            telemetryM.addData("Shooter Current RPM", shooter.getCurrentRPM());;
            telemetryM.update(telemetry);
        }
    }
}
