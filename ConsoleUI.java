/*
 * TransitDB - Console User Interface
 *
 * Handles the visual presentation of the TransitDB application,
 * including the welcome screen, main menu, and status messages.
 * Uses ANSI escape codes to display coloured terminal output.
 *
 * Author: Baher Alabbar
 * Date: November 10, 2026
 * 
 * ASCII Art for text generated using:
 * https://patorjk.com/software/taag/#p=display&f=Tmplr&t=Hello&x=none&v=0&h=0&w=80&we=false
 */

public class ConsoleUI {
    // ANSI colours
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";


    // Welcome screen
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
        System.out.print("\n" + CYAN + "Press Enter to Start... " + RESET);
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
                7. Compare Routes (Chart)
                8. Additional Query (TODO)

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


    // Messages

    // Input prompts
    public static void printPrompt(String message) {
        System.out.print(CYAN + message + RESET + " ");
    }

    public static void printSuccess(String message) {
        System.out.println(GREEN + message + RESET);
    }

    public static void printError(String message) {
        System.out.println(RED + message + RESET);
    }

    public static void printWarning(String message) {
        System.out.println(YELLOW + message + RESET);
    }

    private ConsoleUI() {
        // private constructor to prevent instantiation
    }
}
