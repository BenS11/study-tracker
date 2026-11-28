package com.studytracker.Commands;

import com.studytracker.Display.StudyUserIO;
import com.studytracker.Statistics.Statistics;
import picocli.CommandLine;

@CommandLine.Command(
        name = "week",
        description = "Displays productivity by day of week"
)
public class DayOfWeekCommand implements Runnable {
    private final Statistics stats;
    private final StudyUserIO disp;

    /**
     * Constructs a Summary command - displays the user's streak
     * @param display The user's display
     * @param stats The statistics service
     */
    public DayOfWeekCommand(StudyUserIO display, Statistics stats) {
        this.disp = display;
        this.stats = stats;
    }

    @CommandLine.Option(
            names = {"-s", "--subject"},
            description = "The subject to filter"
    )
    private String subject;

    /**
     * Runs this operation.
     */
    @Override
    public void run() {
        disp.println(stats.dayOfWeekProductivityMessage(subject));
    }
}
