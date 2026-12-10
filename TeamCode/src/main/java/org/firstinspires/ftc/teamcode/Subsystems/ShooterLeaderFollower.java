package org.firstinspires.ftc.teamcode.Subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Main.hardwareMappings;
import org.firstinspires.ftc.teamcode.Subsystems.Subclasses.Queue;
import org.firstinspires.ftc.teamcode.Subsystems.Subclasses.QueueCommand;
import org.firstinspires.ftc.teamcode.Subsystems.Subclasses.ShooterVelocityController;
import org.firstinspires.ftc.teamcode.Subsystems.Subclasses.ShooterVelocityControllerLF;
import org.firstinspires.ftc.teamcode.Util.enums.COMMAND;
import org.firstinspires.ftc.teamcode.Util.enums.GAMEPIECE;
import org.firstinspires.ftc.teamcode.Util.enums.SIDE;

import java.util.function.BooleanSupplier;

@Configurable
public class ShooterLeaderFollower {
    private DcMotorEx leftShooterMotor;
    private DcMotorEx rightShooterMotor;
    private VoltageSensor voltageSensor;

    private ShooterVelocityControllerLF shooter;

    private Servo leftCompression;
    private Servo rightCompression;

    private Transfer transfer;
    private Queue queue;
    public static double kp = 0.002;
    public static double ki = 1.0E-5;
    public static double kd = 1.0E-5;
    public static double kv = 0.21;
    public static double ks = 0.000187;

    public static double pollenCompression = 0.80 ;
    public static double nectarCompression = 0.55;
    public static double spitCompression = 0.5;

    public static double pollenRPM = 2400.0;
    public static double nectarRPM = 2400.0;
    public static double primedRPM = 1800.0;
    public static double defaultRPM = 1800.0;
    private static final double GEAR_RATIO = 1.5;
    private double RPM = 0;
    private double leftRPM;
    private double rightRPM;
    public ShooterLeaderFollower(HardwareMap hardwareMap, Transfer transfer){
        leftShooterMotor = hardwareMap.get(DcMotorEx.class, hardwareMappings.leftShooterMotor);
        rightShooterMotor = hardwareMap.get(DcMotorEx.class, hardwareMappings.rightShooterMotor);
        rightShooterMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        voltageSensor = hardwareMap.voltageSensor.iterator().hasNext()
                ? hardwareMap.voltageSensor.iterator().next() : null;

        shooter = new ShooterVelocityControllerLF(leftShooterMotor, rightShooterMotor, voltageSensor, 42, 12.0, 1.85e-04, 0.1580, kp, ki, kd, 0.8);

        shooter.setGains(kp, ki, kd, kv, ks);

        shooter.start();

        leftCompression = hardwareMap.get(Servo.class, hardwareMappings.leftCompression);
        rightCompression = hardwareMap.get(Servo.class, hardwareMappings.rightCompression);

        this.transfer = transfer;
        //queue = new Queue(this, transfer);
    }

    public void tick(){
        shooter.update();
        //queue.tick();
    }

//    public BooleanSupplier queueClear(){
//        return queue.isEmpty();
//    }
//    public BooleanSupplier queueClear(SIDE side){
//        return queue.isEmpty(side);
//    }
//    public void shoot(SIDE side){
//        queue.generateQueue(transfer.determineShootOrder(), side);
//    }

    public void setCompression(SIDE side, GAMEPIECE gamepiece){
        Servo target = side.equals(SIDE.LEFT) ? leftCompression : rightCompression;
        target.setPosition(gamepiece.equals(GAMEPIECE.NECTAR) ? nectarCompression : pollenCompression);
    }

    public void setCompression(SIDE side, double compression){
        Servo target = side.equals(SIDE.LEFT) ? leftCompression : rightCompression;
        target.setPosition(compression);
    }
    public void setCompressionSpit(SIDE side){
        Servo target = side.equals(SIDE.LEFT) ? leftCompression : rightCompression;
        target.setPosition(spitCompression);
    }
    public void setTargetRPM(GAMEPIECE gamepiece) {
        double targetRPM = gamepiece.equals(GAMEPIECE.NECTAR) ? nectarRPM : gamepiece.equals(GAMEPIECE.POLLEN) ? pollenRPM : primedRPM;
        shooter.setTargetRpm(targetRPM * GEAR_RATIO);
    }
    public void setTargetRPMPrimed() {
        shooter.setTargetRpm(primedRPM * GEAR_RATIO);
    }
    public void setBangBangThreshold(double threshold) {
        shooter.setBangBangThreshold(threshold);
    }
    public void setTargetRPMDefault() {
        shooter.setTargetRpm(defaultRPM * GEAR_RATIO);
    }
    public void setAnyTargetRPM(double targetRPM) {
        shooter.setTargetRpm(targetRPM * GEAR_RATIO);
        RPM = targetRPM;
    }
    public double getCurrentRPM() {
        return shooter.getActualRpm() / GEAR_RATIO;
    }

    public double getTargetRPM() {
        return RPM;
    }
    public double getBatt(){return shooter.getBatt();};
    public double getff(){return shooter.getFf();};
    public double getCurrentPos(){return shooter.getCurrentPos();};
    public void setShooterGains() {
        shooter.setGains(kp, ki, kd, ks, kv);
    }
    public String telemetry(){
        return queue.telemetry();
    }

//    public void spit(){
//        queue.add(new QueueCommand(0.1, COMMAND.SPIT, SIDE.LEFT));
//        queue.add(new QueueCommand(0.1, COMMAND.SPIT, SIDE.RIGHT));
//        queue.add(new QueueCommand(0.8, COMMAND.ENGAGE, SIDE.LEFT));
//        queue.add(new QueueCommand(0.8, COMMAND.ENGAGE, SIDE.RIGHT));
//
//        queue.add(new QueueCommand(1.7, COMMAND.DISENGAGE, SIDE.LEFT));
//        queue.add(new QueueCommand(1.7, COMMAND.DISENGAGE, SIDE.RIGHT));
//        queue.add(new QueueCommand(1.7, COMMAND.SPIT_END, SIDE.LEFT));
//        queue.add(new QueueCommand(1.7, COMMAND.SPIT_END, SIDE.RIGHT));
//    }

}
