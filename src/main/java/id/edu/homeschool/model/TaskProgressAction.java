package id.edu.homeschool.model;

/** The kind of change stored in a task progress history row. */
public enum TaskProgressAction {
    COMPLETED("Selesai"),
    REOPENED("Dibuka kembali");

    private final String label;

    TaskProgressAction(String label) {
        this.label = label;
    }

    /** User-facing label used by the history table. */
    public String label() {
        return label;
    }

    /** Reads the value stored in SQLite and turns it into a readable error when it is unknown. */
    public static TaskProgressAction fromDatabase(String value) {
        if (value == null) throw new IllegalArgumentException("Aksi riwayat tugas wajib diisi.");
        try {
            return valueOf(value.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Aksi riwayat tugas tidak dikenal: " + value, exception);
        }
    }
}
