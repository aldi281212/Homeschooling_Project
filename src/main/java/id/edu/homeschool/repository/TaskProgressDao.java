package id.edu.homeschool.repository;

import id.edu.homeschool.model.TaskProgressAction;
import id.edu.homeschool.model.TaskProgressEntry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * DAO for the task progress history table. Besides the usual read and search queries it owns
 * the transactional write used when a student changes a task status: the history row is inserted
 * and the master task row is updated on the same connection, then committed or rolled back
 * together so one change can never leave half-written data behind.
 */
public final class TaskProgressDao {
    private final DatabaseManager database;

    public TaskProgressDao(DatabaseManager database) {
        this.database = Objects.requireNonNull(database);
    }

    /** All history rows of one student, newest first. */
    public List<TaskProgressEntry> findByStudent(String studentAccountId) {
        return query(studentAccountId, null, null);
    }

    /** History rows of a student, limited to tasks shared by one teacher. */
    public List<TaskProgressEntry> findByStudent(String studentAccountId, String teacherAccountId) {
        return query(studentAccountId, teacherAccountId, null);
    }

    /**
     * History rows of one student whose task title, subject or note contains the keyword.
     * The comparison is done by SQLite with a LIKE query, not in Java.
     */
    public List<TaskProgressEntry> searchByStudent(String studentAccountId, String keyword) {
        return query(studentAccountId, null, keyword);
    }

    /** Live search over the history rows of tasks shared by one teacher. */
    public List<TaskProgressEntry> searchByStudent(String studentAccountId, String teacherAccountId,
            String keyword) {
        return query(studentAccountId, teacherAccountId, keyword);
    }

    private List<TaskProgressEntry> query(String studentAccountId, String teacherAccountId, String keyword) {
        if (studentAccountId == null || studentAccountId.isBlank()) {
            throw new IllegalArgumentException("Siswa wajib diisi untuk membaca riwayat tugas.");
        }
        String term = keyword == null ? "" : keyword.trim();
        StringBuilder sql = new StringBuilder("""
                SELECT h.id, h.task_id, h.student_account_id, h.action, h.note, h.recorded_at,
                       t.title AS task_title, COALESCE(s.name, '') AS subject_name
                FROM task_progress_history h
                JOIN tasks t ON t.id = h.task_id
                JOIN learning_access_grants g
                  ON g.resource_type = 'task' AND g.resource_id = t.id
                 AND g.student_account_id = h.student_account_id
                LEFT JOIN subjects s ON s.id = t.subject_id
                WHERE h.student_account_id = ?
                """);
        boolean filterTeacher = teacherAccountId != null && !teacherAccountId.isBlank();
        if (filterTeacher) {
            sql.append(" AND g.teacher_account_id = ?");
        }
        if (!term.isEmpty()) {
            sql.append("""
                      AND (t.title LIKE ? ESCAPE '\\'
                           OR s.name LIKE ? ESCAPE '\\'
                           OR h.note LIKE ? ESCAPE '\\'
                           OR h.action LIKE ? ESCAPE '\\')
                    """);
        }
        sql.append(" ORDER BY h.recorded_at DESC, h.id DESC");

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int index = 1;
            statement.setString(index++, studentAccountId);
            if (filterTeacher) statement.setString(index++, teacherAccountId);
            if (!term.isEmpty()) {
                String pattern = "%" + escapeLike(term) + "%";
                for (int position = 0; position < 4; position++) statement.setString(index++, pattern);
            }
            try (ResultSet result = statement.executeQuery()) {
                List<TaskProgressEntry> entries = new ArrayList<>();
                while (result.next()) entries.add(map(result));
                return entries;
            }
        } catch (SQLException | RuntimeException exception) {
            throw new RepositoryException("Riwayat tugas tidak dapat dibaca dari SQLite.", exception);
        }
    }

    /**
     * Inserts a history row and updates the completion flag of the related task atomically.
     * A missing task makes the update affect zero rows, which rolls back the inserted history.
     */
    public TaskProgressEntry recordCompletion(String taskId, String studentAccountId,
            boolean completed, String note) {
        TaskProgressEntry entry = new TaskProgressEntry(taskId, studentAccountId,
                completed ? TaskProgressAction.COMPLETED : TaskProgressAction.REOPENED,
                note, Instant.now());
        Connection connection = null;
        try {
            connection = database.getConnection();
            connection.setAutoCommit(false);

            String insert = "INSERT INTO task_progress_history"
                    + "(id,task_id,student_account_id,action,note,recorded_at) VALUES(?,?,?,?,?,?)";
            try (PreparedStatement statement = connection.prepareStatement(insert)) {
                statement.setString(1, entry.getId());
                statement.setString(2, entry.getTaskId());
                statement.setString(3, entry.getStudentAccountId());
                statement.setString(4, entry.getAction().name());
                statement.setString(5, entry.getNote());
                statement.setString(6, entry.getRecordedAt().toString());
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE tasks SET completed = ? WHERE id = ?")) {
                statement.setInt(1, completed ? 1 : 0);
                statement.setString(2, entry.getTaskId());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Tugas " + entry.getTaskId() + " tidak ditemukan.");
                }
            }

            connection.commit();
            return entry;
        } catch (SQLException | RuntimeException exception) {
            rollback(connection, exception);
            throw new RepositoryException("Riwayat tugas tidak dapat disimpan; perubahan dibatalkan.", exception);
        } finally {
            close(connection);
        }
    }

    /** Restores autocommit after a transaction so the pooled-style connection stays reusable. */
    private static void rollback(Connection connection, Exception primary) {
        if (connection == null) return;
        try {
            connection.rollback();
        } catch (SQLException exception) {
            primary.addSuppressed(exception);
        }
    }

    private static void close(Connection connection) {
        if (connection == null) return;
        try {
            connection.setAutoCommit(true);
        } catch (SQLException ignored) {
            // The connection is about to be closed, so there is nothing left to repair.
        }
        try {
            connection.close();
        } catch (SQLException ignored) {
            // A short lived connection that is already gone needs no further action.
        }
    }

    private static TaskProgressEntry map(ResultSet result) throws SQLException {
        TaskProgressEntry entry = new TaskProgressEntry(
                result.getString("task_id"),
                result.getString("student_account_id"),
                TaskProgressAction.fromDatabase(result.getString("action")),
                result.getString("note"),
                Instant.parse(result.getString("recorded_at")));
        entry.setId(result.getString("id"));
        entry.setTaskTitle(result.getString("task_title"));
        entry.setSubjectName(result.getString("subject_name"));
        return entry;
    }

    /** Escapes LIKE wildcards so a literal % or _ is searched as typed. */
    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
