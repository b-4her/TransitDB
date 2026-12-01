
/*
 * TransitDB - Query Result
 *
 * Stores the column names and rows returned by a database query.
 * Allows query results to be passed from the application logic
 * to the user interface for display.
 *
 * Author: Sagar Sagar
 * Date: November 30, 2026
 */

import java.util.List;

public class QueryResult {

    private final List<String> columnNames;
    private final List<List<Object>> rows;

    /**
     * Creates a QueryResult containing column names and rows.
     *
     * @param columnNames list of column names returned by the query
     * @param rows        list of rows returned by the query
     */
    public QueryResult(List<String> columnNames, List<List<Object>> rows) {
        this.columnNames = columnNames;
        this.rows = rows;
    }

    /**
     * Returns the column names of the query result.
     *
     * @return list of column names
     */
    public List<String> getColumnNames() {
        return this.columnNames;
    }

    /**
     * Returns the rows of the query result.
     *
     * @return list of rows containing the column values
     */
    public List<List<Object>> getRows() {
        return this.rows;
    }

    // this will check if query returned 0 rows
    public boolean isEmpty() {
        return rows.size() == 0;

    }
}
