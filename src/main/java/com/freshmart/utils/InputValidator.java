package com.freshmart.utils;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Provides crash-proof console input helpers for integers, decimals, and non-blank text.
 */
public final class InputValidator {
    private InputValidator() {
    }

    public static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = sc.nextLine().trim();
                return Integer.parseInt(line);
            } catch (InputMismatchException | NumberFormatException e) {
                System.out.println("Invalid integer input. Please enter a valid whole number.");
            }
        }
    }

    public static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String line = sc.nextLine().trim();
                return Double.parseDouble(line);
            } catch (InputMismatchException | NumberFormatException e) {
                System.out.println("Invalid numeric input. Please enter a valid decimal number.");
            }
        }
    }

    public static String readNonBlankString(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }
}
