package id.edu.homeschool.ui;

import id.edu.homeschool.model.TaskProgressEntry;
import id.edu.homeschool.ui.design.DataTable;
import id.edu.homeschool.ui.design.PageHeader;
import id.edu.homeschool.ui.design.Theme;
import java.awt.BorderLayout;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Read-only history of task status changes. The search field is live: every keystroke is sent
 * to {@link id.edu.homeschool.service.LearningWorkspaceService}, which delegates to the task
 * progress DAO where SQLite executes a LIKE query with a PreparedStatement.
 */
public final class TaskHistoryPage extends javax.swing.JPanel implements AppShell.Refreshable {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"))
                    .withZone(ZoneId.systemDefault());

    private final Workspace workspace;
    final DataTable<TaskProgressEntry> table;

    public TaskHistoryPage(Workspace workspace) {
        super(new BorderLayout(0, Theme.SPACE_4));
        this.workspace = workspace;
        setBackground(Theme.CANVAS);
        setOpaque(false);

        PageHeader header = new PageHeader("Riwayat tugas",
                "Catatan perubahan status tugas yang tersimpan sebagai transaksi basis data.");
        table = new DataTable<>(
                new String[]{"Waktu", "Tugas", "Mata pelajaran", "Aksi", "Catatan"},
                () -> load(""),
                entry -> new Object[]{TIME_FORMAT.format(entry.getRecordedAt()), entry.getTaskTitle(),
                        entry.getSubjectName(), entry.getActionLabel(), entry.getNote()});
        table.setEmptyState("Belum ada riwayat tugas",
                "Riwayat muncul setelah siswa menandai tugas selesai atau membukanya kembali.");
        table.setColumnRenderer(3, DataTable.statusRenderer());
        table.enableServerSearch(this::load);
        table.setHint("Pencarian berjalan langsung dengan query LIKE pada SQLite.");

        add(header, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        workspace.onChange(this, this::refresh);
        refresh();
    }

    /** GUI -> Service -> DAO -> SQLite. An empty keyword restores the complete list. */
    private List<TaskProgressEntry> load(String keyword) {
        if (!workspace.hasScope()) return List.of();
        String token = workspace.session().token();
        String studentId = workspace.studentId();
        return keyword == null || keyword.isBlank()
                ? workspace.learning().taskHistory(token, studentId)
                : workspace.learning().searchTaskHistory(token, studentId, keyword);
    }

    @Override public void refresh() {
        if (!workspace.hasScope()) {
            table.setEmptyState("Belum ada siswa terpilih",
                    "Pilih siswa pada bagian atas halaman untuk melihat riwayat tugasnya.");
        } else {
            table.setEmptyState("Belum ada riwayat tugas",
                    "Riwayat muncul setelah siswa menandai tugas selesai atau membukanya kembali.");
        }
        table.refresh();
    }
}
