package org.firstinspires.ftc.teamcode.Other;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.configurables.annotations.IgnoreConfigurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Subsystems.Transfer;
import org.firstinspires.ftc.teamcode.Util.enums.SIDE;

@Configurable
@TeleOp(name = "Shooting Comp Testing", group = "Testing")
public class ShootingCompTesting extends LinearOpMode {

    Transfer transfer;
    Shooter shooter;
    public static double rpm;
    double compression;

    @IgnoreConfigurable
    static TelemetryManager telemetryM;

    @Override
    public void runOpMode(){
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        transfer = new Transfer(hardwareMap);
        shooter = new Shooter(hardwareMap, transfer);
        rpm = 2300;
        compression = 0.5;
        transfer.blockerState(SIDE.LEFT, true);

        waitForStart();

        while(opModeIsActive()){
            shooter.tick();
            transfer.tick();

            if(gamepad1.dpadUpWasPressed()){
                rpm += 10;
            }
            if(gamepad1.dpadDownWasPressed()){
                rpm -= 10;
            }

            if(gamepad1.dpadLeftWasPressed()){
                compression -= 0.01;
            }
            if(gamepad1.dpadRightWasPressed()){
                compression += 0.01;
            }

            if(gamepad1.x){
                transfer.transferTransferOn();
            }else{
                transfer.transferStop();
            }

            shooter.setAnyTargetRPM(SIDE.LEFT, rpm);
            shooter.setCompression(SIDE.LEFT, compression);

            telemetryM.addData("RPM: ", rpm);
            telemetryM.addData("ACTUAL RPM: ", shooter.getCurrentRPM(SIDE.LEFT));
            telemetryM.addData("COMP: ", compression);
            telemetryM.update(telemetry);
        }
    }
}
