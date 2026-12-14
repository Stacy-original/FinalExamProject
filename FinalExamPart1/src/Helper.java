package src;

import java.util.Scanner;

public class Helper {

    private static final Scanner scanner = new Scanner(System.in);

    public static String readText(String prompt) {
        while (true) {
            String value = readOptional(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    public static String readOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static int readInt(String prompt, int min, int max) {
        return readInt(prompt, min, max, null);
    }

    public static int readInt(String prompt, int min, int max, Integer current) {
        while (true) {
            String text = readOptional(prompt);
            if (text.isEmpty() && current != null) return current;
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    public static boolean readYesNo(String prompt) {
        return readYesNo(prompt, null);
    }

    public static boolean readYesNo(String prompt, Boolean current) {
        while (true) {
            String value = readOptional(prompt).toLowerCase();
            if (value.isEmpty() && current != null) return current;
            if (value.equals("y")) return true;
            if (value.equals("n")) return false;
            System.out.println("Enter y or n.");
        }
    }
}
