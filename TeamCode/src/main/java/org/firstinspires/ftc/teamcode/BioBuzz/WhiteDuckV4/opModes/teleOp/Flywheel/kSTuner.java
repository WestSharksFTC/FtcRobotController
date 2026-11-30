package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.opModes.teleOp.Flywheel;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@Config("Flywheel kS Tuning")
@TeleOp(name = "Flywheel kS Tuning", group = "Flywheel")
public class kSTuner extends OpMode {

    FlywheelTuning flywheel = new FlywheelTuning();

    public static double kS = 0.0;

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

        double currentStep = increments[incrementIndex];

        if (gamepad1.dpadUpWasPressed()) { kS += currentStep; }
        if (gamepad1.dpadDownWasPressed()) { kS -= currentStep; }

        flywheel.setMotorPower(kS);

        telemetry.addData("Step", "%.6f", currentStep);
        telemetry.addData("kS", "%.6f", kS);
        telemetry.addData("RPM", flywheel.getRPM());
        telemetry.addData("Ticks Per Sec", flywheel.getTicksPerSec());

        telemetry.update();
    }
}
