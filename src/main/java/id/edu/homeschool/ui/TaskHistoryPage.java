package id.edu.homeschool.ui;

import id.edu.homeschool.model.TaskHistorySummary;
import id.edu.homeschool.model.TaskProgressAction;
import id.edu.homeschool.model.TaskProgressEntry;
import id.edu.homeschool.ui.design.DataTable;
import id.edu.homeschool.ui.design.PageHeader;
import id.edu.homeschool.ui.design.StatCard;
import id.edu.homeschool.ui.design.Theme;
import id.edu.homeschool.ui.design.Ui;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * History of task status changes, with three features:
 * <ul>
 *   <li>the table reads names from the master tables (INNER JOIN), not raw IDs;</li>
 *   <li>a student can cancel a completion (a return); the DAO does the write in one transaction;</li>
 *   <li>a summary bar under the table shows COUNT and SUM computed by SQLite for the same rows.</li>
 * </ul>
 */
public final class TaskHistoryPage extends JPanel implements AppShell.Refreshable {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"))
                    .withZone(ZoneId.systemDefault());

    /** Everything the page needs from the rest of the application. */
    public interface Source {
        boolean hasScope();
        boolean canCancel();
        List<TaskProgressEntry> list(String keyword);
        TaskHistorySummary summary(String keyword);
        void cancel(String historyId);
    }

    private final Source source;
    private final boolean editable;
    final DataTable<TaskProgressEntry> table;
    private final JButton cancelButton = Ui.button("Batalkan penyelesaian", Ui.Variant.DANGER);
    private final StatCard totalCard = new StatCard("Total riwayat", "—");
    private final StatCard doneCard = new StatCard("Tugas selesai saat ini", "—");
    private final StatCard cancelledCard = new StatCard("Penyelesaian dibatalkan", "—");

    public TaskHistoryPage(Workspace workspace) {
        this(new WorkspaceSource(workspace));
    }

    /** Used by the application through {@link #TaskHistoryPage(Workspace)} and by the screenshot tool. */
    public TaskHistoryPage(Source source) {
        super(new BorderLayout(0, Theme.SPACE_4));
        this.source = source;
        this.editable = source.canCancel();
        setBackground(Theme.CANVAS);
        setOpaque(false);

        PageHeader header = new PageHeader("Riwayat tugas",
                "Catatan perubahan status tugas yang tersimpan sebagai transaksi basis data.");
        table = new DataTable<>(
                new String[]{"Waktu", "Tugas", "Mata pelajaran", "Aksi", "Catatan", "Siswa"},
                () -> load(""),
                entry -> new Object[]{TIME_FORMAT.format(entry.getRecordedAt()), entry.getTaskTitle(),
                        entry.getSubjectName(), entry.getActionLabel(), entry.getNote(), entry.getStudentName()});
        table.setEmptyState("Belum ada riwayat tugas",
                "Riwayat muncul setelah siswa menandai tugas selesai atau membukanya kembali.");
        table.setColumnRenderer(3, DataTable.statusRenderer());
        // Widths in the order of the columns above; the status and the note need the most room.
        int[] widths = {150, 190, 170, 190, 320, 150};
        for (int column = 0; column < widths.length; column++) {
            table.table().getColumnModel().getColumn(column).setPreferredWidth(widths[column]);
        }
        table.enableServerSearch(this::load);
        table.setHint("Pencarian berjalan langsung dengan query LIKE pada SQLite.");

        if (editable) {
            cancelButton.setEnabled(false);
            cancelButton.setToolTipText("Membatalkan penyelesaian tugas yang dipilih");
            cancelButton.addActionListener(event -> cancelSelected());
            table.addAction(cancelButton);
            table.table().getSelectionModel().addListSelectionListener(event -> updateCancelButton());
        }

        JPanel summary = new JPanel(new GridLayout(1, 3, Theme.SPACE_4, 0));
        summary.setOpaque(false);
        summary.add(totalCard);
        summary.add(doneCard);
        summary.add(cancelledCard);

        add(header, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);
        refresh();
    }

    /** Loads the rows and the summary for the same keyword, so both always agree. */
    private List<TaskProgressEntry> load(String keyword) {
        if (!source.hasScope()) {
            updateSummary(new TaskHistorySummary(0, 0, 0));
            return List.of();
        }
        List<TaskProgressEntry> rows = source.list(keyword);
        updateSummary(source.summary(keyword));
        return rows;
    }

    private void updateSummary(TaskHistorySummary summary) {
        totalCard.setValue(String.valueOf(summary.totalRows()));
        doneCard.setValue(String.valueOf(summary.currentlyDone()));
        cancelledCard.setValue(String.valueOf(summary.cancelledRows()));
        totalCard.setHint("COUNT dari tabel riwayat");
        doneCard.setHint("SUM: +1 selesai, -1 dibuka kembali");
        cancelledCard.setHint("SUM: baris pembatalan");
    }

    private void updateCancelButton() {
        TaskProgressEntry selected = table.selected();
        cancelButton.setEnabled(selected != null && selected.getAction() == TaskProgressAction.COMPLETED);
    }

    private void cancelSelected() {
        TaskProgressEntry selected = table.selected();
        if (selected == null) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Batalkan penyelesaian tugas \"" + selected.getTaskTitle() + "\"?\n"
                        + "Tugas akan kembali berstatus belum selesai dan riwayat baru dicatat.",
                "Batalkan penyelesaian", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            source.cancel(selected.getId());
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Tidak dapat dibatalkan",
                    JOptionPane.ERROR_MESSAGE);
        }
        table.refresh();
    }

    @Override public void refresh() {
        table.setEmptyState(source.hasScope() ? "Belum ada riwayat tugas" : "Belum ada siswa terpilih",
                source.hasScope()
                        ? "Riwayat muncul setelah siswa menandai tugas selesai atau membukanya kembali."
                        : "Pilih siswa pada bagian atas halaman untuk melihat riwayat tugasnya.");
        table.refresh();
        updateCancelButton();
    }

    /** The application's source: every call goes through the service, which checks the session. */
    private static final class WorkspaceSource implements Source {
        private final Workspace workspace;

        WorkspaceSource(Workspace workspace) { this.workspace = workspace; }

        @Override public boolean hasScope() { return workspace.hasScope(); }
        @Override public boolean canCancel() { return workspace.isStudent(); }

        @Override public List<TaskProgressEntry> list(String keyword) {
            String token = workspace.session().token();
            String studentId = workspace.studentId();
            return keyword == null || keyword.isBlank()
                    ? workspace.learning().taskHistory(token, studentId)
                    : workspace.learning().searchTaskHistory(token, studentId, keyword);
        }

        @Override public TaskHistorySummary summary(String keyword) {
            return workspace.learning().taskHistorySummary(workspace.session().token(), workspace.studentId(), keyword);
        }

        @Override public void cancel(String historyId) {
            workspace.learning().voidTaskCompletion(workspace.session().token(), historyId);
            // Other pages (dashboard, progress) show the same tasks, so they must reload as well.
            workspace.notifyListeners();
        }
    }
}
