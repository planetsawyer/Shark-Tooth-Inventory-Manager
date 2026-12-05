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

    public static void LoadDatabase() throws FileNotFoundException, IOException, URISyntaxException {
        pathToFiles = Path.of(System.getProperty("user.home"), "SharkToothInventory");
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

    private static void userImagesPath() {
        userImages = Path.of(pathToFiles.toString(), "images");
        try {
            Files.createDirectories(userImages);
        }
        catch (IOException ioe) {
            ioe.printStackTrace();
        }
    }

    private static void userFilesPath() {
        userFiles = Path.of(pathToFiles.toString(), "files");
        try {
            Files.createDirectories(userFiles);
        }
        catch (IOException ioe) {
            ioe.printStackTrace();
        }
    }

    public static Path getUserImagesPath() {
        return userImages;
    }

    public static Path getUserFilesPath () {
        return userFiles;
    }

    private static void LoadSharkTeeth() throws FileNotFoundException, IOException {
        toothList = new ArrayList<SharkTooth>();
        String[] teethFiles = new File(userFiles.toString()).list(); // may return files out of order

        if (teethFiles != null && (teethFiles.length != 0)) {
            Arrays.sort(teethFiles, Comparator.comparingInt((fileName) -> // orders files so they appear consistently in inventory
            Integer.parseInt(fileName.replace("Tooth ", "").replace(".txt", ""))));

            for (int i = 0; i < teethFiles.length; i++) {
                CreateSharkToothFromFiles(teethFiles[i]);
            }
        }

    }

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

    public static void addSharkTooth(String picture, double size, String location, String date, String type, boolean isFavorite) throws FileNotFoundException, IOException {
        toothList.add(new SharkTooth(picture, size, location, date, type, isFavorite));
        SharkToothFiltering.applyFilters();
        
        WriteSharkTeethToFiles();
        PageControls.updateMaxPages();
    }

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

    public static void processChanges() throws FileNotFoundException, IOException {
        if (SharkToothFiltering.anyFiltersOn()) {
            SharkToothFiltering.applyFilters();
        }
        WriteSharkTeethToFiles();
    }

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