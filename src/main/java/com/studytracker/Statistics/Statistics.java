package com.studytracker.Statistics;

import com.studytracker.Study.StudyRepository;
import com.studytracker.Study.StudySession;
import com.studytracker.Utility.DurationFormatter;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A class representing a statistics service
 */
public class Statistics {
    private final StudyRepository repo;

    /**
     * Constructs a statistics service
     * @param repo The repository to analyze
     */
    public Statistics(StudyRepository repo) {
        this.repo = repo;
    }

    /**
     * Summarizes a length of time
     * @param start Start Date
     * @param end End Date
     * @return a formatted summary
     */
    public String summary(LocalDate start, LocalDate end) {
        List<StudySession> sessionList = repo.getCompletedInRange(start, end);

        long totalSeconds = sessionList
                .stream()
                .mapToLong(session -> session.duration.toSeconds())
                .sum();

        // count the amount of second each subject was studied
        HashMap<String, Long> subjects = getTimeSpentPerSubject(sessionList);

        String mostStudied  = "";
        // ID must be greater than 0
        Long largest = -1L;

        for (Map.Entry<String, Long> entry : subjects.entrySet()) {
            if (entry.getValue() > largest) {
                largest = entry.getValue();
                mostStudied = entry.getKey();
            }
        }

        StringBuilder summary = new StringBuilder(
                "Summary: " + start.toString() + " - " + end.toString() + "\n");
        if (mostStudied.isEmpty()) {
            summary.append("Logged No Time! >:(\n");
            return summary.toString();
        }

        Duration dur = Duration.ofSeconds(totalSeconds);
        Duration mostStudiedDur = Duration.ofSeconds(largest);
        int days = start.until(end).getDays();
        summary.append("Total Time Spent Studying: ")
                .append(DurationFormatter.formatDuration(dur))
                .append("\n");
        summary.append("Average Time Spent Per Session: ")
                .append(DurationFormatter.formatDuration(dur.dividedBy(sessionList.size())))
                .append("\n");
        summary.append("Average Time Spent Per Active Day: ")
                .append(DurationFormatter.formatDuration(dur.dividedBy(days)))
                .append("\n");
        summary.append("Spent Most Time Studying: ")
                .append(mostStudied).append(" for: ")
                .append(DurationFormatter.formatDuration(mostStudiedDur)).append("\n");
        summary.append("Good Job!\n");

        return summary.toString();
    }

    public String dayOfWeekProductivityMessage(String subject) {
        List<StudySession> completeSessions = repo.getStudySessions();

        HashMap<DayOfWeek, Long> timePerWeekMap = createTimePerWeekMap(subject, completeSessions);

        StringBuilder builder = new StringBuilder();
        timePerWeekMap.forEach(((dayOfWeek, timeSpentHours) ->{
            Duration d = Duration.ofSeconds(timeSpentHours);
            builder.append(dayOfWeek.toString()).append(": ").append(DurationFormatter.formatDuration(d)).append("\n");
        } ));

        if (builder.isEmpty()) {
            builder.append("No Time Logged!");
        } else {
            String subj = subject == null ? "Unspecified" : subject;
            builder.insert(0, "Weekly Trends for subject: " + subj + "\n");
        }

        return builder.toString();
    }

    private static HashMap<DayOfWeek, Long> createTimePerWeekMap(String subject, List<StudySession> completeSessions) {
        HashMap<DayOfWeek, Long> timePerWeekMap = new HashMap<>();

        completeSessions.forEach(session -> {
            if (subject == null || session.subject.equals(subject)) {
                timePerWeekMap.merge(session.date.getDayOfWeek(), session.duration.toSeconds(), Long::sum);
            }
        });
        return timePerWeekMap;
    }

    /**
     * Computes the streak for a subject
     * @param subject the subject
     * @param excludeWeekends whether weekends count towards the streak
     * @return the number of days in a row that have been studied
     */
    public int getStreak(String subject, boolean excludeWeekends) {

        List<StudySession> completeSessions = repo.getStudySessions();

        if (completeSessions.isEmpty()) {
            return 0;
        }
        // sorted oldest to newest, go newest to oldest for simplicity
        List<LocalDate> dateList = completeSessions
                .stream()
                .filter(s -> subject == null || s.subject.equals(subject))
                .map(s -> s.date.toLocalDate())
                .distinct()
                .toList()
                .reversed();

        if (dateList.isEmpty()) {
            return 0;
        }

        LocalDate now = LocalDate.now();

        int streak = 0;

        // whether today counts for the streak
        boolean shouldExcludeToday = excludeWeekends && StudyRepository.isWeekend(now);
        // if studied today
        if (dateList.contains(now) && !shouldExcludeToday) {
            streak++;
        }

        LocalDate current = now.minusDays(1L);


        while (excludeWeekends && StudyRepository.isWeekend(current)) {
            current = current.minusDays(1L);
        }

        for (LocalDate date: dateList) {
            if (date.equals(now)) {
                continue;
            }

            // omit weekends if requested
            if (excludeWeekends && StudyRepository.isWeekend(current)) {
                while(StudyRepository.isWeekend(current)) {
                    current = current.minusDays(1L);
                }
            }

            if (excludeWeekends && StudyRepository.isWeekend(date)) {
                continue;
            }

            if (date.equals(current)) {
                streak++;
            } else {
                break;
            }

            current = current.minusDays(1L);
        }

        return streak;
    }

    /**
     * Computes the amount of time spent on each subject
     * @param sessionList The list of study sessions
     * @return a map from subject -> total time spent
     */
    private static HashMap<String, Long> getTimeSpentPerSubject(List<StudySession> sessionList) {
        HashMap<String, Long> subjectTime = new HashMap<>();

        for (StudySession studySession : sessionList) {
            String subj = studySession.subject;
            // put the subject, adding the time if the map has it
            subjectTime.merge(subj, studySession.duration.toSeconds(), Long::sum);
        }
        return subjectTime;
    }


    /**
     * Displays the streak for a subject
     * @param subject a subject or null for all subjects
     * @return a formatted streak message
     */
    public String getStreakSummary(String subject, boolean weekends) {
        int streak = getStreak(subject, weekends);

        StringBuilder builder = new StringBuilder("Current Streak: ").append(streak).append("\n");
        if (streak > 10) {
            builder.append("Great Job!\n");
        } else if (streak > 5) {
            builder.append("Good Job!\n");
        } else if (streak > 0) {
            builder.append("Keep it going!\n");
        } else {
            builder.append("Uh oh...\n");
        }

        return builder.toString();
    }
}
