package org.firstinspires.ftc.teamcode.Subsystems.Subclasses;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

public class FlywheelPIDFController {

    public static class Gains {
        public double kV = 0.000185;
        public double kS = 0.247816;
        public double kP = 0.0015;
        public double kI = 0.0;
        public double kD = 0.0;

        public Gains() {}

        public Gains(double kV, double kS, double kP, double kI, double kD) {
            this.kV = kV;
            this.kS = kS;
            this.kP = kP;
            this.kI = kI;
            this.kD = kD;
        }
    }

    private final DcMotorEx leader;
    private final DcMotorEx follower;
    private final VoltageSensor voltageSensor;
    private final double ticksPerRev;
    private final double nominalVoltage;

    private Gains gains;

    // Optional spin-up / recovery assist & target smoothing
    private double bangBangErrorRpm = 0.0;      // 0 = disabled; e.g. 200.0 = full power if error > 200 RPM
    private double maxTargetAccelRpmPerSec = 0.0; // 0 = instant step; e.g. 4000.0 = smooth setpoint ramp

    // Integral & derivative safeguards
    private double integralLimit = 0.20;
    private double integralZoneRpm = 400.0;
    private double derivativeFilterHz = 15.0;

    // Runtime state
    private final ElapsedTime clock = new ElapsedTime();
    private double prevTimeSec = 0.0;
    private double requestedTargetRpm = 0.0;
    private double activeTargetRpm = 0.0;
    private double currentRpm = 0.0;
    private double prevRpm = 0.0;
    private double filteredRpmRate = 0.0;
    private double integralSum = 0.0;

    // Last loop diagnostics
    private double lastFeedforward = 0.0;
    private double lastP = 0.0;
    private double lastI = 0.0;
    private double lastD = 0.0;
    private double lastOutput = 0.0;
    private double lastVoltage = 12.0;

    public FlywheelPIDFController(
            DcMotorEx leader,
            DcMotorEx follower,
            VoltageSensor voltageSensor,
            double ticksPerRev,
            double nominalVoltage,
            Gains initialGains
    ) {
        this.leader = leader;
        this.follower = follower;
        this.voltageSensor = voltageSensor;
        this.ticksPerRev = ticksPerRev;
        this.nominalVoltage = nominalVoltage;
        this.gains = (initialGains != null) ? initialGains : new Gains();
    }

    public void initialize() {
        leader.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        leader.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        follower.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        follower.setDirection(DcMotorSimple.Direction.REVERSE);

        leader.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        follower.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        resetState();
    }

    public void resetState() {
        requestedTargetRpm = 0.0;
        activeTargetRpm = 0.0;
        currentRpm = 0.0;
        prevRpm = 0.0;
        filteredRpmRate = 0.0;
        integralSum = 0.0;

        lastFeedforward = 0.0;
        lastP = 0.0;
        lastI = 0.0;
        lastD = 0.0;
        lastOutput = 0.0;

        clock.reset();
        prevTimeSec = clock.seconds();
    }

    public void setGains(Gains newGains) {
        if (newGains != null) {
            this.gains = newGains;
        }
    }

    public void setTargetRpm(double targetRpm) {
        this.requestedTargetRpm = Math.max(0.0, targetRpm);
    }

    public void setBangBangErrorRpm(double errorRpm) {
        this.bangBangErrorRpm = Math.max(0.0, errorRpm);
    }

    public void setMaxTargetAccelRpmPerSec(double accelRpmPerSec) {
        this.maxTargetAccelRpmPerSec = Math.max(0.0, accelRpmPerSec);
    }

    public void setIntegralConfig(double maxIntegralOutput, double activeZoneRpm) {
        this.integralLimit = Math.max(0.0, maxIntegralOutput);
        this.integralZoneRpm = Math.max(0.0, activeZoneRpm);
    }

    public void setDerivativeFilterHz(double cutoffHz) {
        this.derivativeFilterHz = Math.max(0.5, cutoffHz);
    }

