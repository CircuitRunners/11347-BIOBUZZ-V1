package org.firstinspires.ftc.teamcode.Subsystems.Subclasses;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

public class ShooterVelocityControllerLF {

    // ==== Measured FF constants ====
    private double K_V = 0.000185;
    private double K_S = 0.247816;

    // ==== Hardware / params ====
    private final DcMotorEx leader;   // has encoder
    private final DcMotorEx follower; // no encoder needed
    private final VoltageSensor vSensor;
    private final double ticksPerRev;
    private final double nominalVolt;

    // ==== PID gains (start with P only, then tune I and D) ====
    private double Kp = 0.0015;
    private double Ki = 0.0000;
    private double Kd = 0.0000;

    // ==== Optional bang-bang assist ====
    // When actualRpm is below (targetRpm - bangBangThreshold), command full power (1.0) for faster spin-up
    private double bangBangThreshold = 0.0; // set > 0 (e.g., 150.0 RPM) to enable

    // ==== I-term guards ====
    private double iZoneRpm   = 500.0;
    private double iMaxAbs    = 0.25;
    private double leakPerSec = 0.08;
    private double satMargin  = 0.02;

    // ==== D low-pass filter ====
    private double dCutHz = 12.0;

    // ==== State ====
    private final ElapsedTime timer = new ElapsedTime();
    private double lastTimeS = 0.0;
    private double lastActualRpm = 0.0;
    private double dActualFilt = 0.0;
    private double iTerm = 0.0;
    private double targetRpm = 0.0;
    private double lastFf = 0.0;
    private double lastPower = 0.0;

    public ShooterVelocityControllerLF(
            DcMotorEx leader,
            DcMotorEx follower,
            VoltageSensor vSensor,
            double ticksPerRev,
            double nominalVolt
    ) {
        this(leader, follower, vSensor, ticksPerRev, nominalVolt,
                0.000185, 0.247816, 0.0015, 0.0, 0.0, 0.0);
    }

    public ShooterVelocityControllerLF(
            DcMotorEx leader,
            DcMotorEx follower,
            VoltageSensor vSensor,
            double ticksPerRev,
            double nominalVolt,
            double kV,
            double kS,
            double Kp,
            double Ki,
            double Kd,
            double initialBB
    ) {
        this.leader = leader;
        this.follower = follower;
        this.vSensor = vSensor;
        this.ticksPerRev = ticksPerRev;
        this.nominalVolt = nominalVolt;
        this.K_V = kV;
        this.K_S = kS;
        this.Kp = Kp;
        this.Ki = Ki;
        this.Kd = Kd;
        this.bangBangThreshold = Math.max(0.0, initialBB);
    }

    public ShooterVelocityControllerLF setGains(double kp, double ki, double kd, double kv, double ks) {
        this.Kp = kp;
        this.Ki = ki;
        this.Kd = kd;
        this.K_V = kv;
        this.K_S = ks;
        return this;
    }

    public ShooterVelocityControllerLF setBangBangThreshold(double thresholdRpm) {
        this.bangBangThreshold = Math.max(0.0, thresholdRpm);
        return this;
    }

    public ShooterVelocityControllerLF setIZone(double rpm) { this.iZoneRpm = rpm; return this; }
    public ShooterVelocityControllerLF setIMax(double iMax) { this.iMaxAbs = iMax; return this; }
    public ShooterVelocityControllerLF setLeak(double leak) { this.leakPerSec = leak; return this; }
    public ShooterVelocityControllerLF setSatMargin(double m) { this.satMargin = m; return this; }
    public ShooterVelocityControllerLF setDCutHz(double hz) { this.dCutHz = hz; return this; }

    public void start() {
        leader.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        leader.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        follower.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Match follower direction from your sweep test
        follower.setDirection(DcMotorSimple.Direction.REVERSE);

        leader.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        follower.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        iTerm = 0.0;
        dActualFilt = 0.0;
        lastActualRpm = 0.0;
        lastFf = 0.0;
        lastPower = 0.0;

        timer.reset();
        lastTimeS = timer.seconds();
    }

    public void setTargetRpm(double rpm) {
        targetRpm = Math.max(0.0, rpm);
    }

    /** Call every loop (~10–20ms); returns applied motor power [0.0 .. 1.0]. */
    public double update() {
        double now = timer.seconds();
        double dt = now - lastTimeS;
        lastTimeS = now;
        if (dt <= 0.0) dt = 0.01;

        double ticksPerSec = leader.getVelocity();
        double actualRpm = ticksPerSec * 60.0 / ticksPerRev;

        double dActual = (actualRpm - lastActualRpm) / dt;
        lastActualRpm = actualRpm;

        double vBatt = (vSensor != null) ? vSensor.getVoltage() : nominalVolt;
        double safeVBatt = Math.max(1e-6, vBatt);

        if (targetRpm <= 0.0) {
            iTerm *= Math.max(0.0, 1.0 - leakPerSec * dt);
            dActualFilt = 0.0;
            lastFf = 0.0;
            lastPower = 0.0;
            leader.setPower(0.0);
            follower.setPower(0.0);
            return 0.0;
        }

        double ff = (K_V * targetRpm + K_S) * (nominalVolt / safeVBatt);
        lastFf = ff;

        double err = targetRpm - actualRpm;
        double pTerm = Kp * err;

        double RC = 1.0 / (2.0 * Math.PI * Math.max(0.1, dCutHz));
        double alpha = dt / (RC + dt);
        dActualFilt += alpha * (dActual - dActualFilt);
        double dTerm = -Kd * dActualFilt;

        double unconstrained = ff + pTerm + iTerm + dTerm;
        boolean satHi = unconstrained > (1.0 - satMargin);
        boolean satLo = unconstrained < (0.0 + satMargin);
        boolean allowI = Math.abs(err) < iZoneRpm && !satHi && !satLo;

        if (allowI) {
            iTerm += Ki * err * dt;
            iTerm = clamp(iTerm, -iMaxAbs, iMaxAbs);
        } else {
            iTerm *= Math.max(0.0, 1.0 - leakPerSec * dt);
        }

        double power = clamp(ff + pTerm + iTerm + dTerm, 0.0, 1.0);

        // Optional bang-bang boost when far below target RPM
        if (bangBangThreshold > 0.0 && err > bangBangThreshold) {
            power = 1.0;
            iTerm *= Math.max(0.0, 1.0 - leakPerSec * dt);
        }

        lastPower = power;
        leader.setPower(power);
        follower.setPower(power);
        return power;
    }

    public void stop() {
        targetRpm = 0.0;
        iTerm = 0.0;
        lastFf = 0.0;
        lastPower = 0.0;
        leader.setPower(0.0);
        follower.setPower(0.0);
    }

    public double getActualRpm() { return lastActualRpm; }
    public double getTargetRpm() { return targetRpm; }
    public double getFf() { return lastFf; }
    public double getPower() { return lastPower; }
    public double getBatt() { return (vSensor != null) ? vSensor.getVoltage() : nominalVolt; }
    public int getCurrentPos() { return leader.getCurrentPosition(); }

    private static double clamp(double x, double lo, double hi) {
        return (x < lo) ? lo : (x > hi) ? hi : x;
    }
}