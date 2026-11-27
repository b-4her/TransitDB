/*
 * TransitDB - Main Application
 *
 * Entry point for the TransitDB command-line application.
 * Handles the main menu loop, user input, input validation,
 * and navigation between database queries and management options.
 *
 * Author: Baher Alabbar
 * Date: November 10, 2026
 */

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scnr = new Scanner(System.in);
        ConsoleLogic logic = new ConsoleLogic();

        ConsoleUI.printWelcomeScreen();

        ConsoleUI.printPrompt("\nPress Enter to Start...");
        scnr.nextLine();

        ConsoleUI.clearScreen();  // flush

        boolean isRunning = true;
        while(isRunning) {
            ConsoleUI.clearScreen();
            ConsoleUI.printMainMenu();
            
            // make sure the start and end are compatible with any added queries number.
            int choice = getIntInput(scnr, "Enter your choice:", 0, 11);
            ConsoleUI.clearScreen();

            switch (choice) {
                case 0: // exit
                    isRunning = false;
                    ConsoleUI.printGoodbyeMessage();
                    break;

                // Analytical Queries:

                case 1: // Daily Route Activity
                    ConsoleUI.printSuccess("Loading 'Daily Route Activity'...\n");
                    // TODO : TAKE INPUT HERE FOR THE DAY, THEN PASS IT TO THE LOGIC (AVOID TAKING INPUT IN LOGIC)
                    break;
                case 2: // Stop Frequency
                    ConsoleUI.printSuccess("Loading 'Stop Frequency'...\n");
                    // TODO
                    break;
                case 3: // Trip Accessibility
                    ConsoleUI.printSuccess("Loading 'Trip Accessibility'...\n");
                    // TODO
                    break;
                case 4: // Ghost Stops
                    ConsoleUI.printSuccess("Loading 'Ghost Stops'...\n");
                    // TODO
                    break;
                case 5: // Fare Display
                    ConsoleUI.printSuccess("Loading 'Fare Display'...\n");
                    // TODO
                    break;
                case 6: // Busy Stops
                    ConsoleUI.printSuccess("Loading 'Busy Stops'...\n");
                    // TODO
                    break;

                case 7: // Compare Routes (Chart)
                    ConsoleUI.printSuccess("Loading 'Compare Routes' (Chart)...\n\n");

                    // colours needed for printing the map in a pretty way.
                    final String CYAN = "\u001B[36m";
                    final String YELLOW = "\u001B[33m";
                    final String GREEN = "\u001B[32m";
                    final String RESET = "\u001B[0m";

                    ArrayList<String> routes = logic.getUniqueRoutes();
                    if (routes.isEmpty()) {
                        ConsoleUI.printError("There are no available routes in the data base!\n");
                    } else {
                        ConsoleUI.printPrompt("AVAILABLE ROUTES");
                        ConsoleUI.printPrompt("-----------------------\n\n");

                        // print available routes in a pretty way
                        for (int i = 0; i < routes.size(); ++i) {
                            System.err.print(
                                String.format(
                                "%-23s", i+1 + 
                                ". " + CYAN + routes.get(i) + RESET));

                            if ((i+1) % 4 == 0) {
                                System.out.println();
                            }
                        }
                        
                        System.out.println();
                        int choice1 = getIntInput(scnr, 
                            "Enter your choice for the first route:"
                            , 1, routes.size()+1) - 1;
                        
                        int choice2 = getIntInput(scnr, 
                            "Enter your choice for the second route:"
                            , 1, routes.size()+1) - 1;

                        ConsoleUI.printPrompt("\n======== ROUTE COMPARISON: ========\n\n");

                        String[][] map = logic.compareRoutes(routes, choice1, choice2);

                        if (map == null) {
                            ConsoleUI.printError("""
                                                 Something went wrong! At least one of the 
                                                 routes doesn't have any coordiantes.\n
                                                 """);
                        } else {
                            // print map info:
                            System.out.print(CYAN + "█ Route " + routes.get(choice1) + RESET);
                            System.out.print(YELLOW + "  █ Route " + routes.get(choice2) + RESET);
                            System.out.print(GREEN + "  █ Overlap " + routes.get(choice2) + RESET);
                            System.out.println("\n");

                            // print map:
                            for (int i = 0; i < map.length; ++i) {
                                for (int j = 0; j < map[i].length; ++j) {
                                    System.out.print(map[i][j]);
                                }
                                System.out.println(); // break rows
                            }
                        }
                    }
                    break;
    
                // Data Exploration:

                case 8: // Browse Tables
                    ConsoleUI.printSuccess("Loading 'Browse Tables'...");
                    // TODO, not sure how this would work but it is a requirement for the project 
                    // (to be able to browse all the tables), so you might want to first get a table choice
                    // from the user that they want to see, then some general parameters or something and print the output as a 
                    // pretty table... (PLEASE MAKE SURE YOU USE AN ORGANIZED TABLE STRUCTURE FOR THE OUTPUT,
                    //  NOT JUST NORMAL PRINT STATEMENTS, ALSO CROP THE ROW SIZE TO INSURE IT FITS PROPERLY
                    // ON THE SCREEN, you can also ask the user for the number of rows they want to see, so that you
                    // don't show the whole output. -- you can also order by some column you choose for each table -- )

                    // You can use printf in certain way to print proper table, you can make a function
                    // that makes such tables to avoid duplicating the code and save time..?

                    // see my db status logic func as an example for the table output ...
                    break;



                // Database Management: 

                case 9: // Database Status
                    ConsoleUI.printSuccess("Retrieving Database Status...\n");
                    String status = logic.getDatabaseStatus();
                    ConsoleUI.printPrompt(status);
                    break;
                case 10: // Clear Database
                    ConsoleUI.printSuccess("Clearing Database...\n");

                    // TODO: uncomment the lines below when ready to submit, to avoid any accidental clearing during testing! (((DO NOT TEST THIS METHOD! REPOPULATING TAKES ABOUT 40 MINTUES!!)))
                    ConsoleUI.printWarning("Temporarily deactivated this functionality...");

                    // boolean success = logic.clearDatabase();
                    // if (success) {
                    //     ConsoleUI.printSuccess("All records in the database cleared successfully.");
                    // } else {
                    //     ConsoleUI.printError("Failed to clear records from the database.");
                    // }

                    break;
                case 11: // Repopulate Database
                    ConsoleUI.printSuccess("Repopulating Database...\n");
                    
                    // TODO: uncomment the lines below when ready to submit, to avoid any accidental repopulation during testing!
                    ConsoleUI.printWarning("Temporarily deactivated this functionality...");
                    
                    // boolean success = logic.repopulateDatabase();
                    // if (success) {
                    //     ConsoleUI.printSuccess("Database repopulated successfully.");
                    // } else {
                    //     ConsoleUI.printError("Failed to repopulate the database.");
                    // }

                    break;
            }

            if (choice != 0) {
                ConsoleUI.printPrompt("\nPress Enter to return to the main menu...");
                scnr.nextLine();
            }
        }
    }

    public static String getStringInput(Scanner scnr, String prompt) {
        ConsoleUI.printPrompt(prompt);
        return scnr.nextLine();
    }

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
}
