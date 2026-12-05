package com.example;

import java.util.ArrayList;
import java.util.HashMap;

import com.example.Scripts.SharkToothStatistics;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class StatisticsArea {

    // Grabs statistics information and displays it in the statistics tab. Sets special backgrounds if applicable.
    public static void populateStatistics(VBox statisticsArea) {

        statisticsArea.getChildren().clear();
        //HBox typesStat
        if (!(SharkToothStatistics.calculateAllStatistics())) {
            Label empty = new Label("There are no statistics to display");
            empty.setStyle("-fx-font-size: 18px");
            return;
        }

        double largest = SharkToothStatistics.getLargestStat();
        double smallest = SharkToothStatistics.getSmallestStat();
        double average = SharkToothStatistics.getAverageStat();
        HashMap<String, Integer> types = SharkToothStatistics.getTypeStats();
        int total = SharkToothStatistics.getTotalStat();

        Label labelLargest = new Label("Largest: " + largest + "mm");
        Label labelSmallest = new Label("Smallest: " + smallest + "mm");
        Label labelAverage = new Label("Average: " + average + "mm");
        labelLargest.setPadding(new Insets(0, 15, 0, 15));
        labelSmallest.setPadding(new Insets(0, 15, 0, 15));
        labelAverage.setPadding(new Insets(0, 15, 0, 15));

        labelLargest.getStyleClass().addAll("medium", "statistics-box");
        labelSmallest.getStyleClass().addAll("medium", "statistics-box");
        labelAverage.getStyleClass().addAll("medium", "statistics-box");
        labelLargest.setBackground(new Background(Assets.setBackgroundProperties(Assets.STATISTICS_BOX_DEFAULT)));
        labelSmallest.setBackground(new Background(Assets.setBackgroundProperties(Assets.STATISTICS_BOX_DEFAULT)));
        labelAverage.setBackground(new Background(Assets.setBackgroundProperties(Assets.STATISTICS_BOX_DEFAULT)));

        statisticsArea.getChildren().addAll(labelLargest, labelSmallest, labelAverage);
        
        ArrayList<Label> labelHolder = new ArrayList<Label>();
        for (HashMap.Entry<String, Integer> type : types.entrySet()) {
            boolean specialExists = false;
            Label typeLabel = new Label(type.getKey() + ": " + type.getValue());
            typeLabel.setPadding(new Insets(0, 15, 0, 15));
            typeLabel.getStyleClass().addAll("medium", "statistics-box");

            for (HashMap.Entry<String, Image> specialEntry : Assets.specialTypes.entrySet()) {
                if (type.getKey().equalsIgnoreCase(specialEntry.getKey())) {
                    typeLabel.setBackground(new Background(Assets.setBackgroundProperties(specialEntry.getValue())));
                    specialExists = true;
                    break;
                }
            }
            if ((specialExists)) {
                labelHolder.add(typeLabel);
            }
            else {
                typeLabel.setBackground(new Background(Assets.setBackgroundProperties(Assets.UNKNOWN_STATISTICS)));
                statisticsArea.getChildren().add(typeLabel);
            }
            
        }

        for (int i = 0; i < labelHolder.size(); i++) {
            statisticsArea.getChildren().add(3, labelHolder.get(i));
        }

        Label labelNumber = new Label("Total: " + total);

        labelNumber.getStyleClass().addAll("medium", "statistics-box");
        labelNumber.setBackground(new Background(Assets.setBackgroundProperties(Assets.STATISTICS_BOX_DEFAULT)));
        labelNumber.setPadding(new Insets(0, 15, 0, 15));

        statisticsArea.getChildren().add(labelNumber);
        statisticsArea.setAlignment(Pos.CENTER);
    }
}
