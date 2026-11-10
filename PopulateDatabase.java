/*
 * PopulateDatabase.java
 *
 * Populates the TransitDB database hosted on the University of Manitoba's
 * SQL Server (uranium) using Winnipeg Transit GTFS data files.
 *
 * Reads database credentials from auth.cfg, processes the CSV files,
 * and inserts records into eight related tables in dependency order.
 * Uses JDBC PreparedStatements and batch inserts for efficiency.
 *
 * All insertions are performed within a single transaction to prevent
 * partial population if an error occurs. Finally, the program prints
 * the row counts of all tables to verify the population.
 * 
 * Author: Baher Alabbar
 * Date: November 9, 2026
 */

import java.io.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class PopulateDatabase {

    private static final String DATA_DIR = "data/";
    private static final String AUTH_DIR = "config/";

    public static void main(String[] args) {
        // Connect to database.
        try (Connection connection = connect()) {

            System.out.println("\nDB connection created successfully!\n");

            // Disable autocommit to avoid partial population of the database in case of an error.
            connection.setAutoCommit(false);
            try {
                // populate data into DB
                System.out.println("Populating the Data into the DB...");
                populateShapes(connection);
                populateFares(connection);
                populateSchedules(connection);
                populateStops(connection);
                populateCoordinatePoints(connection);
                populateRoutes(connection);
                populateTrips(connection);
                populateStopVisits(connection);

                // check counts (check correctness of population)
                System.out.println("\nPrinting counts of rows in each table...");
                printCounts(connection);

                // complete transaction
                connection.commit();
                System.out.println("\nPopulation completed successfully!");

            } catch (Exception e) {
                connection.rollback();
                System.err.println("Population failed. Nothing populated.");
                throw e;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }



    // Connect to DB:

    private static Connection connect() throws Exception {
        Properties prop = new Properties();
        String fileName = AUTH_DIR + "auth.cfg";
        try {
            FileInputStream configFile = new FileInputStream(fileName);
            prop.load(configFile);
            configFile.close();
        } catch (FileNotFoundException ex) {
            System.out.println("Could not find config file.");
            System.exit(1);
        } catch (IOException ex) {
            System.out.println("Error reading config file.");
            System.exit(1);
        }
        String username = (prop.getProperty("username"));
        String password = (prop.getProperty("password"));

        if (username == null || password == null){
            System.out.println("Username or password not provided.");
            System.exit(1);
        }

        String connectionUrl =
                "jdbc:sqlserver://uranium.cs.umanitoba.ca:1433;"
                + "database=cs3380;"
                + "user=" + username + ";"
                + "password="+ password +";"
                + "encrypt=false;"
                + "trustServerCertificate=false;"
                + "loginTimeout=30;";


        return DriverManager.getConnection(connectionUrl);
    }



    // DB Population:  

    private static void populateShapes(Connection conn) throws Exception {
        System.out.println("Populating Shapes...");
        String sql = """
            INSERT INTO alabbarb.Shape (shape_id) VALUES (?)
        """;

        // Read shapes.txt
        try (BufferedReader reader = 
                new BufferedReader(new FileReader(DATA_DIR + "shapes.txt"));
             PreparedStatement stmnt = 
                conn.prepareStatement(sql)) {
            
            // skip header
            reader.readLine();
            
            Set<Integer> ids = new HashSet<>();
            String line = reader.readLine();
            int count = 0;

            while (line != null) {
                String[] vals = line.split(",");

                int curShapeId = Integer.parseInt(vals[0]);
                if (!ids.contains((curShapeId))) {
                    stmnt.setInt(1, curShapeId);
                    stmnt.addBatch();

                    ids.add(curShapeId);
                    count++;

                    // insert batch:
                    if (count % 1000 == 0) {
                        stmnt.executeBatch();
                    }
                }
                line = reader.readLine();

                // (We execute as batches to reduce the amount of interaction  
                // between Java and SQL, improving the overall performance.)
            }

            stmnt.executeBatch();
            // execute any remaining statements

            System.out.println("Inserted " + count + " shapes.");
        } 
    }

    private static void populateFares(Connection conn) throws Exception {
        System.out.println("Populating Fares...");
        String sql = """
            INSERT INTO alabbarb.Fare 
            (fare_id, price, currency_type, payment_method, transfers, transfer_duration) 
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        // Read fare_attributes.txt
        try (BufferedReader reader = 
                new BufferedReader(new FileReader(DATA_DIR + "fare_attributes.txt"));
             PreparedStatement stmnt = 
                conn.prepareStatement(sql)) {
            
            // skip header
            reader.readLine();
            
            String line = reader.readLine();
            int count = 0;

            while (line != null) {
                String[] vals = line.split(",");

                stmnt.setInt(1, Integer.parseInt(vals[0]));
                stmnt.setBigDecimal(2, new BigDecimal(vals[1]));
                stmnt.setString(3, vals[2]);
                stmnt.setInt(4, Integer.parseInt(vals[3]));
                stmnt.setNull(5, Types.TINYINT);
                stmnt.setInt(6, Integer.parseInt(vals[5]));
                stmnt.executeUpdate();

                count++;
                line = reader.readLine();
            }

            System.out.println("Inserted " + count + " fare(s).");
        } 
    }

    private static void populateSchedules(Connection conn) throws Exception {
        System.out.println("Populating Schedules...");
        String sql = """
            INSERT INTO alabbarb.Schedule 
            (service_id, is_sunday, is_monday, is_tuesday, is_wednesday, 
            is_thursday, is_friday, is_saturday, start_date, end_date) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        // Read calendar.txt
        try (BufferedReader reader = 
                new BufferedReader(new FileReader(DATA_DIR + "calendar.txt"));
             PreparedStatement stmnt = 
                conn.prepareStatement(sql)) {
            
            // skip header
            reader.readLine();
            
            String line = reader.readLine();
            int count = 0;

            while (line != null) {
                String[] vals = line.split(",");

                stmnt.setInt(1, Integer.parseInt(vals[0]));
                stmnt.setInt(2, Integer.parseInt(vals[1]));
                stmnt.setInt(3, Integer.parseInt(vals[2]));
                stmnt.setInt(4, Integer.parseInt(vals[3]));
                stmnt.setInt(5, Integer.parseInt(vals[4]));
                stmnt.setInt(6, Integer.parseInt(vals[5]));
                stmnt.setInt(7, Integer.parseInt(vals[6]));
                stmnt.setInt(8, Integer.parseInt(vals[7]));

                // Convert YYYYMMDD strings into SQL DATE values
                String startDateStr = vals[8];
                String endDateStr = vals[9];
                Date startDate = Date.valueOf(startDateStr.substring(0, 4) + "-" + 
                        startDateStr.substring(4, 6) + "-" + startDateStr.substring(6, 8));
                Date endDate = Date.valueOf(endDateStr.substring(0, 4) + "-" + 
                        endDateStr.substring(4, 6) + "-" + endDateStr.substring(6, 8));
                stmnt.setDate(9, startDate);
                stmnt.setDate(10, endDate);

                stmnt.addBatch();
                count++;

                // insert batch:
                if (count % 1000 == 0) {
                    stmnt.executeBatch();
                }
                line = reader.readLine();
            }

            stmnt.executeBatch();
            // execute any remaining statements

            System.out.println("Inserted " + count + " schedules.");
        } 
    }

    private static void populateStops(Connection conn) throws Exception {
        System.out.println("Populating Stops...");
        String sql = """
            INSERT INTO alabbarb.Stop 
            (stop_id, stop_code, stop_name, stop_lat, stop_lon, stop_url) 
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        // Read stops.txt
        try (BufferedReader reader = 
                new BufferedReader(new FileReader(DATA_DIR + "stops.txt"));
             PreparedStatement stmnt = 
                conn.prepareStatement(sql)) {
            
            // skip header
            reader.readLine();
            
            String line = reader.readLine();
            int count = 0;

            while (line != null) {
                String[] vals = line.split(",");
                int n = vals.length;

                if (n < 6) {
                    throw new IllegalArgumentException("Invalid stop row: " + line);
                }

                int stopId = Integer.parseInt(vals[0]);
                int stopCode = Integer.parseInt(vals[1]);

                // ensures that stop_name can contain commas by joining all values from index 2 to n-3
                String stopName = String.join(",", Arrays.copyOfRange(vals, 2, n - 3));

                double latitude = Double.parseDouble(vals[n - 3]);
                double longitude = Double.parseDouble(vals[n - 2]);

                String stopUrl = vals[n - 1];

                stmnt.setInt(1, stopId);
                stmnt.setInt(2, stopCode);
                stmnt.setString(3, stopName);
                stmnt.setDouble(4, latitude);
                stmnt.setDouble(5, longitude);
                stmnt.setString(6, stopUrl);
                stmnt.addBatch();
                count++;

                // insert batch:
                if (count % 1000 == 0) {
                    stmnt.executeBatch();
                }
                line = reader.readLine();
            }

            stmnt.executeBatch();
            // execute any remaining statements

            System.out.println("Inserted " + count + " stops.");
        } 
    }

    private static void populateCoordinatePoints(Connection conn) throws Exception {
        System.out.println("Populating Coordinate Points...");
        String sql = """
            INSERT INTO alabbarb.CoordinatePoint 
            (shape_id, shape_pt_sequence, shape_pt_lat, shape_pt_lon) 
            VALUES (?, ?, ?, ?)
        """;

        // Read shapes.txt
        try (BufferedReader reader = 
                new BufferedReader(new FileReader(DATA_DIR + "shapes.txt"));
             PreparedStatement stmnt = 
                conn.prepareStatement(sql)) {
            
            // skip header
            reader.readLine();
            
            String line = reader.readLine();
            int count = 0;

            while (line != null) {
                String[] vals = line.split(",");

                stmnt.setInt(1, Integer.parseInt(vals[0]));
                stmnt.setInt(2, Integer.parseInt(vals[3]));
                stmnt.setBigDecimal(3, new BigDecimal(vals[1]));
                stmnt.setBigDecimal(4, new BigDecimal(vals[2]));

                stmnt.addBatch();
                count++;

                // insert batch:
                if (count % 1000 == 0) {
                    stmnt.executeBatch();
                }
                line = reader.readLine();
            }

            stmnt.executeBatch();
            // execute any remaining statements

            System.out.println("Inserted " + count + " coordinate points.");
        } 
    }

    private static void populateRoutes(Connection conn) throws Exception {
        System.out.println("Populating Routes...");
        Map<String, Integer> routeFareMap = new HashMap<>();
        
        // Read fare_rules.txt (Build a Map<route_id, fare_id>)
        try (BufferedReader reader = 
                new BufferedReader(new FileReader(DATA_DIR + "fare_rules.txt"));
             ) {
                
            reader.readLine(); // skip header
            String line = reader.readLine();
            while (line != null) {
                String[] vals = line.split(",");
                int fareId = Integer.parseInt(vals[0]);
                String routeId = vals[1];
                routeFareMap.put(routeId, fareId);
                line = reader.readLine();
            }
        }

        String sql = """
            INSERT INTO alabbarb.Route 
            (route_id, route_short_name, route_long_name, route_type, 
            route_url, route_color, route_text_color, route_sort_order, fare_id) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        // Read routes.txt
        try (BufferedReader reader = 
                new BufferedReader(new FileReader(DATA_DIR + "routes.txt"));
             PreparedStatement stmnt = 
                conn.prepareStatement(sql)) {
            
            // skip header
            reader.readLine();
            
            String line = reader.readLine();
            int count = 0;

            while (line != null) {
                String[] vals = line.split(",");

                String routeId = vals[0];
                Integer fareId = routeFareMap.get(routeId);
                if (fareId == null) {
                    throw new Exception("Fare ID not found for route: " + routeId);
                }

                stmnt.setString(1, routeId);
                stmnt.setString(2, vals[1]);
                stmnt.setString(3, vals[2]);
                stmnt.setInt(4, Integer.parseInt(vals[3]));
                stmnt.setString(5, vals[4]);
                stmnt.setString(6, vals[5]);
                stmnt.setString(7, vals[6]);
                stmnt.setInt(8, Integer.parseInt(vals[7]));
                stmnt.setInt(9, fareId);

                stmnt.addBatch();
                count++;

                // insert batch:
                if (count % 1000 == 0) {
                    stmnt.executeBatch();
                }
                line = reader.readLine();
            }

            stmnt.executeBatch();
            // execute any remaining statements

            System.out.println("Inserted " + count + " routes.");
        }
    }

    private static void populateTrips(Connection conn) throws Exception {
        System.out.println("Populating Trips...");
        String sql = """
            INSERT INTO alabbarb.Trip 
            (trip_id, trip_headsign, direction_id, block_id, wheelchair_accessible, 
            route_id, shape_id, service_id) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

        // Read trips.txt
        try (BufferedReader reader = 
                new BufferedReader(new FileReader(DATA_DIR + "trips.txt"));
             PreparedStatement stmnt = 
                conn.prepareStatement(sql)) {   
        
            // skip header
            reader.readLine();
        
            String line = reader.readLine();
            int count = 0;
        
            while (line != null) {
                String[] vals = line.split(",");

                stmnt.setInt(1, Integer.parseInt(vals[2])); // trip_id
                stmnt.setString(2, vals[3]); // trip_headsign
                stmnt.setInt(3, Integer.parseInt(vals[4])); // direction_id
                stmnt.setString(4, vals[5]); // block_id
                stmnt.setInt(5, Integer.parseInt(vals[7])); // wheelchair_accessible
                stmnt.setString(6, vals[0]); // route_id
                stmnt.setInt(7, Integer.parseInt(vals[6])); // shape_id
                stmnt.setInt(8, Integer.parseInt(vals[1])); // service_id

                stmnt.addBatch();
                count++;

                // insert batch:
                if (count % 1000 == 0) {
                    stmnt.executeBatch();
                }
                line = reader.readLine();
            }

            stmnt.executeBatch();
            // execute any remaining statements

            System.out.println("Inserted " + count + " trips.");
        }
    }

    private static void populateStopVisits(Connection conn) throws Exception {
        System.out.println("Populating StopVisits...");
        String sql = """
            INSERT INTO alabbarb.StopVisit 
            (trip_id, stop_sequence, arrival_time, departure_time, stop_id) 
            VALUES (?, ?, ?, ?, ?)
        """;

        // Read stop_times.txt
        try (BufferedReader reader = 
                new BufferedReader(new FileReader(DATA_DIR + "stop_times.txt"));
             PreparedStatement stmnt = 
                conn.prepareStatement(sql)) {   
        
            // skip header
            reader.readLine();
        
            String line = reader.readLine();
            int count = 0;
        
            while (line != null) {
                String[] vals = line.split(",");

                stmnt.setInt(1, Integer.parseInt(vals[0])); // trip_id
                stmnt.setInt(2, Integer.parseInt(vals[4])); // stop_sequence
                stmnt.setString(3, vals[1]); // arrival_time
                stmnt.setString(4, vals[2]); // departure_time
                stmnt.setInt(5, Integer.parseInt(vals[3])); // stop_id

                stmnt.addBatch();
                count++;

                // insert batch:
                if (count % 1000 == 0) {
                    stmnt.executeBatch();
                }
                line = reader.readLine();
            }

            stmnt.executeBatch();
            // execute any remaining statements

            System.out.println("Inserted " + count + " stop visits.");
        }
    }



    // Helpers:

    private static void printCounts(Connection conn) throws Exception {
        String[] tables = {"Shape", "Fare", "Schedule", "Stop", "CoordinatePoint", 
                "Route", "Trip", "StopVisit"};

        for (String table : tables) {
            String sql = "SELECT COUNT(*) FROM alabbarb." + table;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    System.out.println("Table " + table + " has " + count + " rows.");
                }
            }
        }
    }
}
