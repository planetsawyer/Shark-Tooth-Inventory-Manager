package com.example.Scripts;

import java.util.ArrayList;
import java.util.HashMap;

/* The following class has a list of commands for computing statistics about held shark teeth. */
public class SharkToothStatistics {
    private static ArrayList<SharkTooth> list = new ArrayList<SharkTooth>();
    private static double largestStat;
    private static double smallestStat;
    private static double averageStat;
    private static HashMap<String, Integer> typeStats;
    private static int totalStat;
    // print all statistics, mean size, largest size, smallest size, number shown, amount of each type shown
    // megalodon, great white, snaggletooth, sand tiger, thresher, tiger, hammerhead, bull, lemon, unknown

    // Calculates all statistics to be shown in the statistics display.
    public static boolean calculateAllStatistics() { 
        list = SharkToothDatabase.getActiveList();
        if (!(list.isEmpty())) {
            largestStat = findLargest();
            smallestStat = findSmallest();
            averageStat = calcAverageSize();
            typeStats = updateTypeStatistcs();
            totalStat = numberShown();
            return true;
        }
        return false;
    }

    // Finds the largest size of a tooth in the currently active list.
    public static double findLargest() {
        double largest = list.get(0).size;
        for (int i = 0; i < list.size(); i++) {
            double curr = list.get(i).size;
            if (curr > largest) {
                largest = curr;
            }
        }

        return (Math.round(largest * 10) / 10.0);
    }

    // Finds the smallest size of a tooth in the currently active list.
    public static double findSmallest() {
        double smallest = list.get(0).size;
        for (int i = 0; i < list.size(); i++) {
            double curr = list.get(i).size;
            if (curr < smallest) {
                smallest = curr;
            }
        }

        return (Math.round(smallest * 10) / 10.0);
    }

    // Finds the average size of teeth in the currently active list.
    public static double calcAverageSize() {
        double sum = 0;
        for (int i = 0; i < list.size(); i++) {
            double curr = list.get(i).size;
            sum += curr;
        }

        return (Math.round((sum/list.size()) * 10) / 10.0);
    }

    // Returns the number of teeth currently being displayed.
    public static int numberShown() {
        return list.size();
    }

    // Returns a HashMap containing all types stored as keys, and amounts of each type (in the active list) as values.
    public static HashMap<String, Integer> updateTypeStatistcs() {
        HashMap<String, Integer> typesCount = new HashMap<String, Integer>();
        ArrayList<String> typesArray = new ArrayList<String>(SharkToothDatabase.getTypes());
        for (int i = 0; i < typesArray.size(); i++) {
            typesCount.put(typesArray.get(i), 0);
        }
        for (int i = 0; i < list.size(); i++) {
            String key = list.get(i).type;
            Integer count = typesCount.get(key);
            count++;
            typesCount.replace(key, count);
        }
        return typesCount;
    }

    public static double getLargestStat() {
        return largestStat;
    }

    public static double getSmallestStat() {
        return smallestStat;
    }

    public static double getAverageStat() {
        return averageStat;
    }

    public static HashMap<String, Integer> getTypeStats() {
        return typeStats;
    }

    public static int getTotalStat() {
        return totalStat;
    }

}
