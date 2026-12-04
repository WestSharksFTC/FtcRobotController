package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.shooter;

import static org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.shooter.ShooterConstants.*;
import static org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.shooter.ShooterHardware.*;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.targeting.TargetingSystem;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.utils.MathUtils;

import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.controller.PIDFController;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.seattlesolvers.solverslib.util.TelemetryData;

public class Shooter extends SubsystemBase {
    private final DcMotorEx outtake;
    private final VoltageSensor batteryVoltageSensor;
    private TargetingSystem targetingSystem;
    private ShooterTable shooterTable;

    public enum State{
        AUTO_VELOCITY,
        MANUAL_VELOCITY,
        STOP
    }

    private State state = State.STOP;

    private double targetRPM = 0.0;
    private final PIDFController velocityController = new PIDFController(SHOOTER_KP, SHOOTER_KI, SHOOTER_KD, SHOOTER_KF);
    private double lastAppliedKF = SHOOTER_KF;
    private final ElapsedTime voltageTimer = new ElapsedTime();
    private double cachedVoltage = NOMINAL_VOLTAGE;

    public Shooter(HardwareMap hardwareMap) {
        outtake = hardwareMap.get(DcMotorEx.class, SHOOTER_MOTOR);
        batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();

        outtake.setDirection(DcMotorEx.Direction.FORWARD);
        outtake.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
        outtake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
    }

    public void setTargetingSystemAndShooterTable(TargetingSystem targetingSystem, ShooterTable shooterTable){
        this.targetingSystem = targetingSystem;
        this.shooterTable = shooterTable;
    }

    public void setState(State state){
        this.state = state;
        update();
    }

    public State getState(){
        return state;
    }

    public void update(){
        switch(state){
            case AUTO_VELOCITY:
                if(targetingSystem != null && shooterTable != null){
                    double distanceIN = targetingSystem.getTargetDistanceIN();
                    this.targetRPM = shooterTable.getShooterVelocity(distanceIN);
                    setVelocityRPM(targetRPM);
                }else{
                    stop();
                }
                break;
            case MANUAL_VELOCITY:
                setVelocityRPM(targetRPM);
                break;
            case STOP:
                stop();
                break;
        }
    }

    // Velocity Control
    public void setManualVelocity(double targetRPM) {
        this.targetRPM = Math.max(0.0, targetRPM);
        this.state = (this.targetRPM > 0.0) ? State.MANUAL_VELOCITY : State.STOP;
        if (this.state == State.STOP) {
            stop();
        }
    }

    private void setVelocityRPM(double targetRPM) {
        this.targetRPM = targetRPM;
        if (this.targetRPM <= 0.0) {
            stop();
            return;
        }

        velocityController.setSetPoint(MathUtils.rpmToTicksPerSecond(targetRPM, MOTOR_TICKS_PER_REV));
        double power = velocityController.calculate(getCurrentVelocityTicksPerSecond());
        outtake.setPower(Range.clip(power, 0.0, 1.0));
    }

    private void stop() {
        targetRPM = 0.0;
        velocityController.reset();
        outtake.setPower(0.0);
    }

    public boolean isAtTargetVelocity() {
        return targetRPM > 0.0 && Math.abs(getTargetVelocityRPM() - getCurrentVelocityRPM()) <= VELOCITY_TOLERANCE_RPM;
    }

    // State Read
    public double getCurrentVelocityTicksPerSecond(){
        return outtake.getVelocity();
    }

    public double getCurrentVelocityRPM(){
        return MathUtils.ticksPerSecondToRPM(getCurrentVelocityTicksPerSecond(), MOTOR_TICKS_PER_REV);
    }

    public double getTargetVelocityTicksPerSecond(){
        return MathUtils.rpmToTicksPerSecond(targetRPM, MOTOR_TICKS_PER_REV);
    }

    public double getTargetVelocityRPM(){
        return targetRPM;
    }

    public double getBatteryVoltage() {
        if (voltageTimer.milliseconds() > 500) {
            double v = batteryVoltageSensor.getVoltage();
            if (v > 0.0) cachedVoltage = v;
            voltageTimer.reset();
        }
        return cachedVoltage;
    }

    // PIDF Voltage Compensation
    private double calculateAdjustedKF() {
        double voltage = getBatteryVoltage();
        if (voltage <= 0.0) {
            return SHOOTER_KF;
        }
        double voltageScale = Range.clip(NOMINAL_VOLTAGE / voltage, 0.75, 1.25);
        return SHOOTER_KF * voltageScale;
    }

    private void updateVoltageCompensatedKF() {
        double adjustedKF = calculateAdjustedKF();
        if (Math.abs(adjustedKF - lastAppliedKF) > 1e-6) {
            velocityController.setF(adjustedKF);
            lastAppliedKF = adjustedKF;
        }
    }

    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Current RPM", getCurrentVelocityRPM());
        telemetry.addData("Target RPM", getTargetVelocityRPM());
        telemetry.addData("Velocity Error RPM", getTargetVelocityRPM() - getCurrentVelocityRPM());
        telemetry.addData("Current TPS", getCurrentVelocityTicksPerSecond());
        telemetry.addData("Target TPS", getTargetVelocityTicksPerSecond());
        telemetry.addData("Battery Voltage", getBatteryVoltage());
        telemetry.addData("Motor Power", outtake.getPower());
        telemetry.addData("At Target Velocity", isAtTargetVelocity());
    }

    @Override
    public void periodic(){
        velocityController.setPIDF(SHOOTER_KP, SHOOTER_KI, SHOOTER_KD, calculateAdjustedKF());
        update();
    }
}