package com.labpro.Controller;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import com.labpro.Admin.Admin;
import com.labpro.DataLoaderSaver.DataLoader;
import com.labpro.DataLoaderSaver.DataSaver;
import com.labpro.Plugin.IPlugin;
import com.labpro.Plugin.PluginManager;

import com.labpro.util.Clock;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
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
    private Button settingsButton;
    // Tambahkan field untuk ShipmentController agar bisa di-refresh juga
    private ShipmentController shipmentController;
    private CourierManagementController courierController;

    private Thread clockThread;
    private boolean running = false;
    private Label clockLabel;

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
        navBar.getStyleClass().add("nav-bar");
        navBar.setPadding(new Insets(10)); // margin di dalam HBox = 10px

        Button shipmentsButton = new Button("Shipments");
        Button parcelsButton   = new Button("Parcels");
        Button couriersButton  = new Button("Couriers");
        settingsButton = new Button("Settings"); // Initialize the settings button

        shipmentsButton.getStyleClass().add("nav-button");
        parcelsButton.getStyleClass().add("nav-button");
        couriersButton.getStyleClass().add("nav-button");
        settingsButton.getStyleClass().add("nav-button");

        // Create spacer region to push clock to the right
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Clock label (will be positioned on the right)
        clockLabel = new Label("Time: 00:00:00");
        clockLabel.getStyleClass().add("clock-label");
        clockLabel.setPadding(new Insets(5, 0, 5, 15));

        // Add elements to navbar with spacer to push clock to right
        navBar.getChildren().addAll(shipmentsButton, parcelsButton, couriersButton, settingsButton, spacer, clockLabel);

        // Start the clock thread
        startClockThread();
        // Combine menu bar and nav bar
        BorderPane topPane = new BorderPane();
        topPane.setTop(menuBar);
        topPane.setCenter(navBar);
        root.setTop(topPane);

        // Placeholder awal: tampilkan halaman Shipments
        shipmentController = new ShipmentController();
        root.setCenter(shipmentController.getView());

        // Aksi klik pada tombol "Shipments"
        shipmentsButton.setOnAction(e -> {
            if (shipmentController == null) {
                shipmentController = new ShipmentController();
            }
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
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/couriermanagement.fxml"));
                Parent courierView = loader.load();
                courierController = loader.getController();
                root.setCenter(courierView);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // Set action for settings button
        settingsButton.setOnAction(e -> {
            Stage currentStage = (Stage) settingsButton.getScene().getWindow();
            openSettingsForm(currentStage);
        });

        // Buat dan tampilkan Scene
        Scene scene = new Scene(root, 1500, 900);
        scene.getStylesheets().add(getClass().getResource("/css/login.css").toExternalForm());
        primaryStage.setTitle("OWCA Logistics - Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Set close handler for proper shutdown
        primaryStage.setOnCloseRequest(e -> shutdown());

        updatePluginsMenu(); // Load existing plugins on startup
    }

    private void loadPluginDialog() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Plugin JAR");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JAR Files", "*.jar"));
            
            File selectedFile = fileChooser.showOpenDialog(null);
            
            if (selectedFile == null || !selectedFile.exists()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Invalid Plugin Path");
                alert.setHeaderText(null);
                alert.setContentText("Please select a valid plugin JAR file.");
                alert.showAndWait();
                return;
            }
            
            String pluginPath = selectedFile.getAbsolutePath();
            pluginManager.loadPlugin(pluginPath);

            updatePluginsMenu();

            System.out.println("Successfully loaded plugin from: " + pluginPath);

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

    private void openSettingsForm(Stage owner) {
        // 1. Buat jendela baru
        Stage settingsStage = new Stage();
        settingsStage.setTitle("Settings");

        // 2. Container utama
        VBox v = new VBox(10);
        v.setPadding(new Insets(15));

        // ===== Tombol Load Data =====
        Button btnLoad = new Button("Load Data");
        btnLoad.setMaxWidth(Double.MAX_VALUE);
        btnLoad.setOnAction(evt -> {
            // Dialog memilih format & folder
            Stage formatStage = new Stage();
            formatStage.setTitle("Select Data Format");
            formatStage.initOwner(settingsStage);

            VBox formatVBox = new VBox(10);
            formatVBox.setPadding(new Insets(15));
            formatVBox.setAlignment(Pos.CENTER);

            Label formatLabel = new Label("Select file format:");
            ComboBox<String> formatDropdown = new ComboBox<>();
            formatDropdown.getItems().addAll("XML", "JSON");
            // Set default ke ekstensi saat ini
            formatDropdown.setValue(Admin.getInstance().getCurrentExt());
            formatDropdown.setMaxWidth(Double.MAX_VALUE);

            Button browseButton = new Button("Browse");
            browseButton.setMaxWidth(Double.MAX_VALUE);
            Button cancelButton = new Button("Cancel");
            cancelButton.setMaxWidth(Double.MAX_VALUE);

            browseButton.setOnAction(browseEvt -> {
                String fmt = formatDropdown.getValue();
                DirectoryChooser dc = new DirectoryChooser();
                // Mulai dari path yang tersimpan
                File init = new File(Admin.getInstance().getCurrentPath());
                if (init.exists()) dc.setInitialDirectory(init);

                dc.setTitle(fmt.equals("XML")
                        ? "Pilih Folder XML (couriers.xml, parcels.xml, shipments.xml)"
                        : "Pilih Folder JSON (couriers.json, parcels.json, shipments.json)");

                File sel = dc.showDialog(formatStage);
                if (sel!=null && sel.isDirectory()) {
                    boolean ok = DataLoader.loadData(sel.getAbsolutePath(), fmt);
                    formatStage.close();
                    if (ok) {
                        // Refresh semua table setelah load data berhasil
                        refreshAllTables();

                        // Jika sedang menampilkan shipment, refresh view
                        if (root.getCenter() == shipmentController.getView()) {
                            root.setCenter(shipmentController.getView());
                        }

                        Alert info = new Alert(Alert.AlertType.INFORMATION);
                        info.setTitle("Load Data");
                        info.setHeaderText(null);
                        info.setContentText("Data berhasil dimuat dari:\n"
                                + sel.getAbsolutePath() + "\nFormat: " + fmt);
                        info.showAndWait();
                    } else {
                        Alert err = new Alert(Alert.AlertType.ERROR);
                        err.setTitle("Load Data Gagal");
                        err.setHeaderText(null);
                        err.setContentText("Gagal memuat data dari:\n"
                                + sel.getAbsolutePath() + "\nFormat: " + fmt);
                        err.showAndWait();
                    }
                }
            });
            cancelButton.setOnAction(e -> formatStage.close());

            formatVBox.getChildren().addAll(formatLabel, formatDropdown, browseButton, cancelButton);
            formatStage.setScene(new Scene(formatVBox, 250, 200));
            formatStage.show();
        });

        // ===== Tombol Save Data =====
        Button saveButton = new Button("Save");
        saveButton.setMaxWidth(Double.MAX_VALUE);
        saveButton.setOnAction(evt -> {
            Stage saveStage = new Stage();
            saveStage.setTitle("Save Data");
            saveStage.initOwner(settingsStage);

            VBox saveVBox = new VBox(10);
            saveVBox.setPadding(new Insets(15));
            saveVBox.setAlignment(Pos.CENTER);

            Label folderLabel = new Label("Enter folder name:");
            TextField folderField = new TextField();
            folderField.setPromptText("e.g. backup_2025");
            folderField.setMaxWidth(Double.MAX_VALUE);

            Label fmtLabel = new Label("Select file format:");
            ComboBox<String> fmtDropdown = new ComboBox<>();
            fmtDropdown.getItems().addAll("XML","JSON");
            fmtDropdown.setValue(Admin.getInstance().getCurrentExt());
            fmtDropdown.setMaxWidth(Double.MAX_VALUE);

            Button confirmSave = new Button("Save");
            confirmSave.setMaxWidth(Double.MAX_VALUE);
            Button cancelSave = new Button("Cancel");
            cancelSave.setMaxWidth(Double.MAX_VALUE);

            confirmSave.setOnAction(saveEvt -> {
                String folderName = folderField.getText().trim();
                String fmt = fmtDropdown.getValue();
                // Validasi
                if (folderName.isEmpty()) {
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setContentText("Folder name cannot be empty!");
                    err.showAndWait();
                    return;
                }
                if (!folderName.matches("[a-zA-Z0-9_-]+")) {
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setContentText("Folder name hanya boleh mengandung huruf, angka, underscore, dash!");
                    err.showAndWait();
                    return;
                }
                // Bangun path dan simpan
                String base = System.getProperty("user.dir");
                String dataDir = base.substring(0, base.lastIndexOf(File.separator))
                        + File.separator + "app" + File.separator + "src"
                        + File.separator + "main" + File.separator + "resources"
                        + File.separator + "data" + File.separator + fmt;
                String full = dataDir + File.separator + folderName;
                File dir = new File(full);
                if (!dir.exists() && !dir.mkdirs()) {
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setContentText("Gagal membuat direktori:\n" + full);
                    err.showAndWait();
                    return;
                }
                boolean saved = DataSaver.saveData(full, fmt);
                saveStage.close();
                Alert alert = new Alert(saved
                        ? Alert.AlertType.INFORMATION
                        : Alert.AlertType.ERROR);
                alert.setTitle(saved ? "Save Data" : "Save Data Gagal");
                alert.setContentText((saved ? "Data berhasil disimpan ke:\n" : "Gagal menyimpan data ke:\n")
                        + full + "\nFormat: " + fmt);
                alert.showAndWait();
            });
            cancelSave.setOnAction(e -> saveStage.close());

            saveVBox.getChildren().addAll(
                    folderLabel, folderField, fmtLabel, fmtDropdown, confirmSave, cancelSave
            );
            saveStage.setScene(new Scene(saveVBox, 300, 250));
            saveStage.show();
        });

        // ===== Tombol Profile =====
        Button btnProfile = new Button("Profile");
        btnProfile.setMaxWidth(Double.MAX_VALUE);
        btnProfile.setOnAction(evt -> {
            String username = Admin.getInstance().getAdminName();
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Profile Admin");
            info.setHeaderText("Informasi Admin Aktif");
            info.setContentText("Username: " + username + "\n(role: Admin)");
            info.showAndWait();
        });

        // ===== Tombol Logout =====
        Button btnLogout = new Button("Logout");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setOnAction(evt -> {
            // Tutup jendela Settings
            settingsStage.close();

            // Tutup jendela utama (owner)
            Stage mainStage = (Stage) owner;
            mainStage.close();

            // Kembali ke halaman login
            try {
                new LoginController().showRoleSelection(new Stage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        // ===== Tombol Close =====
        Button btnClose = new Button("Close");
        btnClose.setMaxWidth(Double.MAX_VALUE);
        btnClose.setOnAction(e -> settingsStage.close());

        // Tambahkan ke layout dan tampilkan
        v.getChildren().addAll(btnLoad, saveButton, btnProfile, btnLogout, btnClose);
        settingsStage.setScene(new Scene(v, 300, 250));
        settingsStage.initOwner(owner);
        settingsStage.show();
    }


    /**
     * Method untuk refresh table parcel jika parcelController sudah di-load
     */
    public void refreshParcelTable() {
        if (parcelController != null) {
            try {
                // Asumsi ParcelController memiliki method refreshTable()
                // Jika method ini tidak ada, Anda perlu menambahkannya di ParcelController
                parcelController.refreshTableData();
            } catch (Exception e) {
                System.err.println("Error refreshing parcel table: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Method untuk refresh table shipment jika shipmentController sudah di-load
     */
    public void refreshShipmentTable() {
        if (shipmentController != null) {
            try {
                // Menggunakan method refreshTable() yang sudah ada di ShipmentController
                shipmentController.refreshTable();
            } catch (Exception e) {
                System.err.println("Error refreshing shipment table: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    public void refreshCourierTable() {
        if (courierController != null) {
            try {
                // Menggunakan method loadMasterAndPaginate() yang sudah ada di CourierManagementController
                courierController.loadMasterAndPaginate();
            } catch (Exception e) {
                System.err.println("Error refreshing courier table: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Method untuk refresh semua table yang aktif
     */
    public void refreshAllTables() {
        refreshParcelTable();
        refreshShipmentTable();
        refreshCourierTable();
    }

    private void startClockThread() {
        running = true;
        clockThread = new Thread(() -> {
            try {
                while (running) {
                    // Update clock label on the JavaFX thread
                    Platform.runLater(() -> {
                        clockLabel.setText("Time: " + Clock.elapsedFormatted());
                    });

                    // Sleep for 1 second
                    Thread.sleep(1000);
                }
            } catch (InterruptedException e) {
                // Thread was interrupted, terminate gracefully
            }
        });

        // Set as daemon thread so it doesn't prevent JVM shutdown
        clockThread.setDaemon(true);
        clockThread.start();
    }

    public void shutdown() {
        running = false;
        if (clockThread != null) {
            clockThread.interrupt();
        }
        pluginManager.savePluginConfig(); // Save plugin config on shutdown
        System.out.println("Shutting down MainController and saving plugin configuration...");
    }

    public static void main(String[] args) {
        launch(args);
    }
}