package com.example.Scripts;

import java.util.ArrayList;

import com.example.Assets;
import com.example.GUIManager;

import javafx.scene.layout.Background;

import java.time.LocalDate;

public class SharkToothFiltering {
    
    public static boolean filterOn = false;   // Let statistics class access whether or not a filter exists
    public static String[] currentFilters = new String[5];
    public static ArrayList<SharkTooth> filteredList = new ArrayList<SharkTooth>();    // Filtered list of shark teeth that statistics would use if applicable

    // Maintains filterOn variable, calls active filters, reapplies any active sort when done.
    public static void applyFilters() { // must redisplay list (should be able to just do it in sorting)
        filteredList = new ArrayList<SharkTooth>(SharkToothDatabase.toothList);
        if (filteredList != null) {
            if (anyFiltersOn()) {
                filterOn = true;

                if (currentFilters[0] != null) {
                    sizeFiltering(Double.parseDouble(currentFilters[0]));
                }

                if (currentFilters[1] != null) {
                    locationFiltering(currentFilters[1]);
                }

                if (currentFilters[2] != null) {
                    dateFiltering(currentFilters[2]);
                }

                if (currentFilters[3] != null) {
                    typeFiltering(currentFilters[3]);
                }
                if (currentFilters[4] != null) {
                    favoriteFiltering();
                }

                SharkToothSorting.applySort();

            }
            else {
                filterOn = false;
                SharkToothSorting.applySort();
            }
        }
    }

    // Returns true if a filter is being used (has a value assigned to it), false otherwise.
    public static boolean anyFiltersOn() {
        for (int i = 0; i < currentFilters.length; i++) {
            if (currentFilters[i] != null) {
                return true;
            }
        }

        return false;
    }

    // Filters list based on size, keeping teeth greater than entered size.
    public static void sizeFiltering(double filter) {
        int i = 0;
        while (i < filteredList.size()) {
            SharkTooth tooth = filteredList.get(i);
            if (tooth.size < filter) {
                filteredList.remove(i);
            }
            else {
                i++;
            }
        }
    }

    // Stores filter size input, and calls applyFilters() for central filter management.
    public static void filterBySize(double filter) {
        currentFilters[0] = String.valueOf(filter);
        applyFilters();
    }

    // Filters list based on location.
    public static void locationFiltering(String filter) {
        int i = 0;
        while (i < filteredList.size()) {
            SharkTooth tooth = filteredList.get(i);
            if (!(tooth.location.equals(filter))) {
                filteredList.remove(i);
            }
            else {
                i++;
            }
        }
    }

    // Stores filter location input, and calls applyFilters() for central filter management.
    public static void filterByLocation(String filter) {
        currentFilters[1] = filter;
        applyFilters();
    }    

    // Filters list based on date. Only teeth with dates later than entered date are kept.
    public static void dateFiltering(String filter) {
        LocalDate filterDate = LocalDate.parse(filter);
        int i = 0;
        while (i < filteredList.size()) {
            SharkTooth tooth = filteredList.get(i);
            LocalDate curDate = LocalDate.parse(tooth.date);
            if (curDate.isBefore(filterDate)) {
                filteredList.remove(i);
            }
            else {
                i++;
            }
        }
    }

    // Stores filter date input, and calls applyFilters() for central filter management.
    public static void filterByDate(String filter) {
        currentFilters[2] = filter;
        applyFilters();
    }

    // Filters list based on type.
    public static void typeFiltering(String filter) {
        int i = 0;
        while (i < filteredList.size()) {
            SharkTooth tooth = filteredList.get(i);
            if (!(tooth.type.equals(filter))) {
                filteredList.remove(i);
            }
            else {
                i++;
            }
        }
    }

    // Stores filter type input, and calls applyFilters() for central filter management.
    public static void filterByType(String filter) {
        currentFilters[3] = filter;
        applyFilters();
    }

    // Filters list based on whether or not a tooth is marked as a favorite.
    public static void favoriteFiltering() {
        int i = 0;
        while (i < filteredList.size()) {
            SharkTooth tooth = filteredList.get(i);
            if (tooth.isFavorite == false) {
                filteredList.remove(i);
            }
            else {
                i++;
            }
        }
    }

    // Toggles whether favorite filter is on or not, and calls applyFilters() for central filter management.
    public static void filterByFavorite() {
        if (currentFilters[4] == null) {
            currentFilters[4] = "true";
            GUIManager.favoriteFilter.setBackground(new Background(Assets.setBackgroundProperties(Assets.FAVORITES_ON)));
        }
        else {
            currentFilters[4] = null;
            GUIManager.favoriteFilter.setBackground(new Background(Assets.setBackgroundProperties(Assets.FAVORITES_OFF)));
        }
        applyFilters();
    }

    // Clears specified filters.
    public static void clearFilter(String filter) {
        if (filter.equals("size")) {
            currentFilters[0] = null;
        }
        if (filter.equals("location")) {
            currentFilters[1] = null;
        }
        if (filter.equals("date")) {
            currentFilters[2] = null;
        }
        if (filter.equals("type")) {
            currentFilters[3] = null;
        }
        if (filter.equals("isFavorite")) {
            currentFilters[4] = null;
        }

        applyFilters();
    }

    // Clears all filters.
    public static void clearAllFilters() {
        for (int i = 0; i < currentFilters.length; i++) {
            currentFilters[i] = null;
        }
        GUIManager.favoriteFilter.setBackground(new Background(Assets.setBackgroundProperties(Assets.FAVORITES_OFF)));

        applyFilters();
    }
}
