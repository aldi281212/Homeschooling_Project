package id.edu.homeschool.service;

import id.edu.homeschool.model.LearningTask;
import id.edu.homeschool.model.StudySession;
import java.util.List;
import java.util.Map;

/** Figures and short lists that the dashboard shows for one student, read in a single pass. */
public record DashboardData(ProgressReport report, List<StudySession> upcomingSessions,
                            List<LearningTask> pendingTasks, List<ActivityEntry> activity,
                            Map<String, String> subjectNames) { }
