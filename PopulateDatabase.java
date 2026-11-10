import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class PopulateDatabase {

    private static final String DATA_DIR = "data/";

    public static void main(String[] args) {
        // Connect to database.
        try (Connection connection = connect();
                Statement statement = connection.createStatement();) {

            // populate data into DB
            populateShapes(connection);
            populateFares(connection);
            populateSchedules(connection);
            populateStops(connection);
            populateCoordinatePoints(connection);
            populateRoutes(connection);
            populateTrips(connection);
            populateStopVisits(connection);

        }
        catch (SQLException e) {
            e.printStackTrace();
        }

        // TODO 1: Connect to uranium using JDBC and auth.cfg

        // TODO 2: Disable auto-commit for transaction management

        // TODO 3: Populate tables in foreign-key dependency order


        // TODO 4: Commit the transaction if all inserts succeed

        // TODO 5: Roll back the transaction if an error occurs

        // TODO 6: Close the database connection
    }



    // Connect to DB:

    private static Connection connect() throws SQLException {
        Properties prop = new Properties();
        String fileName = "auth.cfg";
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

    private static void populateShapes(Connection conn) {
        // TODO: Read shapes.txt
        // TODO: Extract distinct shape_id values
        // TODO: Insert records into alabbarb.Shape
    }

    private static void populateFares(Connection conn) {
        // TODO: Read fare_attributes.txt
        // TODO: Handle missing transfers values (NULL)
        // TODO: Insert records into alabbarb.Fare
    }

    private static void populateSchedules(Connection conn) {
        // TODO: Read calendar.txt
        // TODO: Convert YYYYMMDD strings into SQL DATE values
        // TODO: Insert records into alabbarb.Schedule
    }

    private static void populateStops(Connection conn) {
        // TODO: Read stops.txt
        // TODO: Handle missing optional fields
        // TODO: Insert records into alabbarb.Stop
    }

    private static void populateCoordinatePoints(Connection conn) {
        // TODO: Read shapes.txt
        // TODO: Insert shape_id, sequence, latitude and longitude
        // TODO: Use JDBC batch inserts
    }

    private static void populateRoutes(Connection conn) {
        // TODO: Read fare_rules.txt
        // TODO: Build a Map<route_id, fare_id>
        // TODO: Read routes.txt
        // TODO: Look up the fare_id for each route
        // TODO: Insert records into alabbarb.Route
    }

    private static void populateTrips(Connection conn) {
        // TODO: Read trips.txt
        // TODO: Insert route_id, service_id and shape_id foreign keys
        // TODO: Handle missing values
        // TODO: Use JDBC batch inserts
    }

    private static void populateStopVisits(Connection conn) {
        // TODO: Read stop_times.txt
        // TODO: Preserve GTFS times exceeding 24:00:00
        // TODO: Insert trip_id, stop_sequence, arrival_time,
        //       departure_time and stop_id
        // TODO: Use JDBC batch inserts
    }

    

    // Helpers:

    private static void executeBatch(PreparedStatement stmt) throws SQLException {
        // TODO: Execute pending batch inserts
    }

    private static void verifyCounts(Connection conn) throws SQLException {
        // TODO: Query row counts for all eight tables
        // TODO: Compare counts with the source data
    }



}
