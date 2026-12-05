package org.firstinspires.ftc.teamcode.BioBuzz.WhiteDuckV4.opModes.autonomous;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class AutonomousMidPoses {
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 180);
    private final Pose preCollectGarden = poseFactory.of(8, 16, 270);
    private final Pose collectGardenStart = poseFactory.of(8, 16, 270);
    private final Pose collectGarden = poseFactory.of(8, 8, 270);
    private final Pose preShoot1Start = poseFactory.of(8, 8, 270);
    private final Pose preShoot1 = poseFactory.of(56, 16, 90);
    private final Pose shoot1Start = poseFactory.of(56, 16, 90);
    private final Pose shoot1 = poseFactory.of(56, 8, 90);
    private final Pose collectFlower1Start = poseFactory.of(56, 8, 90);
    private final Pose collectFlower1 = poseFactory.of(16, 47, 180);
    private final Pose collectFlower1Control1 = poseFactory.of(45, 45, 0);
    private final Pose shoot2Start = poseFactory.of(16, 47, 180);
    private final Pose shoot2 = poseFactory.of(30, 132, 270);
    private final Pose preCollectFlower2Start = poseFactory.of(30, 132, 270);
    private final Pose preCollectFlower2 = poseFactory.of(47, 110, 0);
    private final Pose collectFlower2 = poseFactory.of(47, 125, 90);
    private final Pose preShoot3Start = poseFactory.of(47, 125, 90);
    private final Pose preShoot3 = poseFactory.of(47, 110, 90);
    private final Pose shoot3Start = poseFactory.of(47, 110, 90);
    private final Pose shoot3 = poseFactory.of(30, 132, 0);
    private final Pose parkPosStart = poseFactory.of(30, 132, 0);
    private final Pose parkPos = poseFactory.of(10, 120, 0);

    public Path preCollectGarden() {
        return Paths.line(start, preCollectGarden).linear(start, preCollectGarden);
    }

    public Path collectGarden() {
        return Paths.line(collectGardenStart, collectGarden).linear(collectGardenStart, collectGarden);
    }

    public Path preShoot1() {
        return Paths.line(preShoot1Start, preShoot1).linear(preShoot1Start, preShoot1);
    }

    public Path shoot1() {
        return Paths.line(shoot1Start, shoot1).linear(shoot1Start, shoot1);
    }

    public Path collectFlower1() {
        return Paths.curve(collectFlower1Start, collectFlower1Control1, collectFlower1).linear(collectFlower1Start, collectFlower1);
    }

    public Path shoot2() {
        return Paths.line(shoot2Start, shoot2).linear(shoot2Start, shoot2);
    }

    public Path preCollectFlower2() {
        return Paths.line(preCollectFlower2Start, preCollectFlower2).linear(preCollectFlower2Start, preCollectFlower2);
    }

    public Path collectFlower2() {
        return Paths.line(preCollectFlower2, collectFlower2).constant(collectFlower2);
    }

    public Path preShoot3() {
        return Paths.line(preShoot3Start, preShoot3).linear(preShoot3Start, preShoot3);
    }

    public Path shoot3() {
        return Paths.line(shoot3Start, shoot3).linear(shoot3Start, shoot3);
    }

    public Path parkPos() {
        return Paths.line(parkPosStart, parkPos).linear(parkPosStart, parkPos);
    }
}
