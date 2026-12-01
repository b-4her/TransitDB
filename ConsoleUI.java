/*
 * TransitDB - Console User Interface
 *
 * Handles the visual presentation of the TransitDB application,
 * including the welcome screen, main menu, and status messages.
 * Uses ANSI escape codes to display coloured terminal output.
 *
 * Author: Baher Alabbar & Sagar Sagar
 * Date: November 30, 2026
 * 
 * ASCII Art for text generated using:
 * https://patorjk.com/software/taag/#p=display&f=Tmplr&t=Hello&x=none&v=0&h=0&w=80&we=false
 * https://www.asciiart.eu/
 */

import java.util.List;

public class ConsoleUI {
    // ANSI colours
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";

    private ConsoleUI() {
        // (private constructor to prevent instantiation)
        // This is a utility class with static methods only.
        // For the purpose of this application, using singleton
        // or any other design patterns can make things unnecessarily complex.
    }

    // Messages

    /**
     * Displays an input prompt in cyan without moving to a new line.
     *
     * @param message the prompt to display
     */
    public static void printPrompt(String message) {
        System.out.print(CYAN + message + RESET + " ");
    }

    /**
     * Displays a success message in green.
     *
     * @param message the message to display
     */
    public static void printSuccess(String message) {
        System.out.println(GREEN + message + RESET);
    }

    /**
     * Displays an error message in red.
     *
     * @param message the error message to display
     */
    public static void printError(String message) {
        System.out.println(RED + message + RESET);
    }

    /**
     * Displays a warning message in yellow.
     *
     * @param message the warning message to display
     */
    public static void printWarning(String message) {
        System.out.println(YELLOW + message + RESET);
    }

    // Clear the terminal screen
    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
        System.out.println("\n\n");
    }

    // Pages:

    // Welcome screen
    public static void printWelcomeScreen() {
        System.out.println("\n" + CYAN + """
                ______________________________________________
                /                                              \\
                /            UNIVERSITY OF MANITOBA              \\
                |  ______  ______  ______  ______        ______   |
                | |      ||      ||      ||      |      |      |  |
                | |      ||      ||      ||      |      |      |  |____
                | |______||______||______||______|      |______|  |    \\___
                |                                           |  ||  |        \\
                |                 TRANSIT DB                |  ||  |         |
                |  ======================================== |  ||  |         |
                |___________________________________________|__||__|_________|
                    /---\\                                          /---\\
                   |  O  |                                        |  O  |
                    \\___/                                          \\___/

                    """ + RESET);

        System.out.println("Welcome to TransitDB!");
        System.out.println("Explore Winnipeg's public transit network through interactive queries.");

        System.out.println("\n" + YELLOW
                + "Tip: For the best experience, maximize your terminal window."
                + RESET);
    }

    // Main menu
    public static void printMainMenu() {
        System.out.println(CYAN + """
                ┏┳┓       •   ┳┓┳┓
                 ┃ ┏┓┏┓┏┓┏┓╋  ┃┃┣┫
                 ┻ ┛ ┗┻┛┗┛┗┗  ┻┛┻┛

                 ==============================

                 ANALYTICAL QUERIES

                 1. Daily Route Activity
                 2. Stop Frequency
                 3. Trip Accessibility
                 4. Ghost Stops
                 5. Fare Display
                 6. Busy Stops
                 7. Route Stop Similarity
                 8. Route Map Comparison (Chart)

                 DATA EXPLORATION

                 9. Browse Tables

                 DATABASE MANAGEMENT

                 10. Database Status
                 11. Clear Database
                 12. Repopulate Database

                 0. Exit

                 ==============================
                 """ + RESET);
    }

    // Goodbye message
    public static void printGoodbyeMessage() {
        System.out.println(GREEN + """

                +----------------------------------+
                |        TRANSIT DB TERMINAL       |
                +----------------------------------+
                |  DESTINATION       STATUS        |
                |  Home              DEPARTED      |
                +----------------------------------+

                Thank you for using TransitDB!
                    See you next time!

                """ + RESET);
    }

    /**
     * Displays query results in a formatted table containing
     * column headings and rows.
     *
     * Adjusts column widths to fit within 120 characters and
     * shortens long values to maintain proper alignment.
     * Displays a warning for empty results and an error
     * message if the query result is null.
     *
     * @param result the query result containing columns and rows
     */
    public static void printQuery(QueryResult result) {
        if (result != null) {
            if (result.isEmpty()) {
                printWarning("No record found.");
                return;
            }
            // Calculate column width based on the number of columns.
            // Each column has a maximum width of 25 characters.
            int width = Math.min(25, 120 / result.getColumnNames().size());
            // Left-align the contents of each column.
            String format = "%-" + width + "s";

            // Print column headings
            for (String column : result.getColumnNames()) {
                // Shorten long column headings to maintain alignment.
                if (column.length() > width - 1) {
                    column = column.substring(0, width - 4) + "...";
                }

                System.out.printf(format, column);
            }
            System.out.println();

            // Print separator
            for (int i = 0; i < result.getColumnNames().size(); i++) {
                System.out.print("-".repeat(width));
            }
            System.out.println();

            // Print table rows
            for (List<Object> row : result.getRows()) {
                for (Object value : row) {
                    // Convert each value to text and handle SQL NULL values.
                    String text = (value == null) ? "NULL" : value.toString();

                    // Shorten long values and leave space between columns.
                    if (text.length() > width - 1) {
                        text = text.substring(0, width - 4) + "...";
                    }

                    System.out.printf(format, text);
                }
                System.out.println();
            }
        } else {
            printError("Unable to retrieve query results.");
        }
    }


    // Map chart helpers:

    /**
     * Displays available routes in a numbered, four-column layout.
     * @param routes the list of available route IDs
     */
    public static void printAvailableRoutes(List<String> routes) {
        printPrompt("AVAILABLE ROUTES");
        printPrompt("-----------------------\n\n");

        for (int i = 0; i < routes.size(); ++i) {
            System.out.print(String.format("%-23s",
                (i + 1) + ". " + CYAN + routes.get(i) + RESET));

            if ((i + 1) % 4 == 0) {
                System.out.println();
            }
        }

        System.out.println();
    }


    /**
     * Displays the route comparison map with a coloured legend
     * identifying both routes and their overlapping areas.
     * @param map the generated route comparison grid
     * @param route1 the first route ID
     * @param route2 the second route ID
     */
    public static void printRouteMap(String[][] map, String route1, String route2) {
        if (map == null) {
            printError("""
                Something went wrong! At least one of the
                routes doesn't have any coordinates.\n
                """);
            return;
        }

        printPrompt("\n======== ROUTE COMPARISON: ========\n\n");

        // Print map legend
        System.out.print(CYAN + "█ Route " + route1 + RESET);
        System.out.print(YELLOW + "  █ Route " + route2 + RESET);
        System.out.print(GREEN + "  █ Overlap" + RESET);
        System.out.println("\n");

        // Print map
        for (String[] row : map) {
            for (String cell : row) {
                System.out.print(cell);
            }
            System.out.println();
        }
    }
}
