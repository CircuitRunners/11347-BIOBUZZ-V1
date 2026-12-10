package org.firstinspires.ftc.teamcode.Other;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Main.hardwareMappings;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@TeleOp(name = "Shooter KV/KS Sweep", group = "Calibration")
public class ShooterCharacterizationOpMode extends LinearOpMode {

    // Adjust to match your hardware setup
    private static final double TICKS_PER_REV = 28.0; // e.g., GoBILDA 5203/5202 yellow jacket encoder shaft CPR
    private static final double NOMINAL_VOLT = 12.0;
    private static final double SETTLE_TIME_SEC = 2.5; // time to spin up and reach steady state
    private static final double[] POWER_STEPS = {0.25, 0.40, 0.55, 0.70, 0.85, 1.00};

    private static class Sample {
        final double power;
        final double vBatt;
        final double actualRpm;
        final double power12V;

        Sample(double power, double vBatt, double actualRpm, double power12V) {
            this.power = power;
            this.vBatt = vBatt;
            this.actualRpm = actualRpm;
            this.power12V = power12V;
        }
    }

    @Override
    public void runOpMode() {
        DcMotorEx leader = hardwareMap.get(DcMotorEx.class, hardwareMappings.leftShooterMotor);
        DcMotorEx follower = hardwareMap.get(DcMotorEx.class, hardwareMappings.rightShooterMotor);
        follower.setDirection(DcMotorSimple.Direction.REVERSE);
        VoltageSensor vSensor = hardwareMap.voltageSensor.iterator().hasNext()
                ? hardwareMap.voltageSensor.iterator().next()
                : null;

        leader.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        leader.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        follower.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Coast is often smoother when observing coast-down/settling, or BRAKE if preferred
        leader.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        follower.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Uncomment if your motors spin backward relative to desired shooter direction:
        // leader.setDirection(DcMotorSimple.Direction.REVERSE);
        // follower.setDirection(DcMotorSimple.Direction.REVERSE);

        List<Sample> samples = new ArrayList<>();
        ElapsedTime stepTimer = new ElapsedTime();

        telemetry.addLine("Ready: Shooter KV/KS Characterization");
        telemetry.addLine("Press PLAY to run power sweep. Keep hands/game pieces clear.");
        telemetry.update();

        waitForStart();

        for (double pwr : POWER_STEPS) {
            if (!opModeIsActive() || isStopRequested()) break;

            leader.setPower(pwr);
            follower.setPower(pwr);
            stepTimer.reset();

            while (opModeIsActive() && !isStopRequested() && stepTimer.seconds() < SETTLE_TIME_SEC) {
                double ticksPerSec = leader.getVelocity();
                double rpm = ticksPerSec * 60.0 / TICKS_PER_REV;
                double vBatt = (vSensor != null) ? vSensor.getVoltage() : NOMINAL_VOLT;

                telemetry.addData("Status", "Settling at power %.2f", pwr);
                telemetry.addData("Elapsed (s)", "%.2f / %.2f", stepTimer.seconds(), SETTLE_TIME_SEC);
                telemetry.addData("Actual RPM", "%.1f", rpm);
                telemetry.addData("vBatt (V)", "%.2f", vBatt);
                telemetry.update();
                sleep(20);
            }

            if (!opModeIsActive() || isStopRequested()) break;

            // Average a few quick readings at the end of the window to reduce encoder velocity noise
            double rpmSum = 0.0;
            double vSum = 0.0;
            int count = 5;
            for (int i = 0; i < count; i++) {
                double ticksPerSec = leader.getVelocity();
                rpmSum += ticksPerSec * 60.0 / TICKS_PER_REV;
                vSum += (vSensor != null) ? vSensor.getVoltage() : NOMINAL_VOLT;
                sleep(15);
            }

            double avgRpm = rpmSum / count;
            double avgVBatt = vSum / count;
            double power12V = pwr * (avgVBatt / NOMINAL_VOLT);
            samples.add(new Sample(pwr, avgVBatt, avgRpm, power12V));
        }

        // Stop motors after sweep
        leader.setPower(0.0);
        follower.setPower(0.0);

        // Display recorded steady-state table until OpMode stops
        while (opModeIsActive() && !isStopRequested()) {
            telemetry.addLine("Sweep complete! Copy CSV lines below:");
            telemetry.addLine("power,vBatt,actualRpm,power12V");
            for (Sample s : samples) {
                telemetry.addLine(String.format(
                        Locale.US, "%.3f,%.2f,%.2f,%.4f",
                        s.power, s.vBatt, s.actualRpm, s.power12V
                ));
            }
            telemetry.update();
            sleep(100);
        }
    }
}