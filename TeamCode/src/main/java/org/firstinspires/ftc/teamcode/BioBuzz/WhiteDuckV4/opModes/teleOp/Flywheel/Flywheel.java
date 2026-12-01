package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.opModes.teleOp.Flywheel;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@Config("Flywheel")
@TeleOp(name = "Flywheel", group = "Flywheel")
public class Flywheel extends OpMode {

    FlywheelTuning flywheel = new FlywheelTuning();

    public double goalRPM = 1500;

    @Override
    public void init() {
        flywheel.init(hardwareMap);
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    }

    @Override
    public void loop() {

        if (gamepad1.dpadUpWasPressed()) { goalRPM += 50; }
        if (gamepad1.dpadDownWasPressed()) { goalRPM -= 50; }

        flywheel.setMotorRPM(goalRPM);


        telemetry.addData("Goal RPM", goalRPM);
        telemetry.addData("RPM", flywheel.getRPM());
        telemetry.addData("Error", goalRPM - flywheel.getRPM());

        telemetry.update();
    }
}
