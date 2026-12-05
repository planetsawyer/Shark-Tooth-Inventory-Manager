package com.example;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;

import com.example.Scripts.SharkToothDatabase;
import com.example.Scripts.SharkToothFiltering;
import com.example.Scripts.SharkToothSorting;

/**
 * JavaFX App
 */
public class GUIManager extends Application {

    public static Scene scene;
    public static GridPane inventory = new GridPane();
    public static VBox statisticsArea = new VBox(5);
    public static Label pageIndicator;
    public static VBox detailArea;
    public static Button favoriteFilter;

    public static final DoubleProperty APPLICATION_WIDTH = new SimpleDoubleProperty(1400);
    public static final DoubleProperty APPLICATION_HEIGHT = new SimpleDoubleProperty(900);

    public static StackPane mainMenuWrapper;
    public static StackPane addSharkToothWrapper;
    public static StackPane viewCollectionMenu;

    public static ComboBox<String> locationFilterDropdownBox = new ComboBox<String>();
    public static ComboBox<String> typeFilterDropdownBox = new ComboBox<String>();
    @Override
    public void start(Stage stage) throws IOException, URISyntaxException, FileNotFoundException {
        SharkToothDatabase.LoadDatabase();
        scene = new Scene(createMainMenu(stage), 1400, 900);

        APPLICATION_WIDTH.bind(scene.widthProperty());
        APPLICATION_HEIGHT.bind(scene.heightProperty());

        scene.getStylesheets().add(GUIManager.class.getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(GUIManager.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    // Creates the main menu, with buttons and a title.
    public static StackPane createMainMenu(Stage stage) {
        if (!(mainMenuWrapper == null)) {
            return mainMenuWrapper;
        }

        mainMenuWrapper = new StackPane();
        ImageView background = new ImageView(Assets.MAIN_BACKGROUND);
        VBox mainMenu = new VBox(50);
        VBox mainMenuButtons = new VBox(20);
        Rectangle tint = new Rectangle();

        Assets.setStandardTint(mainMenuWrapper, tint);
        Assets.backgroundImageHandling(mainMenuWrapper, background);

        Label titleLabel = new Label("Shark Tooth Inventory Manager");

        Button addSharkTooth = new Button("Add Shark Tooth");
        Button viewCollection = new Button("View Collection");
        Button exitButton = new Button("Exit");

        addSharkTooth.setOnAction(event -> {scene.setRoot(createAddSharkToothMenu(stage));});
        viewCollection.setOnAction(event -> {scene.setRoot(createViewCollectionMenu(stage));});
        exitButton.setOnAction(event -> {stage.close();});

        mainMenuButtons.getChildren().addAll(addSharkTooth, viewCollection, exitButton);
        mainMenu.getChildren().addAll(titleLabel, mainMenuButtons);
        mainMenu.setAlignment(Pos.CENTER);
        mainMenuButtons.setAlignment(Pos.CENTER);
        mainMenuWrapper.getChildren().addAll(background, tint, mainMenu);

        for (Node button : mainMenuButtons.getChildren()) {
            Button b = (Button) button;
            b.getStyleClass().add("large");
            b.setBackground(new Background(Assets.setBackgroundProperties(Assets.LARGE_BUTTONS_BACKGROUND)));
        }
        mainMenu.getStyleClass().add("main-menu");
        titleLabel.getStyleClass().add("large");

        return mainMenuWrapper;

    }

    // Refers to the EditSharkToothGUI.java class to set up a GUI for adding new shark teeth.
    private static StackPane createAddSharkToothMenu(Stage stage) {
        if (!(addSharkToothWrapper == null)) {
            return addSharkToothWrapper;
        }

        EditSharkToothGUI addGUI = new EditSharkToothGUI();
        addSharkToothWrapper = addGUI.initializeEditSharkToothGUI(stage);
        addGUI.initializeForAdding();
        
        return addSharkToothWrapper;
    }

    // Creates the eentire viewing area with filters/sorts, an inventory, paging controls, a detail/focus area, and viewable statistics.
    private static StackPane createViewCollectionMenu(Stage stage) {
        if (!(viewCollectionMenu == null)) {
            return viewCollectionMenu;
        }

        viewCollectionMenu = new StackPane(); // main viewing pane, allows for some corner tricks
        BorderPane viewingAreas = new BorderPane(); // will be used for top, center, right
        HBox filtersAndSorts = new HBox(20); // top of border pane
        ImageView background = new ImageView(Assets.MAIN_BACKGROUND);

        Assets.backgroundImageHandling(viewCollectionMenu, background);

        /* Top filtering/sorting bar starts */
        Button clearFilters = new Button("Clear Filters");

        HBox sizeFilter = new HBox(5);
        Label sizeFilterLabel = new Label("Filter size");
        TextField sizeFilterInput = new TextField();
        sizeFilterInput.setPromptText("Enter size");
        sizeFilter.getChildren().addAll(sizeFilterLabel, sizeFilterInput);

        PauseTransition sizePause = new PauseTransition(Duration.millis(1000));
        sizeFilterInput.textProperty().addListener((observable, oldVal, newVal) -> {
            sizePause.setOnFinished((event) ->  {
                if (!(Validation.checkSize(newVal))) {
                    SharkToothFiltering.clearFilter("size");
                    return;
                }
                double size = Double.parseDouble(newVal);
                SharkToothFiltering.filterBySize(size); 
            });
            sizePause.playFromStart();
        });

        HBox dateFilter = new HBox(5);
        Label dateFilterLabel = new Label("Filter date");
        TextField dateInput = new TextField();
        dateInput.setPromptText("Ex: 2025-11-27");
        dateFilter.getChildren().addAll(dateFilterLabel, dateInput);

        PauseTransition datePause = new PauseTransition(Duration.millis(1000));
        dateInput.textProperty().addListener((observable, oldVal, newVal) -> {
            datePause.setOnFinished((event) ->  {
                if (!(Validation.checkDate(newVal))) {
                    SharkToothFiltering.clearFilter("date");
                    return;
                }
                SharkToothFiltering.filterByDate(newVal); 
            });
            datePause.playFromStart();
        });

        HBox locationFilter = new HBox(5);
        Label locationFilterLabel = new Label("Filter location");

        ArrayList<String> locationsList = SharkToothDatabase.getLocations();
        for (int i = 0; i < locationsList.size(); i++) {
            locationFilterDropdownBox.getItems().add(locationsList.get(i));
        }
        locationFilterDropdownBox.getItems().add(0, "None");
        locationFilterDropdownBox.setValue("None");

        locationFilter.getChildren().addAll(locationFilterLabel, locationFilterDropdownBox);

        locationFilterDropdownBox.setOnAction((event) -> {
            String location = locationFilterDropdownBox.getValue();
            if (location != null) {
                if (location.equals("None")) {
                    SharkToothFiltering.clearFilter("location");
                    return;
                }
                SharkToothFiltering.filterByLocation(location);
            }
        });

        HBox typeFilter = new HBox(5);
        Label typeFilterLabel = new Label("Filter type");

        ArrayList<String> typeList = SharkToothDatabase.getTypes();
        for (int i = 0; i < typeList.size(); i++) {
            typeFilterDropdownBox.getItems().add(typeList.get(i));
        }
        typeFilterDropdownBox.getItems().add(0, "None");
        typeFilterDropdownBox.setValue("None");

        typeFilter.getChildren().addAll(typeFilterLabel, typeFilterDropdownBox);

        typeFilterDropdownBox.setOnAction((event) -> {
            String type = typeFilterDropdownBox.getValue();
            if (type != null) { // prevents event from occuring when display is simply changed
                if (type.equals("None")) {
                    SharkToothFiltering.clearFilter("type");
                    return;
                }
                SharkToothFiltering.filterByType(type);
            }
        });

        HBox selectedSort = new HBox(5);
        Label selectedSortLabel = new Label("Sort");
        ComboBox<String> selectedSortDropdownBox = new ComboBox<String>();

        selectedSortDropdownBox.getItems().addAll("None", "Largest", "Smallest", "Newest", "Oldest");
        selectedSortDropdownBox.setValue("None");
        selectedSort.getChildren().addAll(selectedSortLabel, selectedSortDropdownBox);

        selectedSortDropdownBox.setOnAction((event) -> {
            String sort = selectedSortDropdownBox.getValue();
            if (sort.equals("None")) {
                SharkToothSorting.clearSort();
                return;
            }
            SharkToothSorting.currentSort = sort;
            SharkToothSorting.applySort();
        });

        /* Clear filters if applicable, clear filter text and set to none */
        clearFilters.setOnAction(event -> {
            if (SharkToothFiltering.anyFiltersOn()) {
                SharkToothFiltering.clearAllFilters();
                sizeFilterInput.setText("");
                dateInput.setText("");
                locationFilterDropdownBox.setValue("None");
                typeFilterDropdownBox.setValue("None");
                selectedSortDropdownBox.setValue("None");
                // set button graphics to empty heart
            }
        });

        filtersAndSorts.getChildren().addAll(sizeFilter, dateFilter, locationFilter, typeFilter, selectedSort);
        viewingAreas.setTop(filtersAndSorts);
        for (Node filterLayout : filtersAndSorts.getChildren()) {
            HBox layout = (HBox) filterLayout;
            layout.setAlignment(Pos.CENTER);
        }
        filtersAndSorts.getChildren().add(0, clearFilters);
        filtersAndSorts.setAlignment(Pos.CENTER);

        viewCollectionMenu.getChildren().addAll(background, viewingAreas);
        /* Top filtering/sorting bar ends */

        /* Paging starts */
        HBox paging = new HBox(50);
        HBox visiblePages = new HBox(5);
        HBox pageMovement = new HBox(5);
        favoriteFilter = new Button(); // button.setGraphic() later
        favoriteFilter.setBackground(new Background(Assets.setBackgroundProperties(Assets.FAVORITES_OFF)));

        visiblePages.setAlignment(Pos.CENTER);
        pageMovement.setAlignment(Pos.CENTER);

        favoriteFilter.setOnAction(event -> {SharkToothFiltering.filterByFavorite();});

        Label visiblePagesLabel = new Label("Items per page");
        ComboBox<Integer> visiblePagesDropdownBox = new ComboBox<Integer>();
        visiblePagesDropdownBox.getItems().addAll(9, 16, 25);

        pageIndicator = new Label("Page 1 of " + PageControls.updateMaxPages());
        visiblePagesDropdownBox.setValue(16);
        Button increasePage = new Button();
        Button decreasePage = new Button();
        increasePage.setBackground(new Background(Assets.setBackgroundProperties(Assets.PAGE_RIGHT)));
        decreasePage.setBackground(new Background(Assets.setBackgroundProperties(Assets.PAGE_LEFT)));

        PageControls.displayPage(inventory);

        inventory.hgapProperty().bind(Bindings.min(inventory.widthProperty(), inventory.heightProperty()).multiply(0.02));
        inventory.vgapProperty().bind(inventory.hgapProperty());

        inventory.setAlignment(Pos.CENTER);
        viewingAreas.setCenter(inventory);

        increasePage.setOnAction(event -> {PageControls.increasePage(inventory, pageIndicator);});
        decreasePage.setOnAction(event -> {PageControls.decreasePage(inventory, pageIndicator);});
        visiblePagesDropdownBox.setOnAction(event -> {PageControls.setItemsPerPage(visiblePagesDropdownBox.getValue(), inventory, pageIndicator);});

        visiblePages.getChildren().addAll(visiblePagesLabel, visiblePagesDropdownBox);
        pageMovement.getChildren().addAll(pageIndicator, decreasePage, increasePage);

        paging.getChildren().addAll(visiblePages, pageMovement, favoriteFilter);

        viewingAreas.setBottom(paging);
        /* Paging ends */

        /* Back button */
        Button inventoryBack = new Button("Back");
        Region spacer = new Region();
        paging.getChildren().addAll(spacer, inventoryBack);
        HBox.setHgrow(spacer, Priority.ALWAYS);
        inventoryBack.setAlignment(Pos.CENTER);

        inventoryBack.setOnAction(event -> {
            scene.setRoot(createMainMenu(stage));
            if (SharkToothFiltering.anyFiltersOn() || SharkToothSorting.isSorted) {
                SharkToothFiltering.clearAllFilters();
                SharkToothSorting.clearSort();
                sizeFilterInput.setText("");
                dateInput.setText("");
                locationFilterDropdownBox.setValue("None");
                typeFilterDropdownBox.setValue("None");
                selectedSortDropdownBox.setValue("None");
            }
            // favorite box to default image;
        });
        
        /* Sets up entire side panel wih tabs between detail area and statistics */
        VBox sidePanel = new VBox();
        TabPane sidePanelTabs = new TabPane();
        sidePanel.getChildren().add(sidePanelTabs);
        Tab detailAreaTab = new Tab("Details");
        Tab statisticsAreaTab = new Tab("Inventory Statistics");
        sidePanelTabs.getTabs().addAll(detailAreaTab, statisticsAreaTab);
        detailAreaTab.setClosable(false);
        statisticsAreaTab.setClosable(false);
        VBox.setVgrow(sidePanelTabs, Priority.ALWAYS);
        sidePanelTabs.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        sidePanel.prefWidthProperty().bind(PageControls.imageSizes.multiply(DetailArea.focusAreaMultiplier).multiply(1.3));

        /* Displays detail/focus area */
        detailArea = new VBox(20);
        detailAreaTab.setContent(detailArea);
        viewingAreas.setRight(sidePanel);
        DetailArea.showSelectedDetailsDefault(detailArea);

        inventory.setOnMouseClicked(event -> {DetailArea.showSelectedDetails(event, detailArea);});

        /* Displays statistcs tab */
        StatisticsArea.populateStatistics(statisticsArea);
        ScrollPane statisticsScrolling = new ScrollPane(statisticsArea);
        statisticsAreaTab.setContent(statisticsScrolling);
        statisticsScrolling.setFitToHeight(false); // statistcsArea does not take width of ScrollPane
        statisticsScrolling.setFitToWidth(true); // statisticsArea does take width of ScrollPane
        statisticsScrolling.setHbarPolicy(ScrollBarPolicy.NEVER); // never show horizontal scrolling
        statisticsScrolling.setVbarPolicy(ScrollBarPolicy.AS_NEEDED); // show vertical scrolling if needed
        statisticsScrolling.setPadding(new Insets(5, 5, 5, 5));

        // CSS tags
        increasePage.getStyleClass().add("paging-match");
        decreasePage.getStyleClass().add("paging-match");
        visiblePagesDropdownBox.getStyleClass().add("small");
        visiblePagesDropdownBox.setBackground(new Background(Assets.setBackgroundProperties(Assets.SMALL_FIELD_BACKGROUND)));
        visiblePagesLabel.getStyleClass().add("small");
        pageIndicator.getStyleClass().add("small");
        clearFilters.getStyleClass().addAll("small", "blend");
        favoriteFilter.getStyleClass().add("medium");
        sizeFilterInput.getStyleClass().add("small");
        sizeFilterInput.setBackground(new Background(Assets.setBackgroundProperties(Assets.SMALL_FIELD_BACKGROUND)));
        dateInput.getStyleClass().add("small");
        dateInput.setBackground(new Background(Assets.setBackgroundProperties(Assets.SMALL_FIELD_BACKGROUND)));
        locationFilterDropdownBox.getStyleClass().add("small");
        locationFilterDropdownBox.setBackground(new Background(Assets.setBackgroundProperties(Assets.SMALL_FIELD_BACKGROUND)));
        typeFilterDropdownBox.getStyleClass().add("small");
        typeFilterDropdownBox.setBackground(new Background(Assets.setBackgroundProperties(Assets.SMALL_FIELD_BACKGROUND)));
        selectedSortDropdownBox.getStyleClass().add("small");
        selectedSortDropdownBox.setBackground(new Background(Assets.setBackgroundProperties(Assets.SMALL_FIELD_BACKGROUND)));
        viewingAreas.getRight().getStyleClass().add("detail-area");
        statisticsScrolling.getStyleClass().add("hide-background");
        statisticsArea.getStyleClass().add("hide-background");
        sidePanelTabs.getStyleClass().add("hide-background");
        inventoryBack.getStyleClass().add("large-back");
        inventoryBack.setBackground(new Background(Assets.setBackgroundProperties(Assets.LARGE_BACK_BACKGROUND)));
        viewingAreas.getTop().getStyleClass().add("filters-and-sorts"); // top bar
        viewingAreas.getCenter().getStyleClass().add("inventory-area"); // center area
        viewingAreas.getBottom().getStyleClass().add("paging-area");

        return viewCollectionMenu;
    }



    public static void main(String[] args) {
        launch();
    }

}