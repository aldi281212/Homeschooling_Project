package id.edu.homeschool.model;

/**
 * Totals of the task history table, computed by SQLite with COUNT and SUM over the same rows the
 * table shows.
 *
 * @param totalRows        COUNT(*) of history rows
 * @param currentlyDone    SUM(+1 for COMPLETED, -1 for REOPENED): tasks that are completed right now
 * @param cancelledRows    SUM(1) of rows that cancelled an earlier completion
 */
public record TaskHistorySummary(int totalRows, int currentlyDone, int cancelledRows) { }
