package com.example.Scripts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

import com.example.Assets;
import com.example.EditSharkToothGUI;
import com.example.GUIManager;
import com.example.PageControls;
import com.example.StatisticsArea;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;


public class SharkToothDatabase {

    public static ArrayList<SharkTooth> toothList;
    public static Path pathToFiles;
    private static Path userImages;
    private static Path userFiles;

    /* 
     * Runs at the start of the application. Responsible for creating user files or loading shark teeth 
     * from these files. It loads all of the required assets for the application, as well as deciding some 
     * initial paging information.
     */
    public static void LoadDatabase() throws FileNotFoundException, IOException, URISyntaxException {
        pathToFiles = Path.of(System.getProperty("user.home"), "SharkToothInventory"); // Creates files directory
        try {
            Files.createDirectories(pathToFiles);
        }
        catch (IOException ioe) {
            ioe.printStackTrace();
        }
        
        userFilesPath(); // path to user teeth files
        userImagesPath(); // path to user images

        LoadSharkTeeth();
        Assets.loadAssets();
        PageControls.updateMaxPages();
    }

    // Creates the user images file, if not already created.
    private static void userImagesPath() {
        userImages = Path.of(pathToFiles.toString(), "images");
        try {
            Files.createDirectories(userImages);
        }
        catch (IOException ioe) {
            ioe.printStackTrace();
        }
    }

    // Creates the user files file, if not already created.
    private static void userFilesPath() {
        userFiles = Path.of(pathToFiles.toString(), "files");
        try {
            Files.createDirectories(userFiles);
        }
        catch (IOException ioe) {
            ioe.printStackTrace();
        }
    }

    // Accessor method for returning user images path.
    public static Path getUserImagesPath() {
        return userImages;
    }

    // Accessor method for returning usr files path.
    public static Path getUserFilesPath () {
        return userFiles;
    }

    // Puts each user file holding a specific shark tooth's information into a list, then calls to create each tooth from each file.
    private static void LoadSharkTeeth() throws FileNotFoundException, IOException {
        toothList = new ArrayList<SharkTooth>();
        String[] teethFiles = new File(userFiles.toString()).list(); // may return files out of order

        if (teethFiles != null && (teethFiles.length != 0)) {
            Arrays.sort(teethFiles, Comparator.comparingInt((fileName) -> // orders files so they appear consistently in inventory
            Integer.parseInt(fileName.replace("Tooth ", "").replace(".txt", "")))); // sorts based on filename number

            for (int i = 0; i < teethFiles.length; i++) {
                CreateSharkToothFromFiles(teethFiles[i]);
            }
        }

    }

    // Takes in a shark tooth file, reading its contents to create a SharkTooth object.
    private static void CreateSharkToothFromFiles(String toothFileName) throws FileNotFoundException, IOException {
        String toothPath = userFiles.toString() + "\\" + toothFileName;

        BufferedReader contents = new BufferedReader(new FileReader(toothPath));

        String line;
        ArrayList<String> toothInfo = new ArrayList<String>();

        while ((line = contents.readLine()) != null) {
            toothInfo.add(line);
        }

        String picture = toothInfo.get(0);
        double size = Double.parseDouble(toothInfo.get(1));
        String location = toothInfo.get(2);
        String date = toothInfo.get(3);
        String type = toothInfo.get(4);
        boolean isFavorite = Boolean.parseBoolean(toothInfo.get(5));

        toothList.add(new SharkTooth(picture, size, location, date, type, isFavorite));

        contents.close();
    }

    // Adds a shark tooth to the main list, reapplies filters, rewrites all files to user files, and updates paging information.
    public static void addSharkTooth(String picture, double size, String location, String date, String type, boolean isFavorite) throws FileNotFoundException, IOException {
        toothList.add(new SharkTooth(picture, size, location, date, type, isFavorite));
        if (SharkToothFiltering.anyFiltersOn()) {
            SharkToothFiltering.applyFilters();
        }
        
        WriteSharkTeethToFiles();
        PageControls.updateMaxPages();
    }

