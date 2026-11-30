package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.opModes.teleOp.Flywheel;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

@Config("Flywheel Class")
public class FlywheelTuning {
    private DcMotorEx shooter;
    private static double encoderCPR = 28;
    private static double gearRatio = 2;
    private static double kV = 0.0, kS = 0.15, kP = 0.0;

    public void init(HardwareMap hardwareMap) {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void setMotorPower(double power){
        shooter.setPower(power);
    }

    public double getTicksPerSec(){
        return shooter.getVelocity();
    }

    public double getRPM(){
        return ((getTicksPerSec()/encoderCPR) * 60) / gearRatio;
    }
}
