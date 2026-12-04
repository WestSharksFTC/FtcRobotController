package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.opModes.autonomous;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Velocity;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.command.WaitUntilCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;
import com.seattlesolvers.solverslib.util.TelemetryData;

import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commandGroups.ReverseCycleCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commandGroups.TransferCycleCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.flowerRamp.FlowerRampDown;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.flowerRamp.FlowerRampUp;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.indexer.IndexerStop;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.intake.IntakeStop;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.shooter.ShooterAutoVelocityCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.shooter.ShooterStopCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.turret.TurretAutoAimCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.turret.TurretRecentralizeCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.chassis.Chassis;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.flowerRamp.FlowerRamp;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.gate.Gate;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.indexer.Indexer;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.intake.Intake;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.pollenSensor.PollenSensor;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.shooter.Shooter;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.shooter.ShooterTable;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.turret.Turret;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.targeting.TargetingSystem;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.utils.OpModeStorage;

@Autonomous
public class AutonomousMid extends CommandOpMode{

    // Follower
    private Follower follower;
    private AutonomousPoses autonomousPoses;
    private OpModeStorage opModeStorage;

    // Subsystems
    private Chassis chassis;
    private FlowerRamp flowerRamp;
    private Gate gate;
    private Intake intake;
    private Indexer indexer;
    private PollenSensor pollenSensor;
    private Shooter shooter;
    private Turret turret;
    private TargetingSystem targetingSystem;


    @Override
    public void initialize() {
        super.reset();

        // Telemetry
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        // Subsystems
        chassis = new Chassis(hardwareMap);
        flowerRamp = new FlowerRamp(hardwareMap);
        gate = new Gate(hardwareMap);
        intake = new Intake(hardwareMap);
        indexer = new Indexer(hardwareMap);
        pollenSensor = new PollenSensor(hardwareMap);
        shooter = new Shooter(hardwareMap);
        turret = new Turret(hardwareMap, true);

        intake.setPollenSensor(pollenSensor);
        indexer.setPollenSensor(pollenSensor);

        targetingSystem = new TargetingSystem(chassis);
        ShooterTable shooterTable = new ShooterTable();

        turret.setTargetingSystem(targetingSystem);
        shooter.setTargetingSystemAndShooterTable(targetingSystem, shooterTable);

        autonomousPoses = new AutonomousPoses();
        opModeStorage = new OpModeStorage();
        follower = chassis.getFollower();
        follower.setPose(opModeStorage.getAutonomousStartPose());

        schedule(autoRoutine());
    }

    @Override
    public void run(){
        super.run();

        opModeStorage.setAutonomousEndPose(chassis.getPose());

        // Telemetry
        telemetry.addLine("========== CHASSIS ==========");
        telemetry.addData("startAutoPose", opModeStorage.getAutonomousStartPose());
        telemetry.addData("endAutoPose", opModeStorage.getAutonomousEndPose());
        chassis.addTelemetry(telemetry);
        telemetry.addLine();

        telemetry.addLine("========== FLOWER RAMP ==========");
        telemetry.addData("Flower Ramp State", flowerRamp.getState());
        telemetry.addLine();

        telemetry.addLine("========== INTAKE ==========");
        telemetry.addData("Intake State", intake.getState());
        telemetry.addLine();

        telemetry.addLine("========== POLLEN SENSOR ==========");
        pollenSensor.addTelemetry(telemetry);
        telemetry.addLine();

        telemetry.addLine("========== INDEXER ==========");
        telemetry.addData("Indexer State", indexer.getState());
        telemetry.addLine();

        telemetry.addLine("========== GATE ==========");
        telemetry.addData("Gate State", gate.getState());
        gate.addTelemetry(telemetry);
        telemetry.addLine();

        telemetry.addLine("========== TURRET ==========");
        telemetry.addData("Turret State", turret.getState());
        turret.addTelemetry(telemetry);
        telemetry.addLine();

        telemetry.addLine("========== SHOOTER ==========");
        telemetry.addData("Shooter State", shooter.getState());
        shooter.addTelemetry(telemetry);
        telemetry.addLine();

        telemetry.addLine("========== TARGETING SYSTEM ==========");
        targetingSystem.addTelemetry(telemetry);
        telemetry.addLine();

        telemetry.update();
    }

    private Command drive(Path path) {
        return new FollowPathCommand(follower, path).withTimeout(4000);
    }

    private Command shoot() {
        return new SequentialCommandGroup(
                new WaitUntilCommand(() -> shooter.isAtTargetVelocity() && turret.isAtTarget()).withTimeout(1500),
                new TransferCycleCommand(intake, indexer, gate)
        );
    }

    private Command collectUntilFull(long maxMs) {
        return new WaitUntilCommand(pollenSensor::isIndexerFull).withTimeout(maxMs);
    }

    private Command autoRoutine() {
        return new SequentialCommandGroup(
                new TurretAutoAimCommand(turret),
                new ShooterAutoVelocityCommand(shooter),
                shoot(),

                drive(autonomousPoses.shoot1PosToCollect1Pos()),
                collectUntilFull(2000),
                drive(autonomousPoses.collect1PosToShoot2Pos()),
                shoot(),

                new FlowerRampDown(flowerRamp),
                new ReverseCycleCommand(intake, indexer, gate),
                drive(autonomousPoses.shoot2PosToCollect2AndShoot3Pos()),
                shoot(),

                new ParallelCommandGroup(
                        new ReverseCycleCommand(intake, indexer, gate),
                        drive(autonomousPoses.shoot3PosToCollect3Pos())
                ),
                collectUntilFull(2000),
                drive(autonomousPoses.collect3PosToShoot4Pos()),
                shoot(),

                new ParallelCommandGroup(
                        new FlowerRampUp(flowerRamp),
                        new ReverseCycleCommand(intake, indexer, gate),
                        drive(autonomousPoses.shoot4PosToParkPos())
                ),

                new IntakeStop(intake),
                new IndexerStop(indexer),
                new ShooterStopCommand(shooter),
                new TurretRecentralizeCommand(turret)
        );
    }
}
