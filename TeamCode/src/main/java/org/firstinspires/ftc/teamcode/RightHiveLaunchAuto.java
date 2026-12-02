package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "Right Hive Launch Autonomous", group = "Hive Launch")
public class RightHiveLaunchAuto extends LinearOpMode {
    RobotEngine robot = new RobotEngine();
    private ElapsedTime runtime = new ElapsedTime();
    private double current_runtime = 0;

    enum AutoStep {
        DRIVE_SLIGHTLY_FORWARD,
        ROTATE_180,
        LAUNCH,
        LAUNCH_AND_NUDGE,
        DRIVE_LEFT_1,
        DRIVE_FORWARD,
        DRIVE_LEFT_2,
        DRIVE_FORWARD_INTO_PARK,
        END,
    }

    AutoStep current_step = AutoStep.DRIVE_SLIGHTLY_FORWARD;

    @Override
    public void runOpMode() throws InterruptedException {

        robot.init(hardwareMap);

        waitForStart();

        runtime.reset();
        current_runtime = 0;

        // put auto code here

        while (opModeIsActive() && runtime.seconds() < 30) {
            switch (current_step) {
                case DRIVE_SLIGHTLY_FORWARD: // do the first direction

                    // direction code
                    robot.macanumDrive(1,0,0,500,0);

                    if (runtime.milliseconds() > current_runtime + 500) { // wait 200 milliseconds

                        current_step = AutoStep.ROTATE_180; // go to the next step
                        current_runtime = runtime.milliseconds(); // set the current_runtime
                    }

                    break;

                case ROTATE_180:

                    robot.macanumDrive(0,0,1.0,513,0);

                    if (runtime.milliseconds() > current_runtime + 3600) { // wait 200 milliseconds
                        robot.macanumDrive(0,0,0,500,0);
                        current_step = AutoStep.LAUNCH_AND_NUDGE; // go to the next step
                        current_runtime = runtime.milliseconds(); // set the current_runtime
                    }
                    break;

                case LAUNCH:

                    robot.launchAuto(this,RobotEngine.BALL_TYPE.POLLEN,0.95);

                    if (runtime.milliseconds() > current_runtime + 5000) { // wait 5000 milliseconds

                        robot.intakeAuto(0.0);
                        robot.resetLaunch(); //  reset the launch
                        current_step = AutoStep.LAUNCH_AND_NUDGE; // end the auto
                        current_runtime = runtime.milliseconds(); // set the current_runtime

                    }

                    break;
                case LAUNCH_AND_NUDGE: // if everything breaks, this is the culprit

                    // direction code
                    robot.launchAuto(this,RobotEngine.BALL_TYPE.POLLEN,0.95);

                    // get the current 0.1 of a second
                    double current_time = Math.floor((runtime.milliseconds() - current_runtime)/100);

                    if (current_time % 2 == 0) { // check if the number is even
                        robot.intakeAuto(-1.0);
                    } else {
                        robot.intakeAuto(1.0);
                    }

                    if (runtime.milliseconds() > current_runtime + 6000) { // wait 5000 milliseconds

                        robot.intakeAuto(0.0);
                        robot.resetLaunch(); //  reset the launch
                        current_step = AutoStep.DRIVE_LEFT_1; // end the auto
                        current_runtime = runtime.milliseconds(); // set the current_runtime

                    }

                    break;
                case DRIVE_LEFT_1: // drive into park

                    robot.macanumDrive(0,1.0,0,700,0);

                    if (runtime.milliseconds() > current_runtime + 1900) { // wait
                        current_step = AutoStep.DRIVE_FORWARD; // end the auto
                        current_runtime = runtime.milliseconds();
                    }

                    break;

                case DRIVE_FORWARD:

                    robot.macanumDrive(-1.0,0,0,1000,0);

                    if (runtime.milliseconds() > current_runtime + 2500) { // wait
                        current_step = AutoStep.DRIVE_LEFT_2; // end the auto
                        current_runtime = runtime.milliseconds();
                    }

                    break;

                case DRIVE_LEFT_2:

                    robot.macanumDrive(0,1.0,0,500,0);

                    if (runtime.milliseconds() > current_runtime + 1700) { // wait
                        current_step = AutoStep.DRIVE_FORWARD_INTO_PARK; // end the auto
                        current_runtime = runtime.milliseconds();
                    }

                    break;
                case DRIVE_FORWARD_INTO_PARK:

                    robot.macanumDrive(-1.0,0,0,500,0);

                    if (runtime.milliseconds() > current_runtime + 2000) { // wait
                        current_step = AutoStep.END; // end the auto
                        current_runtime = runtime.milliseconds();
                    }

                    break;
                case END:

                    robot.macanumDrive(0,0,0,0,0); // stop the robot

                    break;

            }
        }
    }
}
