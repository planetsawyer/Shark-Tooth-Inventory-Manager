package com.example;

import javafx.beans.binding.Bindings;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import com.example.Scripts.SharkTooth;
import com.example.Scripts.SharkToothDatabase;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class DetailArea {

    private static VBox storeDetailArea;
    private static ImageView currentSelection;
    public static ImageView selectedImageView;
    private static int selectedIndex;
    private static int firstChildIndex;
    private static VBox selectedDetails = new VBox(5);
    public static double focusAreaMultiplier = 1.8;

    // Sets up the detail/focus area when there is nothing to display (nothing has been clicked on).
    public static void showSelectedDetailsDefault(VBox detailArea) {
        storeDetailArea = detailArea;
        detailArea.getChildren().clear();
        Label empty = new Label("Nothing to display yet");
        empty.setBackground(new Background(new BackgroundFill(Color.valueOf("#2950987d"), CornerRadii.EMPTY, Insets.EMPTY)));
        empty.prefWidthProperty().bind(PageControls.imageSizes.multiply(focusAreaMultiplier));
        empty.prefHeightProperty().bind(empty.widthProperty());
        empty.setAlignment(Pos.CENTER);
        empty.setStyle("-fx-font-size: 32px");
        detailArea.getChildren().add(empty);

        // //Adds descriptionless teeth for testing
        // Button testAdd = new Button();
        // detailArea.getChildren().add(testAdd);
        // testAdd.setOnAction((event) -> {
        //     SharkTooth testTooth = new SharkTooth("test", 0.0, "2020-12-12", "test", "test", false);
        //     try {
        //         SharkToothDatabase.addSharkTooth(testTooth);
        //     }
        //     catch (FileNotFoundException fnfe) {
        //         fnfe.printStackTrace();
        //     }
        //     catch (IOException ioe) {
        //         ioe.printStackTrace();
        //     }
        // });
    
        

        detailArea.setAlignment(Pos.CENTER);
    }

    // Show details for a clicked on tooth. Also sets up the area.
    public static void showSelectedDetails(Event event, VBox detailArea) {
        if (!(event.getTarget() instanceof ImageView)) {
            return;
        }
        
        ImageView selected = (ImageView) event.getTarget();

        if (!(selected.getParent().getParent() instanceof GridPane)) {
            return;
        }

        detailArea.getChildren().clear();
        currentSelection = selected;

        int row = GridPane.getRowIndex(selected.getParent());
        int col = GridPane.getColumnIndex(selected.getParent());

        int index = reconstructIndex(row, col);
        selectedIndex = index;

        selectedImageView = new ImageView(selected.getImage());
        selectedImageView.fitWidthProperty().bind(PageControls.imageSizes.multiply(focusAreaMultiplier));
        selectedImageView.fitHeightProperty().bind(selectedImageView.fitWidthProperty());
        selectedImageView.setPreserveRatio(true);
        detailArea.getChildren().add(selectedImageView);

        setSelectedDetails(selectedIndex);
        detailArea.getChildren().add(selectedDetails);
        
        detailArea.setAlignment(Pos.CENTER);
    }

    // Responsible for displaying the details of the selected tooth, as well as edit and delete buttons
    public static void setSelectedDetails(int index) {
        selectedDetails.getChildren().clear();

        ArrayList<SharkTooth> inventoryList = SharkToothDatabase.getActiveList();

        double size = inventoryList.get(index).size;
        String location = inventoryList.get(index).location;
        String date = inventoryList.get(index).date;
        String type = inventoryList.get(index).type;
        // int id = inventoryList.get(index).getId(); // for testing purposes

        Button editInfo = new Button("Edit Info");
        editInfo.getStyleClass().add("blend");
        VBox statLabels = new VBox();
        statLabels.setAlignment(Pos.CENTER);
        Label sizeLabel = new Label("Size: " + size + "mm");
        Label locationLabel = new Label("Location found: " + location);
        Label dateLabel = new Label("Date found: " + date);
        Label typeLabel = new Label("Type: " + type);
        statLabels.getChildren().addAll(sizeLabel, locationLabel, dateLabel, typeLabel);
        // Label idLabel = new Label("Id: " + id); // for testing purposes
        // selectedDetails.getChildren().add(idLabel); // for testing purposes
        Button deleteButton = new Button();
        deleteButton.getStyleClass().add("delete");
        deleteButton.setBackground(new Background(Assets.setBackgroundProperties(Assets.TRASH_CAN)));

        deleteButton.setOnAction((event) -> {
            int deletionIndex = getSelectedIndexInActualList();
            try {
                SharkToothDatabase.removeSharkTooth(deletionIndex);
            }
            catch (FileNotFoundException fnfe) {
                fnfe.printStackTrace();
            }
            catch (IOException ioe) {
                ioe.printStackTrace();
            }
            showSelectedDetailsDefault(storeDetailArea);
        });

        for (Node label : statLabels.getChildren()) {
            Label l = (Label) label;
            l.styleProperty().bind(Bindings.concat("-fx-font-size: ", selectedDetails.widthProperty().multiply(0.05), "px;"));
        }

        editInfo.setPadding(new Insets(10));

        selectedDetails.getChildren().addAll(editInfo, statLabels, deleteButton);
        selectedDetails.setAlignment(Pos.CENTER);

        editInfo.setOnAction((e) -> {
            Stage editInfoStage = new Stage();
            editInfoStage.initModality(Modality.APPLICATION_MODAL); // prevents multiple instances open at once
            EditSharkToothGUI editGUI = new EditSharkToothGUI();
            Scene editInfoScene = new Scene(editGUI.initializeEditSharkToothGUI(editInfoStage), 1200, 750);
            editInfoScene.getStylesheets().add(GUIManager.class.getResource("/styles.css").toExternalForm());
            boolean success = editGUI.initializeForEditing(editInfoStage);
            if (success) {
                editInfoStage.setScene(editInfoScene);
                editInfoStage.showAndWait();
            }
            else {
                Label changeInfoError = new Label("Error grabbing details");
                changeInfoError.setStyle("-fx-text-fill: red;");
                selectedDetails.getChildren().add(0, changeInfoError);
            }
        });
    }

    // Reconstructs position in active list based on paging position and row/column information
    public static int reconstructIndex(int row, int col) {
        int itemsPerPage = PageControls.getItemsPerPage();
        int per = (int) Math.sqrt(itemsPerPage);

        int currentPage = PageControls.getPageNumber();
        return ((currentPage - 1) * itemsPerPage) + ((row * per) + col);
    }

    public static ImageView getCurrentSelection() {
        return currentSelection;
    }

    public static int getSelectedIndex() {
        return selectedIndex;
    }

    // Uses a shark tooth's id to find the index in the actual list, not active list.
    public static int getSelectedIndexInActualList() {
        int selectedId = SharkToothDatabase.getActiveList().get(selectedIndex).getId();

        // Use the id to find the item in the actual list, update file
        for (int i = 0; i < SharkToothDatabase.toothList.size(); i++) {
            SharkTooth tooth = SharkToothDatabase.toothList.get(i);
            if (tooth.getId() == selectedId) {
                return i;
            }
        }
        return -1;
    }

    // Returns true if there is a shark tooth currently selected, false otherwise.
    public static boolean isCurrentSelection() {
        return currentSelection != null;
    }

    // Figures out what page the currently selected tooth belongs to, using the found index saved at an earlier point.
    // This is useful for staying with a selected tooth when making display changes.
    public static int getCurrentSelectionPage() {
        int itemsPerPage = PageControls.getItemsPerPage();
        if (isCurrentSelection()) {
            int selectedIndex = getSelectedIndex();
            int page = 1;
            for (int i = itemsPerPage; i < (SharkToothDatabase.toothList.size()); i += itemsPerPage) {
                if (selectedIndex < i) {
                    return page;
                }
                page++;
            }
        }
        int page = 1;
        for (int i = itemsPerPage; i < (SharkToothDatabase.toothList.size()); i += itemsPerPage) {
            if (firstChildIndex < i) {
                return page;
            }
            page++;
        }
        return 1;
    }

    // Saves the found index of the first child of a page. Useful for staying in a general area when making display changes.
    public static void saveFirstChildIndex() {
        firstChildIndex = reconstructIndex(0, 0);
    }

}
