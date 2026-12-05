package com.example.Scripts;

import java.util.ArrayList;
import java.util.Comparator;

import com.example.DetailArea;
import com.example.GUIManager;
import com.example.PageControls;
import com.example.StatisticsArea;

import java.time.LocalDate;

public class SharkToothSorting {
    public static boolean isSorted = false;
    public static ArrayList<SharkTooth> sortedList = new ArrayList<SharkTooth>();
    public static String currentSort = "none";

    // Clears the applied sort.
    public static void clearSort() {
        isSorted = false;
        currentSort = "none";
        applySort();
    }

    // Grabs the active filtered list, if filtered, before sorting.
    public static ArrayList<SharkTooth> getActiveFilteredList() {
        ArrayList<SharkTooth> active;
        if (SharkToothFiltering.filterOn) {
            active = new ArrayList<SharkTooth>(SharkToothFiltering.filteredList);
        }
        else {
            active = new ArrayList<SharkTooth>(SharkToothDatabase.toothList);
        }

        return active;
    }

    // Applies the selected sort and updates paging and statistics information. The latter is used to benefit filter changes.
    public static void applySort() { // must reapply changes in window later
        if (currentSort.equals("Largest")) {
            largestSort();
        }
        else if (currentSort.equals("Smallest")) {
            smallestSort();
        }
        else if (currentSort.equals("Newest")) {
            newestSort();
        }
        else if (currentSort.equals("Oldest")) {
            oldestSort();
        }
        PageControls.updateMaxPages();
        if (SharkToothFiltering.anyFiltersOn()) {
            PageControls.setPageNumber(1, GUIManager.pageIndicator);
        }
        PageControls.setPageNumber(PageControls.getPageNumber(), GUIManager.pageIndicator);
        PageControls.displayPage(GUIManager.inventory);
        StatisticsArea.populateStatistics(GUIManager.statisticsArea);
        DetailArea.showSelectedDetailsDefault(GUIManager.detailArea);
    }

    // Sorts list based on size in descending order.
    public static void largestSort() {
        sortedList.clear();
        ArrayList<SharkTooth> temp = getActiveFilteredList();

        if (temp == null) {
            return;
        }

        temp.sort(Comparator.comparingDouble((SharkTooth item) -> item.size).reversed());
        sortedList = temp;

        isSorted = true;
        currentSort = "Largest";
    }

    // Sorts list based on size in ascending order.
    public static void smallestSort() {
        sortedList.clear();
        ArrayList<SharkTooth> temp = getActiveFilteredList();
        
        if (temp == null) {
            return;
        }

        temp.sort(Comparator.comparingDouble((SharkTooth item) -> item.size));
        sortedList = temp;

        isSorted = true;
        currentSort = "Smallest";
    }

    // Sorts list based on date found, ordering by most recent first.
    public static void newestSort() {
        sortedList.clear();
        ArrayList<SharkTooth> temp = getActiveFilteredList();
        
        if (temp == null) {
            return;
        }

        temp.sort(Comparator.comparing((SharkTooth item) -> LocalDate.parse(item.date)).reversed());
        sortedList = temp;

        isSorted = true;
        currentSort = "Newest";
    }

    // Sorts list based on date found, ordering by least recent first.
    public static void oldestSort() {
        sortedList.clear();
        ArrayList<SharkTooth> temp = getActiveFilteredList();
        
        if (temp == null) {
            return;
        }

        temp.sort(Comparator.comparing((SharkTooth item) -> LocalDate.parse(item.date)));
        sortedList = temp;

        isSorted = true;
        currentSort = "Oldest";
    }

    
}
