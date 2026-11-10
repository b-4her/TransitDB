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

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scnr = new Scanner(System.in);

        ConsoleUI.printWelcomeScreen();
        scnr.nextLine();
        System.out.println();

        boolean isRunning = true;
        while(isRunning) {
            // your code here...
            ConsoleUI.printMainMenu();

            int choice = getIntInput(scnr, "Enter your choice:", 0, 12);
            switch (choice) {
                case 0:
                    isRunning = false;
                    break;
                case 1:
                    // Handle option 1
                    break;
                case 2:
                    // Handle option 2
                    break;
                // Add more cases as needed
                case 12:
                    isRunning = false;
                    break;
                default:
                    ConsoleUI.printError("Invalid choice. Please try again.");
            }
            // when choice is valid add success method saying what will happen in case query takes a bit of time loading...
        }
    }

    public static String getStringInput(Scanner scnr, String prompt) {
        ConsoleUI.printPrompt(prompt);
        return scnr.nextLine();
    }

    public static int getIntInput(Scanner scnr, String prompt, int start, int end) {
        ConsoleUI.printPrompt(prompt);
        int result = -1;
        while (!scnr.hasNextInt() || result < start || result > end) {
            ConsoleUI.printError("Invalid input. Please enter an integer.");
            ConsoleUI.printPrompt(prompt);
            scnr.next(); // Clear the invalid input

            if (scnr.hasNextInt()) {
                result = scnr.nextInt();
                if (result < start || result > end) {
                    ConsoleUI.printError(
                        "Input out of range. Please enter an integer between " 
                        + start + " and " + end + ".");
                }
            }
        }

        return result;
    }
}
