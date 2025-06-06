package com.labpro.test;

import javafx.application.Application;
import javafx.stage.Stage;
import com.labpro.Controller.MainController;

/**
 * Test the Analytics Plugin with JavaFX charts
 * This will launch the main controller where you can:
 * 1. Click on "Plugins" menu
 * 2. Select "Load Plugin..." to load the Analytics plugin
 * 3. Select "Analytics" from the menu to display the chart
 */
public class AnalyticsPluginTest extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        MainController controller = new MainController();
        controller.start(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
