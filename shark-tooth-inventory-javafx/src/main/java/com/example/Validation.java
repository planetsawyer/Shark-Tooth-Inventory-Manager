package com.example;

import java.time.LocalDate;

public class Validation {
    
    // Ensures that sizes inputted by users can be Double values.
    public static boolean checkSize(String input) {
        try {
            Double.parseDouble(input);
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    // Ensures that dates inputted by users follow specified patterns.
    public static boolean checkDate(String input) {
        try {
            LocalDate.parse(input);
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    // Ensures that locations inputted by users are not empty
    public static boolean checkLocation(String input) {
        return (!(input.isEmpty()));
    }

    // Ensures that locations inputted by users are not empty
    public static boolean checkType(String input) {
        return checkLocation(input);
    }
}
