package org.firstinspires.ftc.teamcode;

import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.Degrees;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.FieldTile;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.Inches;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.external.units.Units.Seconds;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.transforms.StartingConfiguration.blueLeft;
import static au.edu.sa.mbhs.studentrobotics.bunyipslib.transforms.StartingConfiguration.blueRight;

import androidx.annotation.Nullable;

import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;

import au.edu.sa.mbhs.studentrobotics.bunyipslib.AutonomousBunyipsOpMode;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.tasks.groups.ParallelTaskGroup;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.tasks.groups.SequentialTaskGroup;
import au.edu.sa.mbhs.studentrobotics.bunyipslib.transforms.StartingConfiguration;
import dev.frozenmilk.util.cell.RefCell;

@Autonomous(name = "Blue Duo Auto")
@Disabled
public class BlueDuoAuto extends AutonomousBunyipsOpMode {
    private final Specter robot = new Specter();

    @Override
    protected void onInitialise() {
        robot.init();
    }

    @Override
    protected void onReady(@Nullable RefCell<?> selectedOpMode) {
        StartingConfiguration.Position start = blueLeft()
                .tile(0.9)
                .rotate(Degrees.of(90))
                .forward(FieldTile.of(2))
                .build()
                .save();
        robot.drive.setPose(start.toFieldPose());
        robot.drive.makeTrajectory()


                .waitFor(7)

                .strafeToLinearHeading(new Vector2d(56.5, 11), Inches, 0, Degrees)
                .stopAndAdd(new ParallelTaskGroup(
                        robot.leftShooter.tasks.runFor(Seconds.of(2.5), 0.7),
                        robot.rightShooter.tasks.runFor(Seconds.of(2.5), 0.7),
                        new ParallelTaskGroup(
                                robot.leftShooter.tasks.runFor(Seconds.of(3), 0.7),
                                robot.rightShooter.tasks.runFor(Seconds.of(3), 0.7),
                                robot.gate.tasks.toggle(),
                                robot.intake.tasks.runFor(Seconds.of(3), 1),
                                robot.transfer.tasks.runFor(Seconds.of(3), 1)
                        ).after(Seconds.of(2.5))
                ))
                .afterTime(0, robot.gate.tasks.toggle())

                .strafeToLinearHeading(new Vector2d(48, 24), Inches, 0, Degrees)
                .afterTime(0, robot.sweeper.tasks.toggleBoth())
                .waitFor(0.3)



                .strafeToLinearHeading(new Vector2d(53.7, 20), Inches, 0, Degrees)
                .afterTime(0.4, robot.intake.tasks.runFor(Seconds.of(2), 0.8))
                .afterTime(0, robot.transfer.tasks.runFor(Seconds.of(2), 0.9))



                .waitFor(3)

                .strafeToLinearHeading(new Vector2d(49, 24), Inches, 0, Degrees)
                .afterTime(0, robot.sweeper.tasks.toggleBoth())

                .strafeToLinearHeading(new Vector2d(47, 60), Inches, 0, Degrees)


                .addTask();

    }
}