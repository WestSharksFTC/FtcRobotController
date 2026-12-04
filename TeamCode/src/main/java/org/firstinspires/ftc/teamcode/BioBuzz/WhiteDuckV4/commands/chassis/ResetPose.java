package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.commands.chassis;

import com.seattlesolvers.solverslib.command.CommandBase;

import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.subsystems.chassis.Chassis;
import org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.utils.OpModeStorage;

public class ResetPose extends CommandBase {
    private final Chassis chassis;

    public ResetPose(Chassis chassis){
        this.chassis = chassis;
    }

    @Override
    public void initialize() {
        chassis.setPose(OpModeStorage.resetPose);
    }

    @Override
    public boolean isFinished() {
        return true;
    }
}
