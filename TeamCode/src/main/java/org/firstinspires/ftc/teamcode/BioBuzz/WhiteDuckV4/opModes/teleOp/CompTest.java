package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.opModes.teleOp;

import com.acmerobotics.dashboard.canvas.Canvas;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commandGroups.AutoCollectCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commandGroups.ReverseCycleCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commandGroups.TransferCycleCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.chassis.DriveCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.chassis.ResetPose;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.flowerRamp.FlowerRampDown;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.flowerRamp.FlowerRampUp;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.shooter.ShooterAutoVelocityCommand;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.shooter.ShooterManualVelocityCommand;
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

@TeleOp
public class CompTest extends CommandOpMode{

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
    private OpModeStorage opModeStorage;


    // Commands
    private DriveCommand driveCommand;


    @Override
    public void initialize(){
        super.reset();

        // Controllers
        GamepadEx driver = new GamepadEx(gamepad1);
        GamepadEx operator = new GamepadEx(gamepad2);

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
        turret = new Turret(hardwareMap, false);

        intake.setPollenSensor(pollenSensor);
        indexer.setPollenSensor(pollenSensor);

        targetingSystem = new TargetingSystem(chassis);
        ShooterTable shooterTable = new ShooterTable();

        shooter.setTargetingSystemAndShooterTable(targetingSystem, shooterTable);
        turret.setTargetingSystem(targetingSystem);

        // Pose
        opModeStorage = new OpModeStorage();

        chassis.setPose(opModeStorage.getAutonomousEndPose());

        // Commands
        driveCommand = new DriveCommand(
                chassis,
                () -> driver.getLeftY(),
                () -> -driver.getLeftX(),
                () -> -driver.getRightX()
        );

        chassis.setDefaultCommand(driveCommand);

        driver.getGamepadButton(GamepadKeys.Button.TOUCHPAD).whenPressed(new ResetPose(chassis));

        driver.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(new InstantCommand(() -> driveCommand.toggleFieldCentric()));
        driver.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).whenPressed(new InstantCommand(() -> driveCommand.toggleHold()));

        operator.getGamepadButton(GamepadKeys.Button.DPAD_UP).whenPressed(new FlowerRampUp(flowerRamp));
        operator.getGamepadButton(GamepadKeys.Button.DPAD_DOWN).whenPressed(new FlowerRampDown(flowerRamp));

        schedule(new AutoCollectCommand(intake, indexer, gate));

        driver.getGamepadButton(GamepadKeys.Button.B).whenPressed(new TransferCycleCommand(intake, indexer, gate));
        operator.getGamepadButton(GamepadKeys.Button.A).whenPressed(new ReverseCycleCommand(intake, indexer, gate));

        operator.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).toggleWhenPressed(new TurretAutoAimCommand(turret), new TurretRecentralizeCommand(turret));
        operator.getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER).toggleWhenPressed(new ShooterAutoVelocityCommand(shooter), new ShooterManualVelocityCommand(shooter, () -> 1600));

        operator.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).whenPressed(new ShooterStopCommand(shooter));
    }

    @Override
    public void run(){
        super.run();

        if(pollenSensor.isIndexerFull()){
            gamepad1.rumble(1.0, 1.0, -1);
            gamepad2.rumble(1.0, 1.0, -1);
            gamepad1.setLedColor(0, 0, 255, -1);
            gamepad2.setLedColor(0, 0, 255, -1);
        }else{
            gamepad1.stopRumble();
            gamepad2.stopRumble();
            gamepad1.setLedColor(255, 0, 0, -1);
            gamepad2.setLedColor(255, 0, 0, -1);
        }

        // Telemetry
        telemetry.addLine("========== CHASSIS ==========");
        telemetry.addData("Field Centric", driveCommand.isFieldCentric() ? "ON" : "OFF");
        telemetry.addData("Hold Mode", driveCommand.isHoldEnabled() ? "ON" : "OFF");
        telemetry.addData("startAutoPose", opModeStorage.getAutonomousStartPose());
        telemetry.addData("endAutoPose", opModeStorage.getAutonomousEndPose());
        telemetry.addData("Type", gamepad1.type());
        telemetry.addData("Robocol", gamepad1.getRobocolMsgType());
        telemetry.addData("User", gamepad1.getUser());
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

        // ==========================================================
        // TUDO ISSO AQUI DENTRO DO run() (PARA RODAR A CADA CICLO):
        // ==========================================================
        TelemetryPacket packet = new TelemetryPacket();
        Canvas fieldOverlay = packet.fieldOverlay();

        double robotX = chassis.getPose().x();
        double robotY = chassis.getPose().y();

        double dashX = 72 - robotX;
        double dashY = 72 - robotY;

        double robotHeading = chassis.getPose().heading();
        double robotRadius = 8.0;


        fieldOverlay.drawImage("/images/biobuzz.png", 0, 0, 144, 144);
        fieldOverlay.setRotation(-Math.toRadians(180));
        fieldOverlay.setStroke("#3F51B5");
        fieldOverlay.setStrokeWidth(1);
        fieldOverlay.strokeCircle(dashX, dashY, robotRadius);

        fieldOverlay.strokeLine(
                dashX,
                dashY,
                dashX + robotRadius * Math.cos(robotHeading + Math.toRadians(180)),
                dashY + robotRadius * Math.sin(robotHeading + Math.toRadians(180))
        );

        FtcDashboard.getInstance().sendTelemetryPacket(packet);

        telemetry.update();
    }
}
