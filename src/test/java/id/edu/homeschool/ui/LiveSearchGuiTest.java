package id.edu.homeschool.ui;

import id.edu.homeschool.model.Subject;
import id.edu.homeschool.service.UserSession;
import id.edu.homeschool.support.TestEnvironment;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** End-to-end checks: typing in the GUI search field reloads the table through SQL LIKE. */
class LiveSearchGuiTest {

    @TempDir Path temp;
    private TestEnvironment environment;
    private UserSession teacher;
    private UserSession first;

    @BeforeEach void setUp() {
        environment = new TestEnvironment(temp);
        teacher = environment.registerTeacher("Pengajar Satu", "guru1@uji.test", "GuruPassword2040");
        first = environment.registerStudent("Siswa Satu", "siswa1@uji.test", "SiswaPassword2040", "SMA");
        UserSession second = environment.registerStudent("Siswa Dua", "siswa2@uji.test", "SiswaPassword2040", "SMP");
        environment.connect(teacher, first);
        environment.connect(teacher, second);
        environment.learning.saveSubject(teacher.token(), first.accountId(), new Subject("Matematika", "Aljabar"));
        environment.learning.saveSubject(teacher.token(), first.accountId(), new Subject("IPA", "Gerak"));
        environment.learning.saveSubject(teacher.token(), second.accountId(), new Subject("Fisika", "Gerak"));
    }

    @Test void typingFiltersTheTableImmediatelyAndClearingShowsEverything() {
        AppShell shell = new AppShell(new Workspace(environment.auth, environment.connections,
                environment.learning, teacher), () -> { });
        shell.showPage("subjects");
        SubjectPage page = (SubjectPage) shell.page("subjects");

        assertEquals(2, page.table.table().getRowCount());
        page.table.search("matemat");
        assertEquals(1, page.table.table().getRowCount());
        assertEquals("Matematika", page.table.table().getValueAt(0, 0));

        page.table.search("gerak");
        assertEquals(1, page.table.table().getRowCount());
        assertEquals("IPA", page.table.table().getValueAt(0, 0));

        page.table.search("%");
        assertEquals(0, page.table.table().getRowCount());

        page.table.search("");
        assertEquals(2, page.table.table().getRowCount());
    }

    @Test void directorySearchAlsoFiltersImmediately() {
        AppShell shell = new AppShell(new Workspace(environment.auth, environment.connections,
                environment.learning, teacher), () -> { });
        shell.showPage("students");
        DirectoryPage page = (DirectoryPage) shell.page("students");

        assertEquals(2, page.table().table().getRowCount());
        page.table().search("Siswa Dua");
        assertEquals(1, page.table().table().getRowCount());
        assertEquals("Siswa Dua", page.table().table().getValueAt(0, 0));
        page.table().search("");
        assertEquals(2, page.table().table().getRowCount());
    }
}
