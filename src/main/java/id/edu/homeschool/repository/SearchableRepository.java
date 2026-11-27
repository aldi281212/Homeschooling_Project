package id.edu.homeschool.repository;

import java.util.List;

/**
 * Optional DAO capability for repositories backed by searchable text columns.
 * Implementations must bind the keyword as a parameter, never concatenate it into SQL.
 */
public interface SearchableRepository<T> {

    /**
     * Finds rows whose whitelisted columns match the keyword using SQL {@code LIKE}.
     * A blank keyword returns every row, so clearing the GUI search field shows all data again.
     *
     * @param keyword keyword typed by the user; always bound through a prepared statement
     * @param columns column names checked against a fixed identifier whitelist by the DAO
     * @return matching rows in the same order as a normal {@code findAll()}
     */
    List<T> findByKeyword(String keyword, String... columns);
}
