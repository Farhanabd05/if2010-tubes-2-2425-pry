package com.labpro.Controller;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import com.labpro.Plugin.IPlugin;
import com.labpro.Plugin.PluginManager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * MainController bertanggung jawab sebagai "navbar" untuk navigasi:
 * - Manajemen Pengiriman (Shipment)
 * - Manajemen Parsel (Parcel)
 * - Manajemen Kurir (Courier)
 * - Runtime Plugin Support
 * 
 * Sesuai Spesifikasi (hal. 5): semua fitur harus dapat diakses melalui GUI.
 */
public class MainController extends Application {

    private BorderPane root;
    private PluginManager pluginManager;
    private ParcelController parcelController;

    @Override
    public void start(Stage primaryStage) {
        // Initialize plugin manager
        pluginManager = new PluginManager();
        
        // Root layout
        root = new BorderPane();

        // Create menu bar for plugins
        MenuBar menuBar = new MenuBar();
        Menu pluginMenu = new Menu("Plugins");
        MenuItem loadPluginItem = new MenuItem("Load Plugin...");
        loadPluginItem.setOnAction(e -> loadPluginDialog());
        pluginMenu.getItems().add(loadPluginItem);
        menuBar.getMenus().add(pluginMenu);

        // HBox sebagai navbar di atas
        HBox navBar = new HBox(10); // spasi horizontal = 10px
        navBar.setPadding(new Insets(10)); // margin di dalam HBox = 10px
        Button shipmentsButton = new Button("Shipments");
        Button parcelsButton   = new Button("Parcels");
        Button couriersButton  = new Button("Couriers");
        navBar.getChildren().addAll(shipmentsButton, parcelsButton, couriersButton);
        
        // Combine menu bar and nav bar
        BorderPane topPane = new BorderPane();
        topPane.setTop(menuBar);
        topPane.setCenter(navBar);
        root.setTop(topPane);

        // Placeholder awal: tampilkan halaman Shipments
        ShipmentController shipmentController = new ShipmentController();
        root.setCenter(shipmentController.getView());

        // Aksi klik pada tombol "Shipments"
        shipmentsButton.setOnAction(e -> {
            // ShipmentController shipmentController = new ShipmentController();
            root.setCenter(shipmentController.getView());
        });

        // Aksi klik pada tombol "Parcels"
        parcelsButton.setOnAction(e -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/parcel.fxml"));
                Parent parcelView = loader.load();
                parcelController = loader.getController();
                parcelView.getStylesheets().add(getClass().getResource("/css/parcel-table.css").toExternalForm());
                root.setCenter(parcelView);
            } catch (IOException ex) {
                System.err.println("Error loading parcel.fxml: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        // Aksi klik pada tombol "Couriers"
        couriersButton.setOnAction(e -> {
            try {
                Parent p = FXMLLoader.load(getClass().getResource("/fxml/couriermanagement.fxml"));
                root.setCenter(p);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // Buat dan tampilkan Scene
        Scene scene = new Scene(root, 1000, 600);
        primaryStage.setTitle("OWCA Logistics - Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private void loadPluginDialog() {
        // For demonstration, load the Analytics plugin JAR
        try {
            String currentDir = System.getProperty("user.dir");
            String testPath = currentDir.substring(0, currentDir.lastIndexOf(File.separator)) + File.separator + "app" + File.separator + "target" + File.separator + "courier-app-1.0-SNAPSHOT-analytics-plugin.jar";
            pluginManager.loadPlugin(testPath);

            // Update the plugins menu with loaded plugins
            updatePluginsMenu();
            
            System.out.println("Successfully loaded Analytics plugin!");
            
        } catch (Exception e) {
            System.err.println("Failed to load plugin: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void updatePluginsMenu() {
        MenuBar menuBar = (MenuBar) ((BorderPane) root.getTop()).getTop();
        Menu pluginMenu = menuBar.getMenus().get(0);
        
        // Clear existing plugin items (keep "Load Plugin..." item)
        if (pluginMenu.getItems().size() > 1) {
            pluginMenu.getItems().subList(1, pluginMenu.getItems().size()).clear();
        }
        
        // Add menu items for each loaded plugin
        for (IPlugin plugin : pluginManager.getAllPlugins()) {
            MenuItem pluginItem = new MenuItem(plugin.getName());
            pluginItem.setOnAction(e -> showPlugin(plugin));
            pluginMenu.getItems().add(pluginItem);
        }
    }
    
    private void showPlugin(IPlugin plugin) {
        if (plugin.hasUI()) {
            // Display the plugin's UI in the center pane
            root.setCenter(plugin.createUI(new HashMap<>()));
        } else {
            // Just execute the plugin and show a message
            plugin.execute();
            root.setCenter(new Label("Plugin '" + plugin.getName() + "' executed. Check console for output."));
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
