package com.studytracker.Commands;

import com.studytracker.Display.StudyUserIO;
import com.studytracker.Statistics.Statistics;
import picocli.CommandLine;

@CommandLine.Command(
        name = "summary",
        description = "summarizes logged data"
)
public class StreakCommand implements Runnable {
    private final Statistics stats;
    private final StudyUserIO disp;

    /**
     * Constructs a streak command - displays the user's streak
     * @param display The user's display
     * @param stats The statistics service
     */
    public StreakCommand(StudyUserIO display, Statistics stats) {
        this.disp = display;
        this.stats = stats;
    }

    @CommandLine.Option(
            names = {"-s", "--subject"},
            description = "Streak by session"
    )
    private String subject;

    @CommandLine.Option(
            names = {"-e", "--exclude-weekends"},
            description = "Whether to exclude weekends"
    )
    private boolean excludeWeekends;



    /**
     * Runs this operation.
     */
    @Override
    public void run() {
        disp.println(stats.getStreakSummary(subject, excludeWeekends));
    }
}
