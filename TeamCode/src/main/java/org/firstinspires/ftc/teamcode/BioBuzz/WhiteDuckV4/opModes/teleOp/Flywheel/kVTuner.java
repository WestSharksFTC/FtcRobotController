package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.opModes.teleOp.Flywheel;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@Config("Flywheel kV Tuning")
@TeleOp(name = "Flywheel kV Tuning", group = "Flywheel")
public class kVTuner extends OpMode {

    FlywheelTuning flywheel = new FlywheelTuning();

    public static double kV = 0.00036;
    public static double kS = 0.07;
    public double goalRPM = 1600;

    double increments[] = {0.000001, 0.00001, 0.0001, 0.001, 0.01};

    int incrementIndex = 3; // Start em 0.001

    @Override
    public void init() {
        flywheel.init(hardwareMap);
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    }

    @Override
    public void loop() {
        if (gamepad1.dpadRightWasPressed() && incrementIndex < 4) {
            incrementIndex++;
        } else if (gamepad1.dpadLeftWasPressed() && incrementIndex > 0){
            incrementIndex--;
        }

        if (gamepad1.aWasPressed()) {
            goalRPM = 1600;
        } else if (gamepad1.bWasPressed()) {
            goalRPM = 1800;
        }

        double currentStep = increments[incrementIndex];

        if (gamepad1.dpadUpWasPressed()) { kV += currentStep; }
        if (gamepad1.dpadDownWasPressed()) { kV -= currentStep; }

        double power = (kV * goalRPM) + kS;

        flywheel.setMotorPower(power);

        telemetry.addData("Step", "%.6f", currentStep);
        telemetry.addData("kV", "%.6f", kV);
        telemetry.addData("Goal RPM", goalRPM);
        telemetry.addData("RPM", flywheel.getRPM());
        telemetry.addData("Ticks Per Sec", flywheel.getTicksPerSec());

        telemetry.update();
    }
}