    /**
     * Advances the control loop by one cycle and applies motor power [0.0 .. 1.0].
     * Call once per loop iteration.
     */
    public double step() {
        double now = clock.seconds();
        double dt = now - prevTimeSec;
        prevTimeSec = now;
        if (dt <= 1e-5 || dt > 0.25) {
            dt = 0.01;
        }

        // 1. Read measured flywheel speed in RPM
        double ticksPerSec = leader.getVelocity();
        currentRpm = (ticksPerSec * 60.0) / ticksPerRev;

        // 2. Read battery voltage for feedforward normalization
        lastVoltage = (voltageSensor != null) ? Math.max(1.0, voltageSensor.getVoltage()) : nominalVoltage;
        double voltageScale = nominalVoltage / lastVoltage;

        // 3. If target is zero, spin down cleanly and clear integrator
        if (requestedTargetRpm <= 0.0) {
            activeTargetRpm = 0.0;
            integralSum = 0.0;
            filteredRpmRate = 0.0;
            prevRpm = currentRpm;
            lastFeedforward = 0.0;
            lastP = 0.0;
            lastI = 0.0;
            lastD = 0.0;
            lastOutput = 0.0;
            applyPower(0.0);
            return 0.0;
        }

        // 4. Optional target ramp limiting
        if (maxTargetAccelRpmPerSec > 0.0) {
            double maxStep = maxTargetAccelRpmPerSec * dt;
            double deltaTarget = requestedTargetRpm - activeTargetRpm;
            activeTargetRpm += clamp(deltaTarget, -maxStep, maxStep);
        } else {
            activeTargetRpm = requestedTargetRpm;
        }

        // 5. Feedforward term
        lastFeedforward = (gains.kV * activeTargetRpm + gains.kS) * voltageScale;

        // 6. Velocity error & P term
        double error = activeTargetRpm - currentRpm;
        lastP = gains.kP * error;

        // 7. Filtered D term on measured RPM (avoids derivative kick on setpoint steps)
        double rawRpmRate = (currentRpm - prevRpm) / dt;
        prevRpm = currentRpm;
        double rc = 1.0 / (2.0 * Math.PI * derivativeFilterHz);
        double alpha = dt / (rc + dt);
        filteredRpmRate += alpha * (rawRpmRate - filteredRpmRate);
        lastD = -gains.kD * filteredRpmRate;

        // 8. I term with zone gating, saturation check, and clamping
        double preIntegralCmd = lastFeedforward + lastP + lastD;
        boolean nearTarget = Math.abs(error) <= integralZoneRpm;
        boolean notSaturated = preIntegralCmd > 0.02 && preIntegralCmd < 0.98;

        if (gains.kI > 0.0 && nearTarget && notSaturated) {
            integralSum += gains.kI * error * dt;
            integralSum = clamp(integralSum, -integralLimit, integralLimit);
        } else if (!nearTarget) {
            integralSum *= Math.max(0.0, 1.0 - 2.0 * dt);
        }
        lastI = integralSum;

        // 9. Final motor command (with optional bang-bang assist when far below target)
        double command;
        if (bangBangErrorRpm > 0.0 && error > bangBangErrorRpm) {
            command = 1.0;
            integralSum = 0.0;
            lastI = 0.0;
        } else {
            command = clamp(preIntegralCmd + lastI, 0.0, 1.0);
        }

        lastOutput = command;
        applyPower(command);
        return command;
    }

    public void stop() {
        setTargetRpm(0.0);
        step();
    }

    private void applyPower(double power) {
        leader.setPower(power);
        follower.setPower(power);
    }

    private static double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }

    // Telemetry / diagnostic getters
    public double getCurrentRpm() { return currentRpm; }
    public double getRequestedTargetRpm() { return requestedTargetRpm; }
    public double getActiveTargetRpm() { return activeTargetRpm; }
    public double getErrorRpm() { return activeTargetRpm - currentRpm; }
    public double getLastFeedforward() { return lastFeedforward; }
    public double getLastP() { return lastP; }
    public double getLastI() { return lastI; }
    public double getLastD() { return lastD; }
    public double getLastOutput() { return lastOutput; }
    public double getLastVoltage() { return lastVoltage; }
}