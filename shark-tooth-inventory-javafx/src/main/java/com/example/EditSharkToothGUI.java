package com.example;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import javax.imageio.ImageIO;

import com.example.Scripts.SharkTooth;
import com.example.Scripts.SharkToothDatabase;
import com.example.Scripts.SharkToothFiltering;

import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class EditSharkToothGUI {

    private File chosenFile; //used to save images when creating new objects
    private Label editError = new Label("");
    private TextField sharkToothSize = new TextField();
    private TextField sharkToothDate = new TextField();
    private TextField sharkToothLocation = new TextField();
    private TextField sharkToothType = new TextField();
    private Button editItem = new Button();
    private ImageView imagePreview = new ImageView();
    private Button editSharkToothBack = new Button("Back");
    private StackPane editSharkToothMenu = new StackPane();
    private Optional<WritableImage> croppedImage;
    
    // Sets up the editing/adding GUI and utilizes the ImageCropper.
    public StackPane initializeEditSharkToothGUI(Stage stage) {
        ImageView background = new ImageView(Assets.MAIN_BACKGROUND);
        Rectangle tint = new Rectangle();
        VBox editSharkToothMenuItems = new VBox(30);
        VBox editSharkToothFields = new VBox(20);
        HBox editSharkToothData = new HBox(25);
        VBox editSharkToothImage = new VBox(10);
        StackPane imagePreviewHolder = new StackPane();
        editError.setText("");
        editError.setStyle("-fx-text-fill: #bd6464");

        Assets.setStandardTint(editSharkToothMenu, tint);
        Assets.backgroundImageHandling(editSharkToothMenu, background);

        Label editSharkToothLabel = new Label("Enter Shark Tooth Information");

        imagePreview.setFitWidth(ImageCropper.CROP_SIZE);
        imagePreview.setFitHeight(ImageCropper.CROP_SIZE);
        imagePreview.setPreserveRatio(true);

        Button uploadImage = new Button("Upload Image");

        uploadImage.setOnAction(event -> {
            chosenFile = null;
            FileChooser fileChooser = new FileChooser();

            fileChooser.setTitle("Select an image");

            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpeg", "*.jpg", "*.gif"));

            chosenFile = fileChooser.showOpenDialog(stage);

            if (chosenFile != null) {
                Image chosenImage = new Image(chosenFile.toURI().toString());
                croppedImage = ImageCropper.crop(stage, chosenImage);
                if (croppedImage.isPresent()) {
                    imagePreview.setImage(croppedImage.get());
                }
                else {
                    chosenFile = null;
                }
            }
        });

        editSharkToothBack.setOnAction(event -> {GUIManager.scene.setRoot(GUIManager.createMainMenu(stage));});

        imagePreviewHolder.getChildren().add(imagePreview);
        editSharkToothFields.getChildren().addAll(sharkToothSize, sharkToothDate, sharkToothLocation, sharkToothType);
        editSharkToothImage.getChildren().addAll(imagePreviewHolder, uploadImage);
        editSharkToothData.getChildren().addAll(editSharkToothImage, editSharkToothFields);
        editSharkToothMenuItems.getChildren().addAll(editSharkToothLabel, editSharkToothData, editError, editItem);
        editSharkToothMenu.getChildren().addAll(background, tint, editSharkToothMenuItems, editSharkToothBack);

        for (Node field : editSharkToothFields.getChildren()) {
            TextField f = (TextField) field;
            f.getStyleClass().add("large");
        }
        editSharkToothLabel.getStyleClass().add("large");
        editItem.getStyleClass().add("large");
        editItem.setBackground(new Background(Assets.setBackgroundProperties(Assets.LARGE_BUTTONS_BACKGROUND)));
        imagePreviewHolder.getStyleClass().add("image-preview");
        uploadImage.getStyleClass().add("small");
        editSharkToothBack.getStyleClass().add("large-back");
        editSharkToothBack.setBackground(new Background(Assets.setBackgroundProperties(Assets.LARGE_BACK_BACKGROUND)));
        editError.getStyleClass().add("small");

        editSharkToothImage.setAlignment(Pos.CENTER);
        editSharkToothData.setAlignment(Pos.CENTER);
        editSharkToothMenuItems.setAlignment(Pos.CENTER);
        StackPane.setAlignment(editSharkToothBack, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(editSharkToothBack, new Insets(20));

        return editSharkToothMenu;
    }

    // Changes text field placeholders to hold adding instructions and adds the finished product. Makes the editing/adding GUI fit for adding.
    public void initializeForAdding() {

        sharkToothSize.setPromptText("Enter size (mm)");
        sharkToothDate.setPromptText("(yyyy-mm-dd) found");
        sharkToothLocation.setPromptText("Enter location found");
        sharkToothType.setPromptText("Enter type");
        editItem.setText("Add Shark Tooth");

        editItem.setOnAction(event -> {

            if (!(editValidation())) { // checks all entered values, revealing error message if necessary
                return;
            }

            SharkTooth tooth = createSharkToothFromValues();

            try {
                SharkToothDatabase.addSharkTooth(tooth);
            }
            catch (IOException ioe) {
                ioe.printStackTrace();
            }

            imagePreview.setImage(null);
            sharkToothSize.setText(null);
            sharkToothDate.setText(null);
            sharkToothLocation.setText(null);
            sharkToothType.setText(null);

        });
    }

    // Changes text field placeholders to hold previous values and replaces new tooth with old. Makes the editing/adding GUI fit for editing.
    public boolean initializeForEditing(Stage editInfoStage) {
        editSharkToothMenu.getChildren().remove(editSharkToothBack);
        int index = DetailArea.getSelectedIndexInActualList();
        if (index == -1) {
            return false;
        }
        SharkTooth tooth = SharkToothDatabase.toothList.get(index);
        sharkToothSize.setText(String.valueOf(tooth.size));
        sharkToothDate.setText(tooth.date);
        sharkToothLocation.setText(tooth.location);
        sharkToothType.setText(tooth.type);
        editItem.setText("Edit Shark Tooth");
        imagePreview.setImage(DetailArea.getCurrentSelection().getImage());

        editItem.setOnAction((event) -> {

            if (!(editValidation())) { // checks all entered values, revealing error message if necessary
                return;
            }

            SharkTooth newTooth = createSharkToothFromValues();

            boolean isPictureChanged = false;

            // use old picture if the picture was not changed
            if (newTooth.picture.equals("NONE")) {
                newTooth.picture = tooth.picture;
            }
            else {
                isPictureChanged = true;
                DetailArea.selectedImageView.setImage(croppedImage.get());
            }

            SharkToothDatabase.toothList.set(index, newTooth); // update tooth

            // reload page if info change could affect item placement
            if (SharkToothFiltering.anyFiltersOn() || isPictureChanged) {
                PageControls.displayPage(GUIManager.inventory);
            }

            DetailArea.setSelectedDetails(DetailArea.getSelectedIndex()); // refresh individual statistcs of detail area
            StatisticsArea.populateStatistics(GUIManager.statisticsArea); // refresh entire statistics area (tab)

            
            try {
                SharkToothDatabase.WriteSharkTeethToFiles(); // write changes to files
            }
            catch (FileNotFoundException fnfe) {
                System.out.println("Error while saving to files");
                fnfe.printStackTrace();
            }
            catch (IOException ioe) {
                System.out.println("Error while saving to files");
                ioe.printStackTrace();
            }

            editInfoStage.close(); // close window
        });

        return true;
    }

    /* returns false if there is a validation error, true otherwise */
    private boolean editValidation() {
        if (!(Validation.checkSize(sharkToothSize.getText()))) {
            editError.setText("Enter valid size");
            return false;
        }
        else if (!(Validation.checkDate(sharkToothDate.getText()))) {
            editError.setText("Enter valid date in form yyyy-mm-dd");
            return false;
        }
        else if (!(Validation.checkLocation(sharkToothLocation.getText()))) {
            editError.setText("Enter non-empty string for location");
            return false;
        }
        else if (!(Validation.checkType(sharkToothType.getText()))) {
            editError.setText("Enter non-empty string for type");
            return false;
        }

        editError.setText("");
        return true;
    }

    // Creates a shark tooth from values held in text fields, saving new user images if necessary.
    private SharkTooth createSharkToothFromValues() {
        String picture = "NONE";
        Double size = Double.parseDouble(sharkToothSize.getText());
        String location = sharkToothLocation.getText();
        String date = sharkToothDate.getText(); // will be changed
        String type = sharkToothType.getText();

        if (chosenFile != null) { // Did the user upload an image? If so, save it.
            Path destination = SharkToothDatabase.getUserImagesPath();
            String uniqueName = UUID.randomUUID() + "_" + chosenFile.getName(); // create unique filename
            destination = destination.resolve(uniqueName);
            picture = uniqueName;
            chosenFile = null;

            try {
                ImageIO.write(SwingFXUtils.fromFXImage(croppedImage.get(), null), "png", new File(destination.toString()));
            }
            catch (IOException ioe) {
                ioe.printStackTrace();
            }
        }

        return new SharkTooth(picture, size, location, date, type, false);
    }

    // Method for refreshing information held in types/locations dropdown boxes.
    public static void refreshTypesAndLocations() {
        ArrayList<String> locationsList = SharkToothDatabase.getLocations();
        GUIManager.locationFilterDropdownBox.getItems().clear();
        for (int i = 0; i < locationsList.size(); i++) {
            GUIManager.locationFilterDropdownBox.getItems().add(locationsList.get(i));
        }
        GUIManager.locationFilterDropdownBox.getItems().add(0, "None");
        GUIManager.locationFilterDropdownBox.setValue("None");

        ArrayList<String> typeList = SharkToothDatabase.getTypes();
        GUIManager.typeFilterDropdownBox.getItems().clear();
        for (int i = 0; i < typeList.size(); i++) {
            GUIManager.typeFilterDropdownBox.getItems().add(typeList.get(i));
        }
        GUIManager.typeFilterDropdownBox.getItems().add(0, "None");
        GUIManager.typeFilterDropdownBox.setValue("None");
    }
}
