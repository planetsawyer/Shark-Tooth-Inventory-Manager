package com.example;

import java.util.HashMap;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

public class Assets {

    public static Image DEFAULT_IMAGE;
    public static Image HEART_DESELECTED;
    public static Image HEART_SELECTED;
    public static Image HEART_HOVER;
    public static Image MAIN_BACKGROUND;
    public static Image LARGE_BUTTONS_BACKGROUND;
    public static Image SMALL_FIELD_BACKGROUND;
    public static Image LARGE_BACK_BACKGROUND;

    public static Image STATISTICS_BOX_DEFAULT;
    public static Image ANGEL_STATISTICS;
    public static Image GOBLIN_STATISTCS;
    public static Image GREATWHITE_STATISTCS;
    public static Image HAMMERHEAD_STATISTCS;
    public static Image LEMON_STATISTCS;
    public static Image MEGALODON_STATISTICS;
    public static Image SAND_STATISTCS;
    public static Image SANDTIGER_STATISTICS;
    public static Image THRESHER_STATISTCS;
    public static Image TIGER_STATISTCS;
    public static Image UNKNOWN_STATISTICS;
    public static Image PAGE_RIGHT;
    public static Image PAGE_LEFT;
    public static Image TRASH_CAN;
    public static Image FAVORITES_ON;
    public static Image FAVORITES_OFF;

    public static HashMap<String, Image> specialTypes = new HashMap<String, Image>();
    private static int heartSize = 30;
    
