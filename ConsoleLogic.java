/*
 * TransitDB - Application Logic
 *
 * Handles the core operations of the TransitDB application,
 * including executing database queries, retrieving database status,
 * clearing records, and repopulating the database.
 * Separates application logic from the user interface.
 *
 * Author: Sagar Sagar
 * Date: November 11, 2026
 */

import java.sql.*;

public class ConsoleLogic {
    private final String[] TABLES = {"Shape", "Fare", 
                "Schedule", "Stop", "CoordinatePoint", 
                "Route", "Trip", "StopVisit"};
    private final Connection conn;

    public ConsoleLogic() {
        try {
            this.conn = PopulateDatabase.connect();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // We will not use utility class here like the UI since we need to maintain 
        // the state of the database connection and other resources.
    }    


    // ---------------------------------------------------



    // TODO (SAGAR): create any additional methods needed for database operations, 
    // such as executing queries, retrieving results, etc.
    // Avoid using any print statement, all of that should be in Main.




    // ---------------------------------------------------

    
    public String getDatabaseStatus() {
        StringBuilder status = new StringBuilder();
        
        status.append("""
        ========== DATABASE STATUS ==========

        Server:       uranium.cs.umanitoba.ca
        Database:     cs3380
        Schema:       alabbarb

        TABLE INFORMATION

        """);

        status.append(String.format("%-20s %15s%n", "Table", "Records"));
        status.append("-------------------------------------\n");

        int total = 0;
        for (String table : this.TABLES) {
            String sql = "SELECT COUNT(*) FROM alabbarb." + table;

            try (Statement stmt = conn.createStatement();
                 ResultSet resultset = stmt.executeQuery(sql)) {
                if (resultset.next()) {
                    int count = resultset.getInt(1);
                    status.append(String.format("%-20s %,15d%n",
                                    table, count));

                    total += count;
                }
            } catch (Exception e) {
                status.append(String.format("%-20s %-15s%n",
                                    table, "NAN"));
            }
        }

        status.append("-------------------------------------\n");
        status.append(String.format("%-20s %,15d%n", "TOTAL", total));

        return status.toString();
    }

    /*
    * Deletes all records from the database in a single transaction.
    * Commits if all deletions succeed; otherwise, rolls back.
    * Returns true on success, false on failure.
    */
    public boolean  clearDatabase() {
        // loop over all the tables and delete all records
        boolean success = true;

        try {
            conn.setAutoCommit(false); // start transaction

            for (String table : this.TABLES) {
                try (Statement stmnt = conn.createStatement()) {
                    String sql = "DELETE FROM alabbarb." + table;
                    stmnt.executeUpdate(sql);
                } catch (Exception e) {
                    success = false;
                    break;
                }
            }     
        } catch (Exception e) {
            success = false;
        } 

        // commit or rollback.
        try {
            if (success) {
                conn.commit(); // commit transaction
            } else {
                conn.rollback(); // rollback transaction
            }

            conn.setAutoCommit(true); // reset auto-commit
        } catch (Exception e) {
            success = false;  // if any issue happens during commit.
        }

        return success; 
    }

    /*
    * Repopulates the database using PopulateDatabase.
    * Transaction handling is managed by PopulateDatabase.
    * Returns true if no exception is raised, false otherwise.
    */
    public boolean repopulateDatabase() {
        // just run the PopulateDatabase.main() method to repopulate the database!
        // no need for a transaction here since the PopulateDatabase class already handles transactions.
        boolean success = true;
        try {
            PopulateDatabase.main(null);
        } catch (Exception e) {
            success = false;
        }
        return success;
    }
}
