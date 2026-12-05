//package org.firstinspires.ftc.teamcode.Main.Autos.Subclasses;
//
//import static com.pedropathing.ivy.groups.Groups.sequential;
//import static com.pedropathing.ivy.pedro.PedroCommands.follow;
//
//import com.pedropathing.follower.Follower;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//
//import org.firstinspires.ftc.teamcode.Main.Autos.paths.autoAssumeMiss;
//import org.firstinspires.ftc.teamcode.Main.Autos.paths.autoFull;
//import org.firstinspires.ftc.teamcode.Main.Autos.paths.autoPark;
//import org.firstinspires.ftc.teamcode.Main.Autos.paths.autoPartial;
//import org.firstinspires.ftc.teamcode.Subsystems.Flower;
//import org.firstinspires.ftc.teamcode.Subsystems.Shooter;
//import org.firstinspires.ftc.teamcode.Subsystems.Transfer;
//
//import java.util.HashMap;
//
//public class AutoSelector {
//    Follower follower;
//    HashMap<Paths, String> descriptions = new HashMap<>();
//    AutoCommands commands;
//    public enum Paths {
//        ASSUME_MISS,
//        FULL_AUTO,
//        PARTIAL,
//        PARK_ONLY
//    }
//
//    public AutoSelector(Follower follower, Shooter shooter, Transfer transfer, Flower flower){
//        descriptions.put(Paths.ASSUME_MISS, "Assumes the first inital shot will miss atleast 2");
//        descriptions.put(Paths.FULL_AUTO, "Full Auto");
//        descriptions.put(Paths.PARTIAL, "Partial Auto");
//        descriptions.put(Paths.PARK_ONLY, "Park Only");
//
//        commands = new AutoCommands(shooter, transfer, flower);
//        this.follower = follower;
//    }
//
//    public Paths[] getPaths(){
//        return Paths.values();
//    }
//    public String getDescription(Paths path){
//        return descriptions.get(path);
//    }
//
//    public Object[] getPath(Paths path) {
//        switch (path) {
//            case ASSUME_MISS:
//                autoAssumeMiss paths_assumeMiss = new autoAssumeMiss();
//                return new Object[]{
//                        paths_assumeMiss.start,
//                        sequential(
//                                follow(follower, paths_assumeMiss.startpostoshootpos()),
//                                commands.shoot(),
//                                follow(follower, paths_assumeMiss.shootposto4intake()),
//                                commands.transferOn(),
//                                follow(follower, paths_assumeMiss.path34intaketoengage()),
//                                follow(follower, paths_assumeMiss.enagagetoshoot()),
//                                commands.transferStop(),
//                                follow(follower, paths_assumeMiss.shoottoflower()),
//                                commands.flowerDown(),
//                                commands.transferOn(),
//                                follow(follower, paths_assumeMiss.flowerproc()),
//                                follow(follower, paths_assumeMiss.penStroke()),
//                                follow(follower, paths_assumeMiss.flowerback()),
//                                commands.flowerUp(),
//                                commands.transferStop(),
//                                follow(follower, paths_assumeMiss.flowertotilted()),
//                                commands.shoot(),
//                                follow(follower, paths_assumeMiss.path10())
//                        )
//                };
//            case FULL_AUTO: {
//                autoFull paths = new autoFull();
//                return new Object[]{
//                        paths.start,
//                        sequential(
//                                follow(follower, paths.path1()),
//                                commands.flowerDown(),
//                                follow(follower, paths.path2())
//                        )
//                };
//            }
//            case PARTIAL: {
//                autoPartial paths = new autoPartial();
//                return new Object[]{
//                        paths.start,
//                        sequential(
//                                follow(follower, paths.path1())
//                        )
//                };
//            }
//            case PARK_ONLY: {
//                autoPark paths = new autoPark();
//                return new Object[]{
//                        paths.start,
//                        sequential(
//                                follow(follower, paths.path1())
//                        )
//                };
//            }
//            default: {
//                return null;
//            }
//        }
//    }
//
//    public Shooter getShooter(){
//        return commands.getShooter();
//    }
//    public Transfer getTransfer(){return commands.getTransfer();}
//}
