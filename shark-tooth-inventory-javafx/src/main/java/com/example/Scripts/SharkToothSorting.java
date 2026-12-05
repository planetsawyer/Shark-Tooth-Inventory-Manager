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


    public static void clearSort() {
        isSorted = false;
        currentSort = "none";
        applySort();
    }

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
        PageControls.setPageNumber(1, GUIManager.pageIndicator);
        PageControls.displayPage(GUIManager.inventory);
        StatisticsArea.populateStatistics(GUIManager.statisticsArea);
        DetailArea.showSelectedDetailsDefault(GUIManager.detailArea);
    }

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
