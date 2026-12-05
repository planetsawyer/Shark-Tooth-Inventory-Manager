package com.example;

import java.util.Optional;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class ImageCropper {

    private Image image;
    private ImageView imageView;
    private Stage cropStage = new Stage();
    private StackPane cropArea = new StackPane(); // the area that the image must adhere to
    public static final double CROP_SIZE = 350;
    private double initialScaling;
    private double mouseStartX;
    private double mouseStartY;
    private double imageStartX;
    private double imageStartY;
    private WritableImage croppedImage;
    private VBox mainLayout = new VBox(15);
    private StackPane mainLayoutWrapper = new StackPane();
    private ImageView background = new ImageView(Assets.MAIN_BACKGROUND);
    private Rectangle backgroundTint = new Rectangle();

    public ImageCropper (Window window, Image image) {
        this.image = image;
        imageView = new ImageView(image);
        
        if (window != null) {
            cropStage.initOwner(window);
        }

        cropStage.initModality(Modality.APPLICATION_MODAL);

        createImageCropper();
    }

    private void createImageCropper() {
        cropArea.setPrefWidth(CROP_SIZE);
        cropArea.setPrefHeight(CROP_SIZE);
        cropArea.setMinHeight(CROP_SIZE);
        cropArea.setMinWidth(CROP_SIZE);
        cropArea.setMaxHeight(CROP_SIZE);
        cropArea.setMaxWidth(CROP_SIZE);

        // everything outside crop area is not visible
        Rectangle visibleSpace = new Rectangle(CROP_SIZE, CROP_SIZE);
        visibleSpace.setX(0);
        visibleSpace.setY(0);
        cropArea.setClip(visibleSpace);

        initialScaling = Math.max( // What the is most we can shrink the image by to still cover the cropping area
            CROP_SIZE / image.getWidth(),
            CROP_SIZE / image.getHeight()
        );

        imageView.setPreserveRatio(false); // Handled through coding logic
        imageView.setSmooth(true);
        imageView.setMouseTransparent(true);

        // shrink image to just cover cropping area
        imageView.setFitWidth(image.getWidth() * initialScaling); 
        imageView.setFitHeight(image.getHeight() * initialScaling);

        cropArea.getChildren().add(imageView);

        cropArea.setOnMousePressed((event) -> { // Grab initial positions of mouse and image
            mouseStartX = event.getSceneX();
            mouseStartY = event.getSceneY();

            imageStartX = imageView.getTranslateX();
            imageStartY = imageView.getTranslateY();
        });

        cropArea.setOnMouseDragged((event) -> { // calculate where image should be move to
            double newImageX = imageStartX + (event.getSceneX() - mouseStartX);
            double newImageY = imageStartY + (event.getSceneY() - mouseStartY);

            imageView.setTranslateX(newImageX);
            imageView.setTranslateY(newImageY);

            validateImageMovements(); // ensure whitespace is not shown (the user can not drag outside the bounds of the image).
        });

        // Zoom slider setup
        Slider slider = new Slider(1, 3, 1);
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit(1);
        slider.setBlockIncrement(0.1);
        slider.setMaxWidth(CROP_SIZE);

        slider.valueProperty().addListener((observable, oldVal, newVal) -> { // Make image larger depending on zoom multiplier (illusion of getting closer).
            double zoomMultiplier = newVal.doubleValue();

            imageView.setFitWidth(image.getWidth() * initialScaling * zoomMultiplier);
            imageView.setFitHeight(image.getHeight() * initialScaling * zoomMultiplier);

            validateImageMovements();
        });

        Button useImage = new Button("Use Image");
        Button cancelCropping = new Button("Cancel");
        Button resetCropping = new Button("Reset");
        HBox cropperButtons = new HBox(10);

        Label cropLabel = new Label("Drag the image and use the slider");
        Label zoomLabel = new Label("Drag the slider to adjust zoom");

        cropperButtons.getChildren().addAll(useImage, cancelCropping, resetCropping);
        mainLayout.getChildren().addAll(cropLabel, cropArea, slider, zoomLabel, cropperButtons);
        mainLayout.setAlignment(Pos.CENTER);
        cropperButtons.setAlignment(Pos.CENTER);

        cropLabel.setStyle("-fx-text-fill: white");
        zoomLabel.setStyle("-fx-text-fill: white");
        useImage.getStyleClass().add("small");
        cancelCropping.getStyleClass().add("small");
        resetCropping.getStyleClass().add("small");
        cropLabel.getStyleClass().add("medium");
        zoomLabel.getStyleClass().add("medium");

        useImage.setOnAction((event) -> { // store the viewable parts of the image in croppedImage
            SnapshotParameters parameters = new SnapshotParameters();

            croppedImage = cropArea.snapshot(parameters, new WritableImage((int) CROP_SIZE, (int) CROP_SIZE));
            cropStage.close();
        });

        resetCropping.setOnAction((event) -> { // reset image positions and zoom
            imageView.setTranslateX(0); // reset Y position
            imageView.setTranslateY(0); // reset X position
            slider.setValue(1); // reset zoom
        });

        cancelCropping.setOnAction((event) -> {cropStage.close();}); // leave cropping GUI

        cropStage.setResizable(false);
        cropStage.setTitle("Image Cropping");
        Assets.setStandardTint(mainLayoutWrapper, backgroundTint);
        mainLayoutWrapper.getChildren().addAll(background, backgroundTint, mainLayout);
        Scene cropScene = new Scene(mainLayoutWrapper, 1200, 750);
        cropScene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        cropStage.setScene(cropScene);
    }

    /* 
     * Prevent the image from being moved outside of the cropping area. 
     * aka do not expose any whitespace.
     */
    private void validateImageMovements() {

        double imageWidth = imageView.getBoundsInParent().getWidth();
        double imageHeight = imageView.getBoundsInParent().getHeight();

        double maxMovementX = (imageWidth - CROP_SIZE)/2; // how much space either left or right
        double maxMovementY = (imageHeight - CROP_SIZE)/2; // how much space either up or down

        double currentX = imageView.getTranslateX();
        double currentY = imageView.getTranslateY();

        // set image to the maxium x/y or minimum x/y if it is outside of the boundaries
        imageView.setTranslateX(Math.max(-maxMovementX, Math.min(maxMovementX, currentX)));
        imageView.setTranslateY(Math.max(-maxMovementY, Math.min(maxMovementY, currentY)));
    }

    // Helper method to start the cropping
    public static Optional<WritableImage> crop(Window window, Image image) {
        ImageCropper cropper = new ImageCropper(window, image);
        cropper.cropStage.showAndWait();
        
        return Optional.ofNullable(cropper.croppedImage);
    }
}
