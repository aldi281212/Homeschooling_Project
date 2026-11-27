package id.edu.homeschool.repository;

import id.edu.homeschool.model.Subject;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** DAO level checks for the SQLite LIKE search used by live search. */
class SqliteSearchTest {

    @TempDir Path temp;

    @SuppressWarnings("unchecked")
    private SearchableRepository<Subject> subjects(ApplicationRepositories repositories) {
        return (SearchableRepository<Subject>) repositories.subjects();
    }

    @Test void findByKeywordMatchesLikeAndBlankRestoresAllRows() {
        ApplicationRepositories repositories = new ApplicationRepositories(temp);
        repositories.subjects().save(new Subject("Matematika", "Aljabar dasar"));
        repositories.subjects().save(new Subject("Bahasa Indonesia", "Teks eksplanasi"));
        SearchableRepository<Subject> dao = subjects(repositories);

        assertEquals(1, dao.findByKeyword("matematika", "name", "description").size());
        assertEquals(1, dao.findByKeyword("EKSPLANASI", "name", "description").size());
        assertEquals(2, dao.findByKeyword("a", "name", "description").size());
        assertEquals(2, dao.findByKeyword("", "name", "description").size());
        assertEquals(2, dao.findByKeyword(null, "name", "description").size());
    }

    @Test void keywordIsBoundAsAParameterAndWildcardsAreLiteral() {
        ApplicationRepositories repositories = new ApplicationRepositories(temp);
        repositories.subjects().save(new Subject("Matematika", "Aljabar dasar"));
        SearchableRepository<Subject> dao = subjects(repositories);

        assertTrue(dao.findByKeyword("' OR 1=1 --", "name", "description").isEmpty());
        assertTrue(dao.findByKeyword("%", "name", "description").isEmpty());
        assertTrue(dao.findByKeyword("_", "name", "description").isEmpty());
        assertEquals(1, dao.findByKeyword("Aljabar", "description").size());
    }
}
