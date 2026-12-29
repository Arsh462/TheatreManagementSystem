package miniproject;

import java.util.Scanner;

public class Input {

    static Scanner sc = new Scanner(System.in);

    static String rawLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    static boolean askGoBack() {
        while (true) {
            String value = rawLine("Do you want to go back to the previous menu? (yes/no): ").toLowerCase();
            if (value.equals("y") || value.equals("yes")) {
                return true;
            }
            if (value.equals("n") || value.equals("no")) {
                return false;
            }
            System.out.println("Please enter yes or no!");
        }
    }

    static String line(String prompt) {
        while (true) {
            String value = rawLine(prompt);
            if (value.equalsIgnoreCase("exit")) {
                if (askGoBack()) {
                    throw new GoBackException();
                }
                continue;
            }
            return value;
        }
    }

    static String text(String prompt) {
        while (true) {
            String value = line(prompt);
            if (value.isEmpty()) {
                System.out.println("Input cannot be empty!");
            } else if (value.contains(",")) {
                System.out.println("Commas are not allowed!");
            } else {
                return value;
            }
        }
    }

    static String secret(String prompt) {
        while (true) {
            String value = rawLine(prompt);
            if (value.isEmpty()) {
                System.out.println("Input cannot be empty!");
            } else if (value.contains(",")) {
                System.out.println("Commas are not allowed!");
            } else {
                return value;
            }
        }
    }

    static int number(String prompt) {
        while (true) {
            String value = line(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }

    static boolean confirm(String prompt) {
        while (true) {
            String value = line(prompt).toLowerCase();
            if (value.equals("y") || value.equals("yes")) {
                return true;
            }
            if (value.equals("n") || value.equals("no")) {
                return false;
            }
            System.out.println("Please enter yes or no!");
        }
    }
}
