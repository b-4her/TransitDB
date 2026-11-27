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
import java.util.ArrayList;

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

    /**
     * Compares two transit routes by plotting their shapes on a 2D console map.
     *
     * Uses a simplified equirectangular projection with cosine correction,
     * uniform scaling, and centering to preserve geographical proportions.
     * (More explanation is available within the implementation below)
     * 
     * Cyan represents the first route, yellow the second route,
     * and green represents overlapping map sections.
     *
     * Returns the resulting 2D matrix, or null if coordinates not found.
     *
     * Reference: (ALL THE EQUATIONS WE USED CAN BE FOUND HERE)
     * https://en.wikipedia.org/wiki/Equirectangular_projection
     */
    public String[][] compareRoutes(ArrayList<String> routes, int choice1, int choice2) {
        final int HEIGHT = 27;
        final int WIDTH = 67;

        final String CYAN = "\u001B[36m";
        final String YELLOW = "\u001B[33m";
        final String GREEN = "\u001B[32m";
        final String RESET = "\u001B[0m";

        // Correct the width since terminal characters are more tall than wide.
        // ie: The symbol we use to represent a point (█) is not a perfect square.
        final String POINT_SYMBOL = "█";
        final double WIDTH_CORRECTION = 2.0;  

        // Get the selected route IDs (zero-based indices).
        String[] selectedRoutes = {routes.get(choice1),
            routes.get(choice2)};

        ArrayList<ArrayList<double[]>> coordinates = new ArrayList<>();

        // prepared statemet
        String sql = """
            SELECT shape_pt_lat, shape_pt_lon FROM alabbarb.CoordinatePoint
            WHERE shape_id = 
                (SELECT TOP 1 shape_id  -- select most frequently used shape for that specific route
                FROM alabbarb.Trip
                WHERE route_id = ?
                GROUP BY shape_id
                ORDER BY COUNT(*) DESC, shape_id)
            ORDER BY shape_pt_sequence
            """;

        // for later normalization
        double minLat = Double.POSITIVE_INFINITY;
        double maxLat = Double.NEGATIVE_INFINITY;
        double minLon = Double.POSITIVE_INFINITY;
        double maxLon = Double.NEGATIVE_INFINITY;

        boolean foundCoords = true;
        // get coords  for both routes.
        try {
            for (String routeId : selectedRoutes) {
                ArrayList<double[]> points = new ArrayList<>();

                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, routeId);

                    try (ResultSet resultSet = stmt.executeQuery()) {
                        while (resultSet.next()) {
                            double lat = resultSet.getDouble("shape_pt_lat");
                            double lon = resultSet.getDouble("shape_pt_lon");
                            
                            points.add(new double[]{lat, lon});

                            minLat = Math.min(minLat, lat);
                            maxLat = Math.max(maxLat, lat);
                            minLon = Math.min(minLon, lon);
                            maxLon = Math.max(maxLon, lon);
                        }
                    }
                }

                if (points.isEmpty()) {
                    foundCoords = false;
                }

                coordinates.add(points);
            }

        } catch (SQLException e) {
            foundCoords = false;
        }

        // Basic explanation of why we used this method instead of normal min-max scaling:
        // In this code, we use the "Equirectangular Projection" method to approximate the 
        // Earth's surface as a flat map. Since longitude lines become closer together 
        // towards the poles and farther apart towards the equator, we use the cosine 
        // of the average latitude to correct the longitude distances. This puts both 
        // latitude and longitude on approximately the same physical scale, allowing 
        // us to plot the coordinates on a flat 2D map while preserving their geographical proportions.
        // using min-max norm is simply not enough to preserve geographical proportions
        // because the longitude and latitude will not have similar proportions and thus the 
        // plot will be slightly stretched like an egg.

        String[][] map = null;
        if (foundCoords) {
            // create the matrix. (our map)
            map = new String[HEIGHT][WIDTH];

            // fill the whole map with spaces to start filling the exact coordinates
            for (int i = 0; i < map.length; i++) {
                for (int j = 0; j < map[i].length; j++) {
                    map[i][j] = " ";
                }
            }

            // Equirectangular Projection:
            // https://en.wikipedia.org/wiki/Equirectangular_projection

            // correct longitude distances
            double midLat = (minLat + maxLat) / 2.0;
            double cosLat = Math.cos(Math.toRadians(midLat));

            double lonRange = (maxLon - minLon) * cosLat * WIDTH_CORRECTION;
            double latRange = maxLat - minLat;

            double scale = Math.min(
                (WIDTH - 1) / Math.max(lonRange, 1e-12),
                (HEIGHT - 1) / Math.max(latRange, 1e-12));

            // Center both routes within the map.
            double offstX = (WIDTH - 1 - lonRange * scale) / 2.0;
            double offstY = (HEIGHT - 1 - latRange * scale) / 2.0;

            for (int i = 0; i < 2; i++) {
                String colour = YELLOW;
                if (i == 0) {
                    colour = CYAN;
                } 

                String square = colour + POINT_SYMBOL + RESET;
                String overlap = GREEN + POINT_SYMBOL + RESET;

                for (double[] point : coordinates.get(i)) {
                    // normalize:
                    int x = (int) Math.round((point[1] - minLon) 
                        * cosLat * WIDTH_CORRECTION * scale + offstX);

                    int y = (int) Math.round((maxLat - point[0]) 
                        * scale + offstY);

                    // update the corresponding spots in the map
                    if (map[y][x].equals(" ")) {
                        map[y][x] = square;
                    } else if (!map[y][x].equals(square)) {
                        map[y][x] = overlap;
                    }
                }
            }
        }

        return map;
    }

    // helper for route chart
    public ArrayList<String> getUniqueRoutes() {
        ArrayList<String> uniqueRoutes = new ArrayList<>();

        // since route_id is primary key it would be unique automatically.
        String sql = "SELECT (route_id) FROM alabbarb.Route";
        try (Statement stmt = conn.createStatement();
            ResultSet resultset = stmt.executeQuery(sql)) {
            while (resultset.next()) {
                uniqueRoutes.add(resultset.getString(1));
            }
        } catch (Exception e) {
        }

        return uniqueRoutes;
    }

    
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
