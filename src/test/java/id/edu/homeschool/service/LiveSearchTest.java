package id.edu.homeschool.service;

import id.edu.homeschool.model.Subject;
import id.edu.homeschool.support.TestEnvironment;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Service level checks: SQL search keeps the role, connection and ownership guards. */
class LiveSearchTest {

    @TempDir Path temp;
    private TestEnvironment environment;
    private UserSession teacher;
    private UserSession student;

    @BeforeEach void setUp() {
        environment = new TestEnvironment(temp);
        teacher = environment.registerTeacher("Pengajar Satu", "guru1@uji.test", "GuruPassword2040");
        student = environment.registerStudent("Siswa Satu", "siswa@uji.test", "SiswaPassword2040", "SMA");
        environment.connect(teacher, student);
        environment.learning.saveSubject(teacher.token(), student.accountId(), new Subject("Matematika", "Aljabar dasar"));
        environment.learning.saveSubject(teacher.token(), student.accountId(), new Subject("IPA", "Gerak dan gaya"));
    }

    @Test void teacherSearchOnlyReturnsRecordsOfTheSelectedStudent() {
        assertEquals(1, environment.learning.searchSubjects(teacher.token(), student.accountId(), "aljabar").size());
        assertEquals("Matematika", environment.learning.searchSubjects(teacher.token(), student.accountId(), "aljabar")
                .getFirst().getName());
        assertTrue(environment.learning.searchSubjects(teacher.token(), student.accountId(), "gerak").getFirst()
                .getName().equals("IPA"));
        assertEquals(2, environment.learning.searchSubjects(teacher.token(), student.accountId(), "").size());
    }

    @Test void studentMaySearchOwnRecordsButNotAnotherScope() {
        assertEquals(1, environment.learning.searchSubjects(student.token(), student.accountId(), "matematika").size());
        assertThrows(SecurityException.class,
                () -> environment.learning.searchSubjects(student.token(), "akun-lain", "matematika"));
    }

    @Test void unauthorizedTeacherIsDenied() {
        UserSession other = environment.registerTeacher("Pengajar Dua", "guru2@uji.test", "GuruPassword2040");
        assertThrows(SecurityException.class,
                () -> environment.learning.searchSubjects(other.token(), student.accountId(), "matematika"));
    }

    @Test void directorySearchUsesTheAccountTable() {
        assertEquals(1, environment.learning.searchStudentSummaries(teacher.token(), "Siswa Satu").size());
        assertTrue(environment.learning.searchStudentSummaries(teacher.token(), "tidak ada").isEmpty());
        assertEquals(1, environment.learning.searchStudentSummaries(teacher.token(), "").size());
    }
}
