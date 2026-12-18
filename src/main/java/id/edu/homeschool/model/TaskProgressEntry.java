package id.edu.homeschool.model;

import java.time.Instant;
import java.util.UUID;

/**
 * One immutable row of task progress history. A row belongs to a task (the master record) and
 * to the student account that owns the task. The title and subject name are display values that
 * the DAO reads with a join; they are never written back to the history table.
 */
public final class TaskProgressEntry {
    private String id = UUID.randomUUID().toString();
    private String taskId;
    private String studentAccountId;
    private TaskProgressAction action = TaskProgressAction.COMPLETED;
    private String note = "";
    private Instant recordedAt = Instant.now();
    private String taskTitle = "";
    private String subjectName = "";
    private String studentName = "";

    public TaskProgressEntry() { }

    public TaskProgressEntry(String taskId, String studentAccountId, TaskProgressAction action,
            String note, Instant recordedAt) {
        setTaskId(taskId);
        setStudentAccountId(studentAccountId);
        setAction(action);
        setNote(note);
        setRecordedAt(recordedAt);
    }

    public String getId() { return id; }
    public void setId(String value) { id = requireText(value, "ID riwayat"); }

    public String getTaskId() { return taskId; }
    public void setTaskId(String value) { taskId = requireText(value, "Tugas"); }

    public String getStudentAccountId() { return studentAccountId; }
    public void setStudentAccountId(String value) { studentAccountId = requireText(value, "Siswa"); }

    public TaskProgressAction getAction() { return action; }
    public void setAction(TaskProgressAction value) {
        if (value == null) throw new IllegalArgumentException("Aksi riwayat wajib diisi.");
        action = value;
    }

    /** The label shown to the user, for example "Selesai". */
    public String getActionLabel() { return action == null ? "" : action.label(); }

    public String getNote() { return note; }
    public void setNote(String value) { note = value == null ? "" : value.trim(); }

    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant value) {
        if (value == null) throw new IllegalArgumentException("Waktu riwayat wajib diisi.");
        recordedAt = value;
    }

    /** Title of the related task, filled by the DAO from the master table. */
    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String value) { taskTitle = value == null ? "" : value.trim(); }

    /** Name of the task subject, filled by the DAO from the master subject table. */
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String value) { subjectName = value == null ? "" : value.trim(); }

    /** Name of the student account, filled by the DAO from the accounts table. */
    public String getStudentName() { return studentName; }
    public void setStudentName(String value) { studentName = value == null ? "" : value.trim(); }

    /** True for a row that cancelled an earlier completion (a return), see {@link #VOID_NOTE_PREFIX}. */
    public boolean isVoid() { return action == TaskProgressAction.REOPENED && note.startsWith(VOID_NOTE_PREFIX); }

    /** Notes of cancelled completions start with this text, so the summary can count them with SQL. */
    public static final String VOID_NOTE_PREFIX = "Dibatalkan";

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(label + " wajib diisi.");
        return value.trim();
    }
}
