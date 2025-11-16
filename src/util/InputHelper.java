package util;

import java.util.Scanner;
import java.util.regex.Pattern;
import java.util.List;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;


public class InputHelper {

    // Pre-compiled patterns for efficiency
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@gmail\\.com$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");
    
    // --- UPDATED PASSWORD REGEX ---
    // Requires:
    // (?=.*[A-Za-z])  - At least one letter
    // (?=.*[0-9])    - At least one number
    // [A-Za-z0-9]{6,} - At least 6 alphanumeric characters total
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{6,}$");
    
    private static final Pattern NOT_EMPTY_PATTERN = Pattern.compile("^.+$");
    private static final Pattern GENDER_PATTERN = Pattern.compile("^(male|female|other)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern DOB_FORMAT_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$"); 

    /**
     * A generic, reusable method to get validated string input.
     */
    private static String getValidatedString(Scanner sc, String prompt, Pattern pattern, String errorMsg) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = sc.nextLine().trim();
            if (pattern.matcher(input).matches()) {
                return input;
            } else {
                System.out.println("Invalid input. " + errorMsg);
            }
        }
    }

    /**
     * Gets a validated string based on a list of allowed choices.
     */
    public static String getValidatedChoice(Scanner sc, String prompt, List<String> choices) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = sc.nextLine().trim().toLowerCase();
            if (choices.contains(input)) {
                return input;
            } else {
                System.out.println("Invalid choice. Must be one of: " + choices);
            }
        }
    }

    // --- Public-Facing Helper Methods ---

    public static String getValidatedEmail(Scanner sc, String prompt) {
        return getValidatedString(sc, prompt, EMAIL_PATTERN, "Must be a valid @gmail.com address.");
    }

    public static String getValidatedPassword(Scanner sc, String prompt) {
        // --- UPDATED ERROR MESSAGE ---
        return getValidatedString(sc, prompt, PASSWORD_PATTERN, "Must be at least 6 characters, with at least one letter and one number.");
    }

    public static String getValidatedPhone(Scanner sc, String prompt) {
        return getValidatedString(sc, prompt, PHONE_PATTERN, "Must be exactly 10 digits (e.g., 9876543210).");
    }

    public static String getValidatedGender(Scanner sc, String prompt) {
        return getValidatedString(sc, prompt, GENDER_PATTERN, "Must be 'male', 'female', or 'other'.");
    }

    public static Date getValidatedDOB(Scanner sc, String prompt) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false); // This forces strict validation

        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            
            // 1. Check format
            if (!DOB_FORMAT_PATTERN.matcher(input).matches()) {
                System.out.println("Invalid format. Must be YYYY-MM-DD.");
                continue;
            }
            
            try {
                // 2. Check if it's a real date
                java.util.Date utilDate = sdf.parse(input);
                
                // 3. --- NEW VALIDATION: Check if it's in the future ---
                // We create a 'today' date object (at midnight) for a fair comparison
                java.util.Date today = new java.util.Date();
                
                if (utilDate.after(today)) {
                    System.out.println("Invalid date. Date of birth cannot be in the future.");
                    continue; // Re-prompt the user
                }
                
                // If all checks pass, convert to java.sql.Date and return
                return new java.sql.Date(utilDate.getTime());
                
            } catch (ParseException e) {
                // This catches impossible dates like "2023-02-30"
                System.out.println("Invalid date. '" + input + "' is not a real date.");
            }
        }
    }
    
    public static String getString(Scanner sc, String prompt) {
        return getValidatedString(sc, prompt, NOT_EMPTY_PATTERN, "This field cannot be empty.");
    }

    public static int getInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
    
    public static int getInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            int number = getInt(sc, prompt);
            if (number >= min && number <= max) {
                return number;
            } else {
                System.out.printf("Invalid input. Number must be between %d and %d.\n", min, max);
            }
        }
    }
 }