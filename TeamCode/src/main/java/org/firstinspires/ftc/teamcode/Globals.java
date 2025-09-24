package org.firstinspires.ftc.teamcode;

import android.util.Log;

import com.acmerobotics.roadrunner.Pose2d;

import org.firstinspires.ftc.teamcode.pedroPathing.localization.Pose;

public class Globals {
    public enum Alliance {
        RED,
        BLUE
    }

    public enum SampleColor {
        RED,
        BLUE,
        YELLOW,
        NONE
    }

    // by default it's RED aaliance
    // the auto program should change it
    // we can also use a rarely used button, like option, to toggle it
    public static Alliance ALLIANCE = Alliance.RED;

    public static void toggleAlliance() {
        if (ALLIANCE == Alliance.RED) {
            ALLIANCE = Alliance.BLUE;
        } else {
            ALLIANCE = Alliance.RED;
        }

        Log.d("alliance_color_logger", " Alliance changed to:" + ALLIANCE);
    }

    public static boolean isWrongSample(SampleColor sampleInBucket) {
        return (sampleInBucket == Globals.SampleColor.RED && Globals.ALLIANCE == Globals.Alliance.BLUE) ||
                (sampleInBucket == Globals.SampleColor.BLUE && Globals.ALLIANCE == Globals.Alliance.RED);
    }

    public static boolean isCorrectSample(SampleColor sampleInBucket) {
        return (sampleInBucket == Globals.SampleColor.RED && Globals.ALLIANCE == Globals.Alliance.RED) ||
                (sampleInBucket == Globals.SampleColor.BLUE && Globals.ALLIANCE == Globals.Alliance.BLUE);
    }

    public static Pose drivePose = new Pose(0.0,0.0,0.0);

    public static int OUTTAKE_SLIDE_POSITION = 0;
}
