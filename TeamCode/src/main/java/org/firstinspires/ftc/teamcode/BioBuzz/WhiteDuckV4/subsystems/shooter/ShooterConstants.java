package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.shooter;

import com.acmerobotics.dashboard.config.Config;

@Config
public class ShooterConstants {
    public static double MOTOR_TICKS_PER_REV = 28.0;
    public static double VELOCITY_TOLERANCE_RPM = 10.0;
    public static double NOMINAL_VOLTAGE = 12.0;

    public static double SHOOTER_KF = 0.0006;
    public static double SHOOTER_KP = 0.01;
    public static double SHOOTER_KI = 0.0;
    public static double SHOOTER_KD = 0.0;
}