package org.firstinspires.ftc.teamcode.Other;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.configurables.annotations.IgnoreConfigurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterLeaderFollower;
import org.firstinspires.ftc.teamcode.Subsystems.Transfer;
import org.firstinspires.ftc.teamcode.Util.enums.SIDE;

//For ramp servoss: robot left ramp servo: nectar = 0.5, pollen = like 0.2, so decrease servo values :)

@TeleOp(name="MotorTick")
public class MotorTickTest extends OpMode {

    public static double position = 0.5;
    Transfer t;
    ShooterLeaderFollower s;

    @IgnoreConfigurable
    static TelemetryManager telemetryM;

    @Override
    public void init() {

        t = new Transfer(hardwareMap);
        s = new ShooterLeaderFollower(hardwareMap, t);

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        telemetryM.addLine("init done");
        telemetryM.update(telemetry);
    }

    @Override
    public void init_loop() {
        super.init_loop();
    }

    @Override
    public void loop() {
        telemetryM.addData("Ticks", s.getCurrentPos());
        telemetryM.update();
    }


}