    // Adds a shark tooth to the main list, reapplies filters, rewrites all files to user files, and updates paging information.
    public static void addSharkTooth(SharkTooth tooth) throws FileNotFoundException, IOException {
        toothList.add(tooth);
        PageControls.updateMaxPages();
        if (SharkToothFiltering.anyFiltersOn()) {
            SharkToothFiltering.applyFilters();
        }
        else {
            PageControls.displayPage(GUIManager.inventory);
        }
        EditSharkToothGUI.refreshTypesAndLocations();
        StatisticsArea.populateStatistics(GUIManager.statisticsArea);
        
        WriteSharkTeethToFiles();
    }

    // Removes a shark tooth from the main list, reapplies filters, rewrites all files to user files, and updates paging information.
    public static void removeSharkTooth(int index) throws FileNotFoundException, IOException {
        toothList.remove(index);

        PageControls.updateMaxPages();
        if (SharkToothFiltering.anyFiltersOn()) {
            SharkToothFiltering.applyFilters();
        }
        else {
            PageControls.displayPage(GUIManager.inventory);
        }
        EditSharkToothGUI.refreshTypesAndLocations();
        StatisticsArea.populateStatistics(GUIManager.statisticsArea);

        WriteSharkTeethToFiles();
    }

    // Used when a tooth is changed instead of being added or removed. Updates filters and sorts, writes changes to files.
    public static void processChanges() throws FileNotFoundException, IOException {
        if (SharkToothFiltering.anyFiltersOn()) {
            SharkToothFiltering.applyFilters();
        }
        WriteSharkTeethToFiles();
    }

    // For each tooth, writes variable information to a user file on new lines.
    public static void WriteSharkTeethToFiles() throws FileNotFoundException, IOException {
        File file = new File(userFiles.toString());

        if (file.exists()) {
            for (File f : file.listFiles()) {
                f.delete();
            }
            file.mkdir();
        }


        for (int i = 0; i < toothList.size(); i++) {
            SharkTooth tooth = toothList.get(i);
            String pathToTooth = userFiles + "\\Tooth " + (i + 1) + ".txt";

            BufferedWriter writer = new BufferedWriter(new FileWriter(pathToTooth));
            
            writer.write(tooth.picture);
            writer.newLine();

            writer.write(String.valueOf(tooth.size));
            writer.newLine();

            writer.write(tooth.location);
            writer.newLine();

            writer.write(tooth.date);
            writer.newLine();

            writer.write(tooth.type);
            writer.newLine();

            writer.write(String.valueOf(tooth.isFavorite));

            writer.close();
        }
    }

    // Grabs the list being actively used after filters/sorts.
    public static ArrayList<SharkTooth> getActiveList() {
        if (SharkToothFiltering.filterOn) {
            if (SharkToothSorting.isSorted) {
                return SharkToothSorting.sortedList;
            }
            else {
                return SharkToothFiltering.filteredList;
            }
        }
        if (SharkToothSorting.isSorted) {
            return SharkToothSorting.sortedList;
        }
        else {
            return toothList;
        }
    }

    // Compiles a list of all locations across shark teeth.
    public static ArrayList<String> getLocations() {
        ArrayList<String> allLocations = new ArrayList<String>();
        for (int i = 0; i < toothList.size(); i++) {
            String curLocation = toothList.get(i).location;
            if (!(allLocations.contains(curLocation))) {
                allLocations.add(curLocation);
            }
        }

        return allLocations;
    }

    // Compiles a list of all types across shark teeth.
    public static ArrayList<String> getTypes() {
        ArrayList<String> allTypes = new ArrayList<String>();
        for (int i = 0; i < toothList.size(); i++) {
            String curType = toothList.get(i).type;
            if (!(allTypes.contains(curType))) {
                allTypes.add(curType);
            }
        }
        return allTypes;
    }
}