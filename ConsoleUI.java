public class ConsoleUI {
    private ConsoleUI() {
        // private constructor to prevent instantiation
    }

    // ANSI colours
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";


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
        System.out.println();
    }

    // Main menu
    public static void printMainMenu() {
        System.out.println(CYAN + """
               ┏┳┓       •   ┳┓┳┓
                ┃ ┏┓┏┓┏┓┏┓╋  ┃┃┣┫
                ┻ ┛ ┗┻┛┗┛┗┗  ┻┛┻┛

                ==========================

                1. Daily Route Activity
                2. Stop Frequency
                3. Accessibility
                4. Ghost Stops
                5. Fare Display
                6. Busy Stops
                7. Browse All Tables
                0. Exit

                ==========================
                """ + RESET);
    }

    // Messages
    public static void printSuccess(String message) {
        System.out.println(GREEN + message + RESET);
    }

    public static void printError(String message) {
        System.out.println(RED + message + RESET);
    }

    public static void printWarning(String message) {
        System.out.println(YELLOW + message + RESET);
    }

}
