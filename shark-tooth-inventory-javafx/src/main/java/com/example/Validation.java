package com.example;

import java.time.LocalDate;

public class Validation {
    
    public static boolean checkSize(String input) {
        try {
            Double.parseDouble(input);
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    public static boolean checkDate(String input) {
        try {
            LocalDate.parse(input);
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    public static boolean checkLocation(String input) {
        return (!(input.isEmpty()));
    }

    public static boolean checkType(String input) {
        return checkLocation(input);
    }
}
