package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.shooter;

import com.acmerobotics.dashboard.config.Config;

@Config("WDV4 Shooter")
public class ShooterConstants {
    public static double MOTOR_TICKS_PER_REV = 56.0;
    public static double VELOCITY_TOLERANCE_RPM = 10.0;
    public static double NOMINAL_VOLTAGE = 12.0;

    // Ganhos em unidades de ticks/s (controle em software, igual ao da Unimate): ponto de partida para tuning
    public static double SHOOTER_KF = 0.00045;
    public static double SHOOTER_KP = 0.0065;
    public static double SHOOTER_KI = 0.0;
    public static double SHOOTER_KD = 0.0;
}