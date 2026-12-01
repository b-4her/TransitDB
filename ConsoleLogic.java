/*
 * TransitDB - Application Logic
 *
 * Handles the core operations of the TransitDB application,
 * including executing database queries, retrieving database status,
 * clearing records, and repopulating the database.
 * Separates application logic from the user interface.
 *
 * Author: Sagar Sagar & Baher
 * Date: November 30, 2026
 */

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ConsoleLogic {
    // Allowed tables in the same order as the Browse Tables menu.
    private final String[] TABLES = {
            "Route", "Trip", "Stop", "Schedule",
            "Fare", "StopVisit", "Shape", "CoordinatePoint"
    };
    // Each entry contains the sorting columns for the corresponding table.
    private final String[] ORDER_COLUMNS = {
            "route_id", "trip_id", "stop_id", "service_id",
            "fare_id", "trip_id, stop_sequence",
            "shape_id", "shape_id, shape_pt_sequence"
    };
    private final Connection conn;

    /**
     * Opens the database connection used by this class.
     *
     * @throws RuntimeException if the connection cannot be established
     */
    public ConsoleLogic() {
        try {
            this.conn = PopulateDatabase.connect();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // We will not use utility class here like the UI since we need to maintain
        // the state of the database connection and other resources.
    }

    // Database query execution and result processin
    /*
     * -------------------------DO NOT DELETE---------------------
     * Approaches tried:
     * Best: executeQuery(String sql, Object... params) then use
     * statment.setObject(i+1, value)
     * Worst: Directly using setInt() and setString() to assign values to
     * placeholders
     * Other: DuckTyping using instanceOf
     * Method Overloading but it cant handle all possible inputs
     * executeQuery(PreparedStatement statement) but it breaks the n tier
     * architecture
     * 
     */

    /**
     * Executes a parameterized SQL query and stores its column labels and rows.
     * Supports integer and string parameters and closes JDBC resources after use.
     *
     * @param sql    SQL query to execute
     * @param params parameter values in placeholder order (empty if none)
     * @return the query result containing column names and rows
     * @throws SQLException             if the database operation fails
     * @throws IllegalArgumentException if a parameter type is unsupported
     */
    private QueryResult executeQuery(String sql, List<Object> params) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                Object value = params.get(i);

                if (value instanceof Integer) {
                    statement.setInt(i + 1, (Integer) value);
                } else if (value instanceof String) {
                    statement.setString(i + 1, (String) value);
                } else {
                    throw new IllegalArgumentException("Unsupported parameter type");
                }
            }

            try (ResultSet rs = statement.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();

                int columncount = meta.getColumnCount();
                List<String> columns = new ArrayList<>();
                List<List<Object>> rows = new ArrayList<>();

                // get column names
                for (int i = 1; i <= columncount; i++) {
                    String label = meta.getColumnLabel(i);
                    columns.add(label);
                }
                // get rows
                while (rs.next()) {
                    List<Object> row = new ArrayList<>();

                    for (int i = 1; i <= columncount; i++) {
                        row.add(rs.getObject(i));
                    }

                    rows.add(row);
                }

                return new QueryResult(columns, rows);
            }

        }

    }

    /**
     * Counts scheduled trips for each route on the selected weekday.
     * Includes routes with no scheduled trips on that day.
     *
     * @param day weekday number (1 = Monday, 7 = Sunday)
     * @return routes and trip counts, or null if the query fails
     * @throws IllegalArgumentException if the weekday is outside the valid range
     */
    public QueryResult getDailyRouteActivity(int day) {
        String str = "";
        List<Object> myList = new ArrayList<>();
        try {

            if (day == 1) {
                str = "is_monday";
            } else if (day == 2) {
                str = "is_tuesday";
            } else if (day == 3) {
                str = "is_wednesday";
            } else if (day == 4) {
                str = "is_thursday";
            } else if (day == 5) {
                str = "is_friday";
            } else if (day == 6) {
                str = "is_saturday";
            } else if (day == 7) {
                str = "is_sunday";
            } else {
                throw new IllegalArgumentException("Invalid day");
            }

            String myquery = "SELECT R.route_id, R.route_short_name, R.route_long_name, " +
                    "(SELECT COUNT(*) " +
                    "FROM alabbarb.Trip T " +
                    "JOIN alabbarb.Schedule S ON T.service_id = S.service_id " +
                    "WHERE T.route_id = R.route_id " +
                    "AND S." + str + " = ?) AS trip_count " +
                    "FROM alabbarb.Route R " +
                    "ORDER BY trip_count DESC";

            myList.add(1);
            return executeQuery(myquery, myList);
        } catch (SQLException sqe) {
            sqe.printStackTrace();
            return null;
        }

    }

    /**
     * Counts the distinct routes serving each stop, including unused stops.
     * Orders stops by the number of routes serving them in descending order.
     *
     * @return stop details and route counts, or null if the query fails
     */
    public QueryResult getStopFrequency() {
        try {
            String myQuery = """
                    SELECT TOP 30
                        S.stop_id,
                        S.stop_name,
                        COUNT(DISTINCT T.route_id) AS route_count

                    FROM alabbarb.Stop S

                    LEFT JOIN alabbarb.StopVisit SV
                        ON S.stop_id = SV.stop_id

                    LEFT JOIN alabbarb.Trip T
                        ON SV.trip_id = T.trip_id

                    GROUP BY S.stop_id, S.stop_name

                    ORDER BY route_count DESC, S.stop_id;
                    """;

            return executeQuery(myQuery, List.of());

        } catch (SQLException sqe) {
            sqe.printStackTrace();
            return null;
        }
    }

    /**
     * Counts scheduled trips grouped by their wheelchair accessibility status.
     *
     * @return accessibility statuses and trip counts, or null if the query fails
     */
    public QueryResult tripAccessibility() {
        try {
            String myquery = """
                    SELECT
                        wheelchair_accessible,
                        COUNT(*) AS trip_count
                    FROM alabbarb.Trip
                    GROUP BY wheelchair_accessible
                    ORDER BY wheelchair_accessible;
                    """;

            return executeQuery(myquery, List.of());

        } catch (SQLException sqe) {
            sqe.printStackTrace();
            return null;
        }
    }

    /**
     * Finds stops that do not have any scheduled stop visits.
     *
     * @return unused stops, or null if the query fails
     */
    public QueryResult ghostStops() {
        try {
            String myquery = """
                    SELECT
                        S.stop_id,
                        S.stop_code,
                        S.stop_name,
                        S.stop_lat,
                        S.stop_lon
                    FROM alabbarb.Stop S
                    WHERE S.stop_id NOT IN (
                        SELECT SV.stop_id
                        FROM alabbarb.StopVisit SV
                        WHERE SV.stop_id IS NOT NULL
                    );
                    """;

            return executeQuery(myquery, List.of());

        } catch (SQLException sqe) {
            sqe.printStackTrace();
            return null;
        }
    }

    /**
     * Retrieves route details together with the fare and transfer rules
     * assigned to each route.
     *
     * @return route and fare details, or null if the query fails
     */
    public QueryResult fareDisplay() {
        try {
            String myquery = """
                    SELECT
                        R.route_id,
                        R.route_short_name,
                        R.route_long_name,
                        F.fare_id,
                        F.price,
                        F.currency_type,
                        F.payment_method,
                        F.transfers,
                        F.transfer_duration
                    FROM alabbarb.Route R
                    JOIN alabbarb.Fare F
                        ON R.fare_id = F.fare_id
                    ORDER BY F.currency_type, F.price, R.route_id;
                    """;

            return executeQuery(myquery, List.of());

        } catch (SQLException sqe) {
            sqe.printStackTrace();
            return null;
        }
    }

    /**
     * Finds stops served by every route in the database.
     * Uses EXCEPT to find missing routes and NOT EXISTS to keep stops
     * for which no routes are missing.
     *
     * @return stops served by every route, or null if the query fails
     */
    public QueryResult busyStops() {
        try {
            String myquery = """
                    SELECT
                        S.stop_id,
                        S.stop_name
                    FROM alabbarb.Stop S
                    WHERE NOT EXISTS (
                        SELECT R.route_id
                        FROM alabbarb.Route R

                        EXCEPT

                        SELECT T.route_id
                        FROM alabbarb.Trip T
                        JOIN alabbarb.StopVisit SV
                            ON T.trip_id = SV.trip_id
                        WHERE SV.stop_id = S.stop_id
                    );
                    """;

            return executeQuery(myquery, List.of());

        } catch (SQLException sqe) {
            sqe.printStackTrace();
            return null;
        }
    }

    /**
     * Retrieves a page of records from a selected database table.
     * Uses CTEs and EXCEPT to exclude records belonging to earlier pages.
     *
     * @param tableChoice table number from the Browse Tables menu (1 to 8)
     * @param page        page number starting at 1
     * @param pageSize    maximum number of rows per page (1 to 20)
     * @return the requested page of records
     * @throws SQLException             if the database operation fails
     * @throws IllegalArgumentException if the browsing parameters are invalid
     */
    public QueryResult browseTable(int tableChoice, int page, int pageSize) throws SQLException {
        if (tableChoice < 1 || tableChoice > TABLES.length
                || page < 1 || pageSize < 1 || pageSize > 20) {
            throw new IllegalArgumentException("Invalid browsing parameters.");
        }
        String table = TABLES[tableChoice - 1];
        String order = ORDER_COLUMNS[tableChoice - 1];

        String sql = "WITH firstRows AS ("
                + "SELECT TOP (?) * FROM alabbarb." + table
                + " ORDER BY " + order + "), "
                + "previousRows AS ("
                + "SELECT TOP (?) * FROM alabbarb." + table
                + " ORDER BY " + order + ") "
                + "SELECT * FROM firstRows "
                + "EXCEPT SELECT * FROM previousRows "
                + "ORDER BY " + order;

        ArrayList<Object> mylist = new ArrayList<>();
        Integer num = page * pageSize;
        Integer num2 = (page - 1) * pageSize;
        mylist.add(num);
        mylist.add(num2);
        return executeQuery(sql, mylist);
    }

    /**
     * Compares two routes by counting their distinct stops and shared stops.
     * Uses CTEs and INTERSECT to calculate the percentage of stops shared
     * relative to each route. Returns no rows if either route has no stops.
     *
     * @param route1 ID of the first route
     * @param route2 ID of the second route
     * @return stop counts and overlap percentages for the two routes
     * @throws SQLException if the database operation fails
     */
    public QueryResult compareStopSimilarity(String route1, String route2) throws SQLException {

        String myquery = """
                WITH route1_count AS (
                    SELECT COUNT(DISTINCT V.stop_id) AS r1_count
                    FROM alabbarb.Trip T
                    JOIN alabbarb.StopVisit V
                        ON T.trip_id = V.trip_id
                    WHERE T.route_id = ?
                ),

                route2_count AS (
                    SELECT COUNT(DISTINCT V.stop_id) AS r2_count
                    FROM alabbarb.Trip T
                    JOIN alabbarb.StopVisit V
                        ON T.trip_id = V.trip_id
                    WHERE T.route_id = ?
                ),

                intersec_count AS (
                    SELECT COUNT(*) AS common_count
                    FROM (
                        SELECT V.stop_id
                        FROM alabbarb.Trip T
                        JOIN alabbarb.StopVisit V
                            ON T.trip_id = V.trip_id
                        WHERE T.route_id = ?

                        INTERSECT

                        SELECT V.stop_id
                        FROM alabbarb.Trip T
                        JOIN alabbarb.StopVisit V
                            ON T.trip_id = V.trip_id
                        WHERE T.route_id = ?
                    ) AS common_stops
                )

                SELECT
                    r1.r1_count AS route1_stops,
                    r2.r2_count AS route2_stops,
                    inter.common_count AS common_stops,
                    inter.common_count * 100.0 / r1.r1_count AS r1_percentage,
                    inter.common_count * 100.0 / r2.r2_count AS r2_percentage

                FROM route1_count AS r1,
                     route2_count AS r2,
                     intersec_count AS inter

                WHERE r1.r1_count > 0 AND r2.r2_count > 0;
                """;

        List<Object> para = new ArrayList<>();
        // eacb route ID used twice, once for stop count and once for the intersection
        para.add(route1);
        para.add(route2);
        para.add(route1);
        para.add(route2);

        return executeQuery(myquery, para);
    }

    /**
     * Returns a copy of the allowed table names in menu order.
     *
     * @return array of available table names
     */
    public String[] getAvailableTables() {
        return TABLES.clone();
    }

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

                            // compute required stats for normalization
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

    /**
     * Builds a database status report with record counts for each table.
     * Displays NAN for tables whose counts could not be retrieved.
     *
     * @return formatted status report with the total of successfully counted
     *         records
     */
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
    public boolean clearDatabase() {
        // loop over all the tables and delete all records
        boolean success = true;
        
        String[] deletionOrder = { // deletion order to avoid foreign key constraint violations
            "StopVisit",
            "Trip",
            "CoordinatePoint",
            "Route",
            "Stop",
            "Schedule",
            "Fare",
            "Shape"
        };

        try {
            conn.setAutoCommit(false); // start transaction

            for (String table : deletionOrder) {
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
            success = false; // if any issue happens during commit.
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
        // no need for a transaction here since the PopulateDatabase class already
        // handles transactions.
        boolean success = true;
        try {
            PopulateDatabase.main(null);
        } catch (Exception e) {
            success = false;
        }
        return success;
    }
}


