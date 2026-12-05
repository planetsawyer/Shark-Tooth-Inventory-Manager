package com.example;

import com.example.Scripts.SharkToothDatabase;
import com.example.Scripts.SharkToothFiltering;

import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.image.*;
import java.util.ArrayList;
import java.util.HashMap;

import com.example.Scripts.SharkTooth;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;

import java.nio.file.Path;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public class PageControls {

    private static HashMap<String, Image> imageCache = new HashMap<String, Image>(); // stores cached images
    private static int itemsPerPage = 16;
    private static int pageNumber = 1;
    private static int maxPages;
    private static final int minPages = 1;
    public static DoubleProperty imageSizes = new SimpleDoubleProperty(165.6);
    private static Image prevImage; // keeps track of previous heart images
    private static ArrayList<SharkTooth> currentSubset;


    public static int getPageNumber() {
        return pageNumber;
    }

    public static void setPageNumber(int page, Label pageIndicator) {
        pageNumber = page;
        pageIndicator.setText("Page " + pageNumber + " of " + maxPages);
    }

    public static int getItemsPerPage() {
        return itemsPerPage;
    }

    public static int getMaxPages() {
        return maxPages;
    }

    // Sets number of viewable items per page, available in 9, 16, and 25. Redisplays page.
    public static void setItemsPerPage(int num, GridPane inventory, Label pageIndicator) {
        itemsPerPage = num;
        updateMaxPages();
        setPageNumber(DetailArea.getCurrentSelectionPage(), pageIndicator);
        displayPage(inventory);
    }

    // ensures accuracy of maxPages variable, sets pageIndicator label.
    public static int updateMaxPages() {
        maxPages = ((int) SharkToothDatabase.getActiveList().size() / itemsPerPage);
        if (SharkToothDatabase.getActiveList().size() % itemsPerPage != 0) {
            maxPages += 1;
        }
        if (maxPages == 0) {
            maxPages = 1;
        }
        if (pageNumber > maxPages) { // prevent pageNumber from being greater than maxPages
            pageNumber--;
        }
        if (GUIManager.pageIndicator != null) { // if the inventory/paging has been loaded, worry about label accuracy
            setPageNumber(pageNumber, GUIManager.pageIndicator);
        }
        return maxPages;
    }
    
    // increases the current page, displays new page, and sets relevant labels.
    public static boolean increasePage(GridPane inventory, Label pageIndicator) {
        if (pageNumber == maxPages) {
            return false;
        }
        pageNumber++;
        displayPage(inventory);
        pageIndicator.setText("Page " + pageNumber + " of " + maxPages);

        return true;
    }

    // decreases the current page, displays new page, and sets relevant labels.
    public static boolean decreasePage(GridPane inventory, Label pageIndicator) {
        if (pageNumber == minPages) {
            return false;
        }
        pageNumber--;
        displayPage(inventory);
        pageIndicator.setText("Page " + pageNumber + " of " + maxPages);

        return true;
    }

    /* 
     * Responsible for displaying all items in the inventory, managing dynamic sizing, controlling favoriting image states 
     * (also updates favoriting information in files), shows loading states, and saves some other basic information for paging decisions.
     */
    public static void displayPage(GridPane inventory) {

        // clear previous inventory items
        inventory.getChildren().clear();
        int col = 0;
        int row = 0;

         currentSubset = new ArrayList<>(getCurrentSubset());

        // put each item into the GridPane
        for (int i = 0; i < currentSubset.size(); i++) {
            int per = (int) Math.sqrt(itemsPerPage);
            row = i / per;
            col = i % per;
            int index = (row * per) + col;
            ImageView item = new ImageView();
            Image image = findToothImage(index);
            item.setImage(image);
            item.setFitWidth(imageSizes.get());
            item.setPreserveRatio(true);
            Platform.runLater(() -> {setImageSizes(item, inventory);});
            if (i == 0) { // set width listening on only one image, the first
                item.fitWidthProperty().addListener((observable, oldVal, newVal) -> {imageSizes.set(newVal.doubleValue());});
            }

            StackPane imageContainer = new StackPane();
            ProgressIndicator loading = new ProgressIndicator(); // Have a loading indicator appear in place of the image (if applicable)
            Rectangle select = new Rectangle();
            ImageView favoriteIcon = new ImageView();

            imageContainer.getChildren().addAll(item, loading, select, favoriteIcon);

            if (currentSubset.get(index).isFavorite) {
                favoriteIcon.setImage(Assets.HEART_SELECTED);
            }
            else {
                favoriteIcon.setImage(Assets.HEART_DESELECTED);
            }
            StackPane.setAlignment(favoriteIcon, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(favoriteIcon, new Insets(3));
            favoriteIcon.setVisible(false);

            // Highlights for hovered over items
            select.setFill(Color.rgb(32, 181, 211));
            select.widthProperty().bind(item.fitWidthProperty());
            select.heightProperty().bind(item.fitHeightProperty());
            select.setOpacity(0.4);
            select.setVisible(false);
            select.setMouseTransparent(true);

            // Stop showing loading when image loads
            if (image.getProgress() < 1.0) {
                image.progressProperty().addListener((observable, oldValue, newValue) -> {
                    if (newValue.doubleValue() >= 1.0) {
                        loading.setVisible(false);
                        loading.setManaged(false);
                    }
                });
            }
            else { // Already done loading, don't show loading
                loading.setVisible(false);
                loading.setManaged(false);
            }

            // Stop showing loading when loading a loading error occurs
            image.errorProperty().addListener((observable, oldValue, newValue) -> {
                loading.setVisible(false);
                loading.setManaged(false);
            });

            // Highlight a hovered over item
            imageContainer.setOnMouseEntered((event) -> {
                select.setVisible(true);
                favoriteIcon.setVisible(true);
            });

            // Dehighlight a moved away from item
            imageContainer.setOnMouseExited((event) -> {
                select.setVisible(false);
                favoriteIcon.setVisible(false);
            });

            // Sets hovering heart image when not selected only
            favoriteIcon.setOnMouseEntered((event) -> {
                prevImage = favoriteIcon.getImage();
                if (favoriteIcon.getImage().equals(Assets.HEART_SELECTED)) {
                    return;
                }
                favoriteIcon.setImage(Assets.HEART_HOVER);
            });

            // Deselects hovering heart image when mouse exits
            favoriteIcon.setOnMouseExited((event) -> {
                favoriteIcon.setImage(prevImage);
            });

            // Toggles heart selection image
            favoriteIcon.setOnMouseClicked((event) -> {
                if (prevImage.equals(Assets.HEART_SELECTED)) {
                    prevImage = Assets.HEART_DESELECTED;
                    favoriteIcon.setImage(Assets.HEART_HOVER);
                }
                else {
                    favoriteIcon.setImage(Assets.HEART_SELECTED);
                    prevImage = Assets.HEART_SELECTED;
                }
                
                // Find its index in the active list
                ImageView selected = (ImageView) event.getTarget();
                int curRow = GridPane.getRowIndex(selected.getParent());
                int curCol = GridPane.getColumnIndex(selected.getParent());
                int selectedIndex = DetailArea.reconstructIndex(curRow, curCol);
                int selectedId = SharkToothDatabase.getActiveList().get(selectedIndex).getId();

                // Use the id to find the item in the actual list, update file
                for (int j = 0; j < SharkToothDatabase.toothList.size(); j++) {
                    SharkTooth tooth = SharkToothDatabase.toothList.get(j);
                    if (tooth.getId() == selectedId) {
                        tooth.isFavorite = !tooth.isFavorite;
                        try {
                            SharkToothDatabase.WriteSharkTeethToFiles();
                            System.out.println("Saved to files");
                        }
                        catch (FileNotFoundException fnfe) {
                            System.out.println("Could not find files to update favorite property");
                        }
                        catch (IOException ioe) {
                            System.out.println("I/O exception when updating favorite property");
                        }
                        break;
                    }
                }

                event.consume(); // stops heart from displaying in detail area (no bubbling)

                // Reload inventory if favorite filtering is enabled
                if (SharkToothFiltering.currentFilters[4] != null) {
                    displayPage(inventory);
                }
            });
            

            inventory.add(imageContainer, col, row); // add to inventory area
        }
        DetailArea.saveFirstChildIndex(); // used for page decisions
    }

    /* 
     * Finds the tooth image by grabbing the image file from user images if exists, otherwise 
     * the default image is used. Images are cached into a HashMap to prevent redundant image loading.
     */
    private static Image findToothImage(int index) {
        String imgURL = currentSubset.get(index).picture; // Retrieves image file name
        // Is the filename in the image cache?
        if (imageCache.containsKey(imgURL)) {
            return imageCache.get(imgURL);
        }
        
        // Grab user images path and append image file name
        Path toothImage = SharkToothDatabase.getUserImagesPath();
        toothImage = toothImage.resolve(imgURL);
            try {
                File toothFile = new File(toothImage.toString()); // create a file using that path
                if (toothFile.exists()) {
                    Image image = new Image(toothFile.toURI().toString(), 0, 0, true, true, true);
                    imageCache.put(imgURL, image); // add image to cache
                    return image;
                }
                imageCache.put(imgURL, Assets.DEFAULT_IMAGE); // puts default image in cache if file doesnt exist
                return Assets.DEFAULT_IMAGE;
            }
            catch (Exception e) {
                e.printStackTrace();
                return Assets.DEFAULT_IMAGE; // default image if error
            }
    }

    /*
     * Forces images and their gaps to comply to a set scale.
     */
    private static void setImageSizes(ImageView item, GridPane inventory) {
        int per = (int) Math.sqrt(itemsPerPage);
        item.fitWidthProperty().bind(Bindings.min(inventory.widthProperty(), inventory.heightProperty()).multiply(0.90).multiply(1.0/per));
        item.fitHeightProperty().bind(item.fitWidthProperty());
    }

    /*
     * Uses page information to decide which subset of the currently active list is being viewed.
     */
    public static ArrayList<SharkTooth> getCurrentSubset() {
        int maxSize = SharkToothDatabase.getActiveList().size();
        int startIndex = (pageNumber - 1) * itemsPerPage;
        int endIndex = startIndex + itemsPerPage;
        if (endIndex > maxSize) {
            endIndex = maxSize;
        }
        return new ArrayList<SharkTooth>(SharkToothDatabase.getActiveList().subList(startIndex, endIndex));

    }
}
