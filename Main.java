/*
 * TransitDB - Main Application
 *
 * Entry point for the TransitDB command-line application.
 * Handles the main menu loop, user input, input validation,
 * and navigation between database queries and management options.
 *
 * Author: Sagar Sagar & Baher Alabbar
 * Date: November 30, 2026
 */

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    /**
     * Starts the application and handles menu navigation until the user exits.
     * Collects user input, calls the appropriate database operation,
     * and displays the results through ConsoleUI.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        Scanner scnr = new Scanner(System.in);
        ConsoleLogic logic = new ConsoleLogic();

        ConsoleUI.printWelcomeScreen();

        ConsoleUI.printPrompt("\nPress Enter to Start...");
        scnr.nextLine();

        ConsoleUI.clearScreen(); // flush

        boolean isRunning = true;
        while (isRunning) {
            ConsoleUI.clearScreen();
            ConsoleUI.printMainMenu();

            // make sure the start and end are compatible with any added queries number.
            int choice = getIntInput(scnr, "Enter your choice:", 0, 12);
            ConsoleUI.clearScreen();

            switch (choice) {
                case 0: // exit
                    isRunning = false;
                    ConsoleUI.printGoodbyeMessage();
                    break;

                // Analytical Queries:

                case 1: // Daily Route Activity
                    try {
                        ConsoleUI.printSuccess("Loading 'Daily Route Activity'...\n");

                        int day = getIntInput(scnr,
                                "Enter day (1-7):", 1, 7);
                        QueryResult myresult = logic.getDailyRouteActivity(day);
                        
                        System.out.println();
                        displayResults(myresult);
                    } catch (NullPointerException npe) {
                        ConsoleUI.printError("Error: " + npe.getMessage());
                    }
                    break;
                case 2: // Stop Frequency
                    try {
                        ConsoleUI.printSuccess("Loading 'Stop Frequency'...\n");
                        ConsoleUI.printSuccess("This query shows the number of different bus routes");
                        ConsoleUI.printSuccess("serving each bus stop.");
                        QueryResult myresult = logic.getStopFrequency();
                        
                        System.out.println();
                        displayResults(myresult);
                        ConsoleUI.printWarning("\nNote: Only the top 30 stops by route count are displayed.\n");

                    } catch (NullPointerException npe) {
                        ConsoleUI.printError("Error: " + npe.getMessage());
                    }
                    break;
                case 3: // Trip Accessibility
                    try {
                        ConsoleUI.printSuccess("Loading 'Trip Accessibility'...\n");
                        QueryResult myresult3 = logic.tripAccessibility();
                        
                        System.out.println();
                        displayResults(myresult3);
                    } catch (NullPointerException npe) {
                        ConsoleUI.printError("Error: " + npe.getMessage());
                    }

                    break;
                case 4: // Ghost Stops
                    try {
                        ConsoleUI.printSuccess("Loading 'Ghost Stops'...\n");
                        QueryResult myresult4 = logic.ghostStops();
                        
                        System.out.println();
                        displayResults(myresult4);
                    } catch (NullPointerException npe) {
                        ConsoleUI.printError("Error: " + npe.getMessage());
                    }

                    break;
                case 5: // Fare Display
                    try {
                        ConsoleUI.printSuccess("Loading 'Fare Display'...\n");
                        QueryResult myresult5 = logic.fareDisplay();
                        
                        System.out.println();
                        displayResults(myresult5);
                    } catch (NullPointerException npe) {
                        ConsoleUI.printError("Error: " + npe.getMessage());
                    }

                    break;
                case 6: // Busy Stops
                    try {
                        ConsoleUI.printSuccess("Loading 'Busy Stops'...\n");
                        QueryResult myresult6 = logic.busyStops();
                        
                        System.out.println();
                        displayResults(myresult6);
                    } catch (NullPointerException npe) {
                        ConsoleUI.printError("Error: " + npe.getMessage());
                    }

                    break;

                case 7: // Route Stop Similarity
                    ConsoleUI.printSuccess("Loading 'Route Stop Similarity'...\n");

                    String route1 = getStringInput(scnr, "Enter first route ID: ").trim();
                    String route2 = getStringInput(scnr, "Enter second route ID: ").trim();
                    System.out.println();

                    try {
                        QueryResult myresult7 = logic.compareStopSimilarity(route1, route2);
                        displayResults(myresult7);
                    } catch (SQLException e) {
                        ConsoleUI.printError(e.getMessage());
                    }

                    break;
                case 8: // Route Map Comparison (Chart)
                        ConsoleUI.printSuccess("Loading 'Route Map Comparison (Chart)'...\n\n");

                        ArrayList<String> routes = logic.getUniqueRoutes();

                        if (routes.isEmpty()) {
                            ConsoleUI.printError("There are no available routes in the database!\n");
                        } else {
                            ConsoleUI.printAvailableRoutes(routes);

                            int choice1 = getIntInput(scnr,
                                "Enter your choice for the first route:",
                                1, routes.size()) - 1;

                            int choice2 = getIntInput(scnr,
                                "Enter your choice for the second route:",
                                1, routes.size()) - 1;

                            String[][] map = logic.compareRoutes(routes, choice1, choice2);

                            ConsoleUI.printRouteMap(map,
                                routes.get(choice1), routes.get(choice2));
                        }
                    break;

                // Data Exploration:

                case 9: // Browse Tables

                    ConsoleUI.printSuccess("Loading 'Browse Tables'...\n");

                    System.out.println("""
                            Please select the table you want to view:

                            1. Route
                            2. Trip
                            3. Stop
                            4. Schedule
                            5. Fare
                            6. StopVisit
                            7. Shape
                            8. CoordinatePoint
                            """);

                    int myint = getIntInput(scnr, "Enter table number:", 1, 8);

                    int myint2 = getIntInput(scnr, "Which page would you like to view?", 1, 100000);

                    int myint3 = getIntInput(scnr, "How many rows per page?", 1, 20);

                    try {
                        QueryResult myResult = logic.browseTable(myint, myint2, myint3);
                        displayResults(myResult);

                    } catch (SQLException sqe) {
                        ConsoleUI.printError("Database error: " + sqe.getMessage());
                    }

                    break;

                // Database Management:

                case 10: // Database Status
                    ConsoleUI.printSuccess("Retrieving Database Status...\n");
                    String status = logic.getDatabaseStatus();
                    ConsoleUI.printPrompt(status);
                    break;
                case 11: // Clear Database
                    ConsoleUI.printSuccess("Clearing Database...\n");

                    boolean clearSuccess = logic.clearDatabase();
                    if (clearSuccess) {
                    ConsoleUI.printSuccess("All records in the database cleared successfully.");
                    } else {
                    ConsoleUI.printError("Failed to clear records from the database.");
                    }

                    break;
                case 12: // Repopulate Database
                    ConsoleUI.printSuccess("Repopulating Database...\n");

                    boolean repopSuccess = logic.repopulateDatabase();
                    if (repopSuccess) {
                    ConsoleUI.printSuccess("Database repopulated successfully.");
                    } else {
                    ConsoleUI.printError("Failed to repopulate the database.");
                    }

                    break;
            }

            if (choice != 0) {
                ConsoleUI.printPrompt("\nPress Enter to return to the main menu...");
                scnr.nextLine();
            }
        }
    }

    /**
     * Displays a prompt and reads a line of text from the user.
     *
     * @param scnr   scanner used to read input
     * @param prompt message displayed to the user
     * @return the line entered by the user
     */
    public static String getStringInput(Scanner scnr, String prompt) {
        ConsoleUI.printPrompt(prompt);
        return scnr.nextLine();
    }

    /**
     * Reads an integer within the specified inclusive range.
     * Repeats the prompt if the input is not an integer or is outside the range.
     *
     * @param scnr   scanner used to read input
     * @param prompt message displayed to the user
     * @param start  minimum accepted value
     * @param end    maximum accepted value
     * @return the validated integer
     */
    public static int getIntInput(Scanner scnr, String prompt, int start, int end) {
        int result = -1;
        boolean validInput = false;
        while (validInput == false) {
            ConsoleUI.printPrompt(prompt);
            String input = scnr.nextLine().trim();
            try {
                result = Integer.parseInt(input);
                if (result >= start && result <= end) {
                    validInput = true;
                } else {
                    ConsoleUI.printError("Input must be between " + start + " and " + end + ".");
                }
            } catch (NumberFormatException e) {
                ConsoleUI.printError("Invalid input. Please enter a number.");
            }
        }
        return result;
    }

    /**
     * Displays query results or an appropriate message if the query failed
     * or returned no records. Non-empty results are passed to ConsoleUI.
     *
     * @param result the query result to display, or null if the query failed
     */
    public static void displayResults(QueryResult result) {
        if (result == null) {
            ConsoleUI.printError("Unable to retrieve query results.");
        } else if (result.isEmpty()) {
            ConsoleUI.printWarning("No record found.");
        } else {
            ConsoleUI.printQuery(result);
        }
    }

}
