package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.opModes.autonomous;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class AutonomousMinPoses {
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 180);
    private final Pose preCollectGarden = poseFactory.of(8, 16, 270);
    private final Pose collectGardenStart = poseFactory.of(8, 16, 270);
    private final Pose collectGarden = poseFactory.of(8, 8, 270);
    private final Pose preShootStart = poseFactory.of(8, 8, 270);
    private final Pose preShoot = poseFactory.of(56, 16, 90);
    private final Pose shootStart = poseFactory.of(56, 16, 90);
    private final Pose shoot = poseFactory.of(56, 8, 90);
    private final Pose parkPosStart = poseFactory.of(56, 8, 90);
    private final Pose parkPos = poseFactory.of(10, 95, 0);
    private final Pose parkPosControl1 = poseFactory.of(25, 25, 0);

    public Path preCollectGarden() {
        return Paths.line(start, preCollectGarden).linear(start, preCollectGarden);
    }

    public Path collectGarden() {
        return Paths.line(collectGardenStart, collectGarden).linear(collectGardenStart, collectGarden);
    }

    public Path preShoot() {
        return Paths.line(preShootStart, preShoot).linear(preShootStart, preShoot);
    }

    public Path shoot() {
        return Paths.line(shootStart, shoot).linear(shootStart, shoot);
    }

    public Path parkPos() {
        return Paths.curve(parkPosStart, parkPosControl1, parkPos).linear(parkPosStart, parkPos);
    }
}
