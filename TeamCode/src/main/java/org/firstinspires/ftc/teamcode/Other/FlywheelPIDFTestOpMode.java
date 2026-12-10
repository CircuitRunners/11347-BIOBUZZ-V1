package org.firstinspires.ftc.teamcode.Other;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Main.hardwareMappings;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterLeaderFollower;
import org.firstinspires.ftc.teamcode.Subsystems.Subclasses.FlywheelPIDFController;
import org.firstinspires.ftc.teamcode.Subsystems.Subclasses.ShooterVelocityControllerLF;
import org.firstinspires.ftc.teamcode.Subsystems.Transfer;
import org.firstinspires.ftc.teamcode.Util.enums.GAMEPIECE;
import org.firstinspires.ftc.teamcode.Util.enums.SIDE;

@TeleOp(name = "Flywheel PIDF Test", group = "Calibration")
public class FlywheelPIDFTestOpMode extends LinearOpMode {

    // Match the exact TICKS_PER_REV used when fitting K_V and K_S
    private static final double TICKS_PER_REV = 28.0;
    private static final double NOMINAL_VOLTAGE = 12.0;

    // Start with P-only tuning (kI = 0, kD = 0), then tune kD and kI
    private static final double K_V = 0.000188;
    private static final double K_S = 0.203482;
    private static final double K_P = 0.0015;
    private static final double K_I = 0.0;
    private static final double K_D = 0.0;
    public double compression = 0.5;
    Transfer transfer;
    ShooterLeaderFollower shooter;

    private static final double[] PRESET_RPMS = {0.0, 3100.0};

    @Override
    public void runOpMode() {
        DcMotorEx leader = hardwareMap.get(DcMotorEx.class, hardwareMappings.leftShooterMotor);
        DcMotorEx follower = hardwareMap.get(DcMotorEx.class, hardwareMappings.rightShooterMotor);

        transfer = new Transfer(hardwareMap);
        shooter = new ShooterLeaderFollower(hardwareMap, transfer);
        VoltageSensor voltageSensor = hardwareMap.voltageSensor.iterator().hasNext()
                ? hardwareMap.voltageSensor.iterator().next()
                : null;

        FlywheelPIDFController.Gains gains = new FlywheelPIDFController.Gains(
                K_V, K_S, K_P, K_I, K_D
        );

        FlywheelPIDFController controller = new FlywheelPIDFController(
                leader, follower, voltageSensor, TICKS_PER_REV, NOMINAL_VOLTAGE, gains
        );

        // Optional: set > 0 (e.g. 200.0) if you want full-power spin-up assist when far below target
        controller.setBangBangErrorRpm(0.0);

        // Optional: set > 0 (e.g. 5000.0) to ramp target RPM smoothly instead of instant steps
        controller.setMaxTargetAccelRpmPerSec(0.0);

        controller.initialize();

        int presetIndex = 0;
        double targetRpm = PRESET_RPMS[presetIndex];

        boolean prevDpadUp = false;
        boolean prevDpadDown = false;
        boolean prevA = false;
        boolean prevB = false;

        ElapsedTime loopTimer = new ElapsedTime();

        telemetry.addLine("Flywheel PIDF Test Ready");
        telemetry.addLine("D-Pad Up/Down: +/- 50 RPM | A: Next Preset | B: Stop (0 RPM)");
        telemetry.update();

        waitForStart();
        controller.resetState();
        loopTimer.reset();

        while (opModeIsActive() && !isStopRequested()) {

            if(gamepad1.dpadLeftWasPressed()){
                compression -= 0.01;
            }
            if(gamepad1.dpadRightWasPressed()){
                compression += 0.01;
            }

            transfer.blockerState(SIDE.LEFT, true);
            transfer.blockerState(SIDE.RIGHT, true);
            boolean dpadUp = gamepad1.dpad_up;
            boolean dpadDown = gamepad1.dpad_down;
            boolean aPressed = gamepad1.a;
            boolean bPressed = gamepad1.b;

            if (dpadUp && !prevDpadUp) {
                targetRpm = Math.max(0.0, targetRpm + 50.0);
            }
            if (dpadDown && !prevDpadDown) {
                targetRpm = Math.max(0.0, targetRpm - 50.0);
            }
            if (aPressed && !prevA) {
                presetIndex = (presetIndex + 1) % PRESET_RPMS.length;
                targetRpm = PRESET_RPMS[presetIndex];
            }
            if (bPressed && !prevB) {
                presetIndex = 0;
                targetRpm = 0.0;
            }

            //   shooter.setCompression(SIDE.LEFT, compression);
            shooter.setCompression(SIDE.RIGHT, compression);

            if (gamepad1.right_trigger > 0.5) {
                transfer.transferTransferOn();
            } else {
                transfer.transferStop();
            }

            prevDpadUp = dpadUp;
            prevDpadDown = dpadDown;
            prevA = aPressed;
            prevB = bPressed;

            controller.setTargetRpm(targetRpm);
            double output = controller.step();

            double loopMs = loopTimer.milliseconds();
            loopTimer.reset();

            telemetry.addData("Target RPM", "%.1f", controller.getActiveTargetRpm());
            telemetry.addData("Actual RPM", "%.1f", controller.getCurrentRpm());
            telemetry.addData("Error RPM", "%.1f", controller.getErrorRpm());
            telemetry.addData("Compression", compression);
            telemetry.addData("Output [0..1]", "%.3f", output);
            telemetry.addData("Terms", "FF=%.3f | P=%.3f | I=%.3f | D=%.3f",
                    controller.getLastFeedforward(),
                    controller.getLastP(),
                    controller.getLastI(),
                    controller.getLastD());
            telemetry.addData("vBatt / Loop", "%.2fV | %.1f ms",
                    controller.getLastVoltage(), loopMs);
            telemetry.update();

            sleep(10);
        }

        controller.stop();
    }
}
