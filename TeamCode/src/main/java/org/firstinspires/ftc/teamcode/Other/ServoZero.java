package org.firstinspires.ftc.teamcode.Other;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.configurables.annotations.IgnoreConfigurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Subsystems.Transfer;
import org.firstinspires.ftc.teamcode.Util.enums.SIDE;

//For ramp servoss: robot left ramp servo: nectar = 0.5, pollen = like 0.2, so decrease servo values :)

@TeleOp(name="Zero Servo")
public class ServoZero extends OpMode {

    public static double position = 0.5;
    Transfer t;
    Shooter s;

    @IgnoreConfigurable
    static TelemetryManager telemetryM;

    @Override
    public void init() {

        t = new Transfer(hardwareMap);
        s = new Shooter(hardwareMap, t);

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
        s.setCompression(SIDE.LEFT, 0.5);
        s.setCompression(SIDE.RIGHT, 0.5);
    }


}