    public static void loadAssets() {

        DEFAULT_IMAGE = new Image(Assets.class.getResource("/images/default.png").toExternalForm(), 0, 0, true, true, true); // Default/Fallback Image

        // Favoriting Hearts
        HEART_DESELECTED = new Image(Assets.class.getResource("/images/deselectedheart.png").toExternalForm(), heartSize, heartSize, true, true, true);
        HEART_SELECTED = new Image(Assets.class.getResource("/images/selectedheart.png").toExternalForm(), heartSize, heartSize, true, true, true);
        HEART_HOVER = new Image(Assets.class.getResource("/images/hoverheart.png").toExternalForm(), heartSize, heartSize, true, true, true);

        // Main Background
        MAIN_BACKGROUND = new Image(Assets.class.getResource("/images/shark-tooth-inventory-background.png").toExternalForm(), 1400, 900, true, true);

        // Global Button Backgrounds
        LARGE_BUTTONS_BACKGROUND = new Image(Assets.class.getResource("/images/largebuttons.png").toExternalForm(), 0, 0, true, true, true);
        SMALL_FIELD_BACKGROUND = new Image(Assets.class.getResource("/images/smallfield.png").toExternalForm(), 0, 0, true, true, true);
        LARGE_BACK_BACKGROUND = new Image(Assets.class.getResource("/images/largeback.png").toExternalForm(), 0, 0, true, true, true);

        // Statistics Type Backgrounds
        STATISTICS_BOX_DEFAULT = new Image(Assets.class.getResource("/images/customstatisticsboxtemplate.png").toExternalForm(), 0, 0 , true, true, true);
        ANGEL_STATISTICS = new Image(Assets.class.getResource("/images/angelstatistics.png").toExternalForm(), 0, 0 , true, true, true);
        GOBLIN_STATISTCS = new Image(Assets.class.getResource("/images/goblinstatistics.png").toExternalForm(), 0, 0 , true, true, true);
        GREATWHITE_STATISTCS = new Image(Assets.class.getResource("/images/greatwhitestatistics.png").toExternalForm(), 0, 0 , true, true, true);
        HAMMERHEAD_STATISTCS = new Image(Assets.class.getResource("/images/hammerheadstatistics.png").toExternalForm(), 0, 0 , true, true, true);
        LEMON_STATISTCS = new Image(Assets.class.getResource("/images/lemonstatistics.png").toExternalForm(), 0, 0 , true, true, true);
        MEGALODON_STATISTICS = new Image(Assets.class.getResource("/images/megalodonstatistics.png").toExternalForm(), 0, 0 , true, true, true);
        SAND_STATISTCS = new Image(Assets.class.getResource("/images/sandstatistics.png").toExternalForm(), 0, 0 , true, true, true);
        SANDTIGER_STATISTICS = new Image(Assets.class.getResource("/images/sandtigerstatistics.png").toExternalForm(), 0, 0 , true, true, true);
        THRESHER_STATISTCS = new Image(Assets.class.getResource("/images/thresherstatistics.png").toExternalForm(), 0, 0 , true, true, true);
        TIGER_STATISTCS = new Image(Assets.class.getResource("/images/tigerstatistics.png").toExternalForm(), 0, 0 , true, true, true);
        UNKNOWN_STATISTICS = new Image(Assets.class.getResource("/images/unknownstatistics.png").toExternalForm(), 0, 0 , true, true, true);

        specialTypes.put("angel", ANGEL_STATISTICS);
        specialTypes.put("goblin", GOBLIN_STATISTCS);
        specialTypes.put("great white", GREATWHITE_STATISTCS);
        specialTypes.put("hammerhead", HAMMERHEAD_STATISTCS);
        specialTypes.put("lemon", LEMON_STATISTCS);
        specialTypes.put("megalodon", MEGALODON_STATISTICS);
        specialTypes.put("sand", SAND_STATISTCS);
        specialTypes.put("sand tiger", SANDTIGER_STATISTICS);
        specialTypes.put("thresher", THRESHER_STATISTCS);
        specialTypes.put("tiger", TIGER_STATISTCS);

        Font.loadFont(Assets.class.getResourceAsStream("/fonts/PixeloidSansBold-1jpBg.ttf"), 24);

        // Special Buttons
        PAGE_RIGHT = new Image(Assets.class.getResource("/images/pageright.png").toExternalForm(), 0, 0 , true, true, true);
        PAGE_LEFT = new Image(Assets.class.getResource("/images/pageleft.png").toExternalForm(), 0, 0 , true, true, true);
        TRASH_CAN = new Image(Assets.class.getResource("/images/trashcan.png").toExternalForm(), 0, 0 , true, true, true);
        FAVORITES_ON = new Image(Assets.class.getResource("/images/favoriteson.png").toExternalForm(), 0, 0 , true, true, true);
        FAVORITES_OFF = new Image(Assets.class.getResource("/images/favoritesoff.png").toExternalForm(), 0, 0 , true, true, true);
    }

    public static void backgroundImageHandling(StackPane wrapper, ImageView background) {

        background.setPreserveRatio(true);
        background.setSmooth(false);

        Image image = background.getImage();

        // Find out how much the image must be scaled to cover the layout
        NumberBinding scaling = Bindings.max(
            wrapper.widthProperty().divide(image.getWidth()),
            wrapper.heightProperty().divide(image.getHeight())
        );

        // scale both properties by the scale found above
        background.fitWidthProperty().bind(scaling.multiply(image.getWidth()));
        background.fitHeightProperty().bind(scaling.multiply(image.getHeight()));
    }

    public static void setStandardTint(StackPane wrapper, Rectangle tint) {      
        LinearGradient gradient = new LinearGradient(
        0, 0, 0, 1,              // Start and end coordinates
        true,                   // Proportional coordinates
        CycleMethod.NO_CYCLE,    // Gradient behavior
        new Stop(0, Color.rgb(255, 255, 255)),
        new Stop(1, Color.rgb(0, 0, 0))
        );
        tint.setFill(gradient);

        tint.widthProperty().bind(wrapper.widthProperty());
        tint.heightProperty().bind(wrapper.heightProperty());
        tint.setOpacity(0.2);
    }

    public static BackgroundImage setBackgroundProperties(Image image) {
        BackgroundImage background = new BackgroundImage(
            image, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, BackgroundSize.DEFAULT);
        return background;
    }
}
