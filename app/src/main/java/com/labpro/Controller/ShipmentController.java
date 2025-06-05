package com.labpro.Controller;

import com.labpro.Admin.Admin;
import com.labpro.DataLoaderSaver.DataLoader;
import com.labpro.DataLoaderSaver.DataSaver;
import com.labpro.Logistic.DomesticShipment;
import com.labpro.Logistic.InternationalShipment;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.ShipmentLog;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ShipmentType;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tahap 3: Menambahkan fitur Create Shipment dengan form input.
 */
public class ShipmentController extends Application {

    private TableView<Shipment> tableView;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Daftar Pengiriman (Shipment) - Tahap 3");

        // ===== 1. Buat MenuBar =====
        MenuBar menuBar = new MenuBar();

        // dapetin shipment terakhir dari shipmentRepo untuk mengatur counter menjadi ID yang terakhir
        Shipment latestShipment = Admin.getInstance().getAllShipments().getLastEntity();
        if (latestShipment != null) latestShipment.setCounter(Admin.getInstance().getAllShipments().getLatestId());
        Button btnSettings = new Button("Settings");
        btnSettings.setOnAction(evt -> openSettingsForm(primaryStage));
        // =====<— INSERT SELESAI DI SINI —>=====

        // ===== 2. Buat Toolbar dengan tombol “Create Shipment” =====
        ToolBar toolBar = new ToolBar();
        Button btnCreate = new Button("Create Shipment");
        toolBar.getItems().add(btnCreate);

        btnCreate.setOnAction(evt -> openCreateForm(primaryStage));

        // ===== 3. Buat TableView (sama seperti tahap sebelumnya) =====
        tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Kolom ID
        TableColumn<Shipment, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        // Kolom Resi Number
        TableColumn<Shipment, String> colResi = new TableColumn<>("No Resi");
        colResi.setCellValueFactory(new PropertyValueFactory<>("resiNumber"));

        // Kolom Destination
        TableColumn<Shipment, String> colDestination = new TableColumn<>("Tujuan");
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destination"));

        // Kolom ShipmentType
        TableColumn<Shipment, ShipmentType> colType = new TableColumn<>("Tipe");
        colType.setCellValueFactory(new PropertyValueFactory<>("shipmentType"));

        // Kolom ShipmentStatus
        TableColumn<Shipment, ShipmentStatus> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("shipmentStatus"));

        // Kolom DateCreation
        TableColumn<Shipment, LocalDateTime> colDateCreation = new TableColumn<>("Tanggal Buat");
        colDateCreation.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));

        // Kolom DateUpdate
        TableColumn<Shipment, LocalDateTime> colDateUpdate = new TableColumn<>("Tanggal Update");
        colDateUpdate.setCellValueFactory(new PropertyValueFactory<>("dateUpdate"));

        // Kolom Sender Name
        TableColumn<Shipment, String> colSenderName = new TableColumn<>("Nama Pengirim");
        colSenderName.setCellValueFactory(new PropertyValueFactory<>("senderName"));

        // Kolom Sender Phone
        TableColumn<Shipment, String> colSenderPhone = new TableColumn<>("Telp Pengirim");
        colSenderPhone.setCellValueFactory(new PropertyValueFactory<>("senderPhone"));

        // Kolom Receiver Name
        TableColumn<Shipment, String> colReceiverName = new TableColumn<>("Nama Penerima");
        colReceiverName.setCellValueFactory(new PropertyValueFactory<>("receiverName"));

        // Kolom Receiver Phone
        TableColumn<Shipment, String> colReceiverPhone = new TableColumn<>("Telp Penerima");
        colReceiverPhone.setCellValueFactory(new PropertyValueFactory<>("receiverPhone"));

        // Tambahkan semua kolom
        tableView.getColumns().addAll(
                colId, colResi, colDestination, colType, colStatus,
                colDateCreation, colDateUpdate,
                colSenderName, colSenderPhone, colReceiverName, colReceiverPhone
        );

        // Set default sorting berdasarkan kolom ID
        tableView.getSortOrder().add(colId);
        colId.setSortType(TableColumn.SortType.ASCENDING);

        // row double-click event untuk membuka detail Shipment
        tableView.setRowFactory(tv -> {
            TableRow<Shipment> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Shipment selected = row.getItem();
                    openShipmentDetail(selected);
                }
            });
            return row;
        });
        // ===== 4. Susun Layout Utama: MenuBar + Settings sejajar di atas =====
        VBox vbox = new VBox();

        // --- Buat HBox untuk menampung menuBar di kiri dan btnSettings di kanan ---
        HBox topContainer = new HBox();
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topContainer.getChildren().addAll(menuBar, spacer, btnSettings);
        topContainer.setPadding(new Insets(0, 0, 5, 0)); // opsional: jarak bawah sedikit

        // --- Tambahkan ke vbox: topContainer, lalu toolBar dan tableView seperti biasa ---
        vbox.getChildren().addAll(topContainer, toolBar, tableView);
        VBox.setMargin(tableView, new Insets(10, 10, 10, 10));


        // Muat data awal (jika sudah ada di-memory dari Login)
        refreshTable();

        Scene scene = new Scene(vbox, 1000, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Membuka jendela form untuk membuat Shipment baru.
     */
    private void openCreateForm(Stage owner) {
        Stage formStage = new Stage();
        formStage.setTitle("Create New Shipment");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setHgap(10);
        grid.setVgap(10);

        // Label & TextField Destination
        Label lblDestination = new Label("Destination:");
        TextField tfDestination = new TextField();
        grid.add(lblDestination, 0, 0);
        grid.add(tfDestination, 1, 0);

        // Label & ComboBox ShipmentType
        Label lblType = new Label("Shipment Type:");
        ComboBox<ShipmentType> cbType = new ComboBox<>();
        cbType.getItems().addAll(ShipmentType.DOMESTIC, ShipmentType.INTERNATIONAL);
        cbType.setValue(ShipmentType.DOMESTIC);
        grid.add(lblType, 0, 1);
        grid.add(cbType, 1, 1);

        // Label & ComboBox ShipmentStatus
        Label lblStatus = new Label("Shipment Status:");
        ComboBox<ShipmentStatus> cbStatus = new ComboBox<>();
        cbStatus.getItems().addAll(
                ShipmentStatus.MENUNGGU_KONFIRMASI,
                ShipmentStatus.DIPROSES,
                ShipmentStatus.MENUNGGU_KURIR,
                ShipmentStatus.DIKIRIM,
                ShipmentStatus.TIBA_DI_TUJUAN,
                ShipmentStatus.GAGAL
        );
        cbStatus.setValue(ShipmentStatus.MENUNGGU_KONFIRMASI);
        grid.add(lblStatus, 0, 2);
        grid.add(cbStatus, 1, 2);

        // Label & TextField Sender Name
        Label lblSenderName = new Label("Sender Name:");
        TextField tfSenderName = new TextField();
        grid.add(lblSenderName, 0, 3);
        grid.add(tfSenderName, 1, 3);

        // Label & TextField Sender Phone
        Label lblSenderPhone = new Label("Sender Phone:");
        TextField tfSenderPhone = new TextField();
        grid.add(lblSenderPhone, 0, 4);
        grid.add(tfSenderPhone, 1, 4);

        // Label & TextField Receiver Name
        Label lblReceiverName = new Label("Receiver Name:");
        TextField tfReceiverName = new TextField();
        grid.add(lblReceiverName, 0, 5);
        grid.add(tfReceiverName, 1, 5);

        // Label & TextField Receiver Phone
        Label lblReceiverPhone = new Label("Receiver Phone:");
        TextField tfReceiverPhone = new TextField();
        grid.add(lblReceiverPhone, 0, 6);
        grid.add(tfReceiverPhone, 1, 6);

        // Declare tax code fields outside the if block using final arrays to allow modification in lambda
        final TextField[] tfTaxCode = {null};
        final TextField[] tfFilePath = {null};
        final Label[] lblTaxCode = {null};
        final Label[] lblFilePath = {null};

        // Add listener to cbType to dynamically add/remove international fields
        cbType.setOnAction(e -> {
            if (cbType.getValue() == ShipmentType.INTERNATIONAL) {
                if (lblTaxCode[0] == null) {
                    lblTaxCode[0] = new Label("Tax Code:");
                    tfTaxCode[0] = new TextField();
                    grid.add(lblTaxCode[0], 0, 7);
                    grid.add(tfTaxCode[0], 1, 7);

                    lblFilePath[0] = new Label("File Path for Tax Code:");
                    tfFilePath[0] = new TextField();
                    tfFilePath[0].setPromptText("e.g., /path/to/taxcode.txt");
                    grid.add(lblFilePath[0], 0, 8);
                    grid.add(tfFilePath[0], 1, 8);
                }
            } else {
                if (lblTaxCode[0] != null) {
                    grid.getChildren().removeAll(lblTaxCode[0], tfTaxCode[0], lblFilePath[0], tfFilePath[0]);
                    lblTaxCode[0] = null;
                    tfTaxCode[0] = null;
                    lblFilePath[0] = null;
                    tfFilePath[0] = null;
                }
            }
        });

        // Tombol Save & Cancel, di‐bungkus di HBox agar rata kanan
        Button btnSave = new Button("Save");
        Button btnCancel = new Button("Cancel");
        HBox hboxButtons = new HBox(10, btnSave, btnCancel);
        hboxButtons.setAlignment(Pos.CENTER_RIGHT);
        grid.add(hboxButtons, 1, 9);

        // EventHandler untuk Cancel
        btnCancel.setOnAction(evt -> formStage.close());

        // EventHandler untuk Save
        btnSave.setOnAction(evt -> {
            String destination = tfDestination.getText().trim();
            ShipmentType type = cbType.getValue();
            ShipmentStatus status = cbStatus.getValue();
            String senderName = tfSenderName.getText().trim();
            String senderPhone = tfSenderPhone.getText().trim();
            String receiverName = tfReceiverName.getText().trim();
            String receiverPhone = tfReceiverPhone.getText().trim();
            
            if (type == ShipmentType.INTERNATIONAL) {
                // Use the declared TextField references instead of grid.getChildren().get()
                if (tfTaxCode[0] != null) {
                    String taxCode = tfTaxCode[0].getText().trim();
                    if (taxCode.isEmpty()) {
                        Alert err = new Alert(Alert.AlertType.ERROR);
                        err.setTitle("Validation Error");
                        err.setHeaderText(null);
                        err.setContentText("Tax code wajib diisi untuk pengiriman internasional!");
                        err.showAndWait();
                        return;
                    }
                }
                
                if (tfFilePath[0] != null) {
                    String filePath = tfFilePath[0].getText().trim();
                    if (filePath.isEmpty()) {
                        Alert err = new Alert(Alert.AlertType.ERROR);
                        err.setTitle("Validation Error");
                        err.setHeaderText(null);
                        err.setContentText("File path untuk tax code wajib diisi untuk pengiriman internasional!");
                        err.showAndWait();
                        return;
                    }
                }
            }
            
            // Validasi sederhana: semuanya wajib diisi
            if (destination.isEmpty() ||
                senderName.isEmpty() ||
                senderPhone.isEmpty() ||
                receiverName.isEmpty() ||
                receiverPhone.isEmpty()) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Validation Error");
                err.setHeaderText(null);
                err.setContentText("Semua field wajib diisi!");
                err.showAndWait();
                return;
            }

            // Use createShipmentInternal instead:
            String taxCode = (tfTaxCode[0] != null) ? tfTaxCode[0].getText().trim() : "";
            String filePath = (tfFilePath[0] != null) ? tfFilePath[0].getText().trim() : "";
            createShipmentInternal(destination, type, status, senderName, senderPhone, receiverName, receiverPhone, taxCode, filePath);

            // Tutup form, lalu refresh tabel utama
            formStage.close();
            refreshTable();
        });

        Scene formScene = new Scene(grid, 400, 350);
        formStage.setScene(formScene);
        formStage.initOwner(owner);
        formStage.show();
    }

    /**
     * Merefresh isi TableView dari repository Admin (dipanggil setelah loadData atau create).
     */
    private void refreshTable() {
        Map<Integer, Shipment> allShipments = Admin.getInstance().getAllShipments().getAll();
        ObservableList<Shipment> dataList = FXCollections.observableArrayList(allShipments.values());
        tableView.setItems(dataList);
    }

    private void openSettingsForm(Stage owner) {
        Stage settingsStage = new Stage();
        settingsStage.setTitle("Settings");

        VBox v = new VBox(10);
        v.setPadding(new Insets(15));

        // Tombol Load Data (callback memanggil DataLoader.loadData + refreshTable)
        Button btnLoad = new Button("Load Data");
        btnLoad.setMaxWidth(Double.MAX_VALUE);
                btnLoad.setOnAction(evt -> {
            // Create a dialog with ComboBox for format selection
            Stage formatStage = new Stage();
            formatStage.setTitle("Select Data Format");
            formatStage.initOwner(settingsStage);
            
            VBox formatVBox = new VBox(10);
            formatVBox.setPadding(new Insets(15));
            formatVBox.setAlignment(Pos.CENTER);
            
            Label formatLabel = new Label("Select file format:");
            ComboBox<String> formatDropdown = new ComboBox<>();
            formatDropdown.getItems().addAll("XML", "JSON");
            formatDropdown.setValue("XML"); // Default ke XML
            formatDropdown.setMaxWidth(Double.MAX_VALUE);
            
            Button browseButton = new Button("Browse");
            browseButton.setMaxWidth(Double.MAX_VALUE);
            
            Button cancelButton = new Button("Cancel");
            cancelButton.setMaxWidth(Double.MAX_VALUE);
            
            browseButton.setOnAction(browseEvt -> {
                String selectedFormat = formatDropdown.getValue();
                DirectoryChooser dc = new DirectoryChooser();
                String currentDir = System.getProperty("user.dir");
                String testPath = currentDir.substring(0, currentDir.lastIndexOf(File.separator))
                        + File.separator + "app" + File.separator + "src" + File.separator
                        + "main" + File.separator + "resources" + File.separator + "data";
                File initialDirectory = new File(testPath);
                if (initialDirectory.exists()) {
                    dc.setInitialDirectory(initialDirectory);
                }
                
                if ("XML".equals(selectedFormat)) {
                    dc.setTitle("Pilih Folder XML (couriers.xml, parcels.xml, shipments.xml)");
                } else {
                    dc.setTitle("Pilih Folder JSON (couriers.json, parcels.json, shipments.json)");
                }
                
                File selectedFolder = dc.showDialog(formatStage);
                if (selectedFolder != null && selectedFolder.isDirectory()) {
                    boolean ok = DataLoader.loadData(selectedFolder.getAbsolutePath(), selectedFormat);
                    formatStage.close();
                    
                    if (ok) {
                        refreshTable();
                        Alert info = new Alert(Alert.AlertType.INFORMATION);
                        info.setTitle("Load Data");
                        info.setHeaderText(null);
                        info.setContentText("Data berhasil dimuat dari:\n" + selectedFolder.getAbsolutePath() + 
                                          "\nFormat: " + selectedFormat);
                        info.showAndWait();
                    } else {
                        Alert err = new Alert(Alert.AlertType.ERROR);
                        err.setTitle("Load Data Gagal");
                        err.setHeaderText(null);
                        err.setContentText("Gagal memuat data dari:\n" + selectedFolder.getAbsolutePath() + 
                                         "\nFormat: " + selectedFormat);
                        err.showAndWait();
                    }
                }
            });
            
            cancelButton.setOnAction(cancelEvt -> formatStage.close());
            
            formatVBox.getChildren().addAll(formatLabel, formatDropdown, browseButton, cancelButton);
            
            Scene formatScene = new Scene(formatVBox, 250, 200);
            formatStage.setScene(formatScene);
            formatStage.show();
        });
        Button saveButton = new Button("Save");
        saveButton.setMaxWidth(Double.MAX_VALUE);
        saveButton.setOnAction(evt -> {
            // Create a dialog for save options
            Stage saveStage = new Stage();
            saveStage.setTitle("Save Data");
            saveStage.initOwner(settingsStage);
            
            VBox saveVBox = new VBox(10);
            saveVBox.setPadding(new Insets(15));
            saveVBox.setAlignment(Pos.CENTER);
            
            // Folder name input
            Label folderLabel = new Label("Enter folder name:");
            TextField folderNameField = new TextField();
            folderNameField.setPromptText("e.g., backup_2025");
            folderNameField.setMaxWidth(Double.MAX_VALUE);
            
            // Format selection
            Label formatLabel = new Label("Select file format:");
            ComboBox<String> formatDropdown = new ComboBox<>();
            formatDropdown.getItems().addAll("XML", "JSON");
            formatDropdown.setValue("XML"); // Default to XML
            formatDropdown.setMaxWidth(Double.MAX_VALUE);
            
            // Buttons
            Button saveConfirmButton = new Button("Save");
            saveConfirmButton.setMaxWidth(Double.MAX_VALUE);
            
            Button cancelButton = new Button("Cancel");
            cancelButton.setMaxWidth(Double.MAX_VALUE);
            
            saveConfirmButton.setOnAction(saveEvt -> {
                String folderName = folderNameField.getText().trim();
                String selectedFormat = formatDropdown.getValue();
                
                // Validate folder name
                if (folderName.isEmpty()) {
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setTitle("Validation Error");
                    err.setHeaderText(null);
                    err.setContentText("Folder name cannot be empty!");
                    err.showAndWait();
                    return;
                }
                
                // Validate folder name characters
                if (!folderName.matches("[a-zA-Z0-9_-]+")) {
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setTitle("Validation Error");
                    err.setHeaderText(null);
                    err.setContentText("Folder name can only contain letters, numbers, underscore, and dash!");
                    err.showAndWait();
                    return;
                }
                
                // Construct the path dynamically (same as load button)
                String currentDir = System.getProperty("user.dir");
                String basePath = currentDir.substring(0, currentDir.lastIndexOf(File.separator))
                        + File.separator + "app" + File.separator + "src" + File.separator
                        + "main" + File.separator + "resources" + File.separator + "data";
                String fullFolderPath = basePath + File.separator + folderName;
                
                // Create directory if it doesn't exist
                File saveDirectory = new File(fullFolderPath);
                if (!saveDirectory.exists()) {
                    boolean created = saveDirectory.mkdirs();
                    if (!created) {
                        Alert err = new Alert(Alert.AlertType.ERROR);
                        err.setTitle("Directory Creation Error");
                        err.setHeaderText(null);
                        err.setContentText("Failed to create directory:\n" + fullFolderPath);
                        err.showAndWait();
                        return;
                    }
                }
                
                // Save data
                boolean saved = DataSaver.saveData(fullFolderPath, selectedFormat);
                saveStage.close();
                
                if (saved) {
                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                    info.setTitle("Save Data");
                    info.setHeaderText(null);
                    info.setContentText("Data berhasil disimpan ke:\n" + fullFolderPath + 
                                      "\nFormat: " + selectedFormat);
                    info.showAndWait();
                } else {
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setTitle("Save Data Gagal");
                    err.setHeaderText(null);
                    err.setContentText("Gagal menyimpan data ke:\n" + fullFolderPath + 
                                     "\nFormat: " + selectedFormat);
                    err.showAndWait();
                }
            });
            
            cancelButton.setOnAction(cancelEvt -> saveStage.close());
            
            saveVBox.getChildren().addAll(folderLabel, folderNameField, formatLabel, formatDropdown, 
                                        saveConfirmButton, cancelButton);
            
            Scene saveScene = new Scene(saveVBox, 300, 250);
            saveStage.setScene(saveScene);
            saveStage.show();
        });
        // Tombol Profile (mirip menu “Akun → Profile”)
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

        // Tombol Close
        Button btnClose = new Button("Close");
        btnClose.setMaxWidth(Double.MAX_VALUE);
        btnClose.setOnAction(evt -> settingsStage.close());

        v.getChildren().addAll(btnLoad, saveButton, btnProfile, btnClose);

        Scene s = new Scene(v, 300, 200);
        settingsStage.setScene(s);
        settingsStage.initOwner(owner);
        settingsStage.show();
    }
    private void createShipmentInternal(String destination, ShipmentType type, ShipmentStatus status, String senderName, String senderPhone, String receiverName, String receiverPhone, String taxCode, String filePath) {
        // Validasi input

        if (type == ShipmentType.INTERNATIONAL) {
            InternationalShipment s = new InternationalShipment(
                destination, status, senderName, senderPhone, receiverName, receiverPhone, null, null, taxCode, filePath
            );
            Admin.getInstance().addShipment(s);
            // promt id dari shipment yang baru dibuat
            System.out.println("Shipment created with ID: " + s.getId());
            return;
        } else if (type == ShipmentType.DOMESTIC) {
            DomesticShipment s = new DomesticShipment(
                destination, status, senderName, senderPhone, receiverName, receiverPhone, null, null
            );
            Admin.getInstance().addShipment(s);
            // promt id dari shipment yang baru dibuat
            System.out.println("Shipment created with ID: " + s.getId());
        }
    }

    private void openShipmentDetail(Shipment s) {
        Stage detailStage = new Stage();
        detailStage.setTitle("Detail Shipment - ID: " + s.getId());

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setHgap(10);
        grid.setVgap(10);

        // Baris 0: ID
        grid.add(new Label("ID:"), 0, 0);
        grid.add(new Label(String.valueOf(s.getId())), 1, 0);

        // Baris 1: No Resi
        grid.add(new Label("No Resi:"), 0, 1);
        grid.add(new Label(s.getResiNumber()), 1, 1);

        // Baris 2: Destination
        grid.add(new Label("Destination:"), 0, 2);
        grid.add(new Label(s.getDestination()), 1, 2);

        // Baris 3: ShipmentType
        grid.add(new Label("Tipe:"), 0, 3);
        grid.add(new Label(s.getShipmentType().toString()), 1, 3);

        // Baris 4: ShipmentStatus
        grid.add(new Label("Status:"), 0, 4);
        grid.add(new Label(s.getShipmentStatus().toString()), 1, 4);

        // Baris 5: Date Creation
        grid.add(new Label("Tanggal Buat:"), 0, 5);
        grid.add(new Label(s.getDateCreation().toString()), 1, 5);

        // Baris 6: Date Update
        grid.add(new Label("Tanggal Update:"), 0, 6);
        grid.add(new Label(s.getDateUpdate().toString()), 1, 6);

        // Baris 7: Sender Name
        grid.add(new Label("Sender Name:"), 0, 7);
        grid.add(new Label(s.getSenderName()), 1, 7);

        // Baris 8: Sender Phone
        grid.add(new Label("Sender Phone:"), 0, 8);
        grid.add(new Label(s.getSenderPhone()), 1, 8);

        // Baris 9: Receiver Name
        grid.add(new Label("Receiver Name:"), 0, 9);
        grid.add(new Label(s.getReceiverName()), 1, 9);

        // Baris10: Receiver Phone
        grid.add(new Label("Receiver Phone:"), 0, 10);
        grid.add(new Label(s.getReceiverPhone()), 1, 10);
        
        // Baris11: Tax Code (hanya untuk InternationalShipment)
        if (s instanceof InternationalShipment) {
            InternationalShipment intlShipment = (InternationalShipment) s;
            grid.add(new Label("Tax Code:"), 0, 11);
            grid.add(new Label(intlShipment.getTaxCode()), 1, 11);
            // baris 12: File Path
            grid.add(new Label("File Path:"), 0, 12);
            grid.add(new Label(intlShipment.getFilepath()), 1, 12);
        }

        // Label "Parcels:" di kolom 0, baris 12
        grid.add(new Label("Parcels:"), 0, 14);
        int rowIdx = 15;

        // Create TableView for Parcels
        TableView<Parcel> parcelTable = new TableView<>();
        parcelTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Parcel, Integer> parcelIdCol = new TableColumn<>("ID");
        parcelIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        parcelIdCol.setPrefWidth(80); // Set minimum width for ID
        
        TableColumn<Parcel, Double> parcelLengthCol = new TableColumn<>("Length (mm)");
        parcelLengthCol.setCellValueFactory(new PropertyValueFactory<>("length"));
        parcelLengthCol.setPrefWidth(120); // Set minimum width for length
        
        TableColumn<Parcel, Double> parcelWidthCol = new TableColumn<>("Width (mm)");
        parcelWidthCol.setCellValueFactory(new PropertyValueFactory<>("width"));
        parcelWidthCol.setPrefWidth(120); // Set minimum width for width
        
        TableColumn<Parcel, Double> parcelHeightCol = new TableColumn<>("Height (mm)");
        parcelHeightCol.setCellValueFactory(new PropertyValueFactory<>("height"));
        parcelHeightCol.setPrefWidth(120); // Set minimum width for height
        
        TableColumn<Parcel, Double> parcelWeightCol = new TableColumn<>("Weight (g)");
        parcelWeightCol.setCellValueFactory(new PropertyValueFactory<>("weight"));
        parcelWeightCol.setPrefWidth(120); // Set minimum width for weight
        
        TableColumn<Parcel, String> parcelItemTypeCol = new TableColumn<>("Item Type");
        parcelItemTypeCol.setCellValueFactory(new PropertyValueFactory<>("itemType"));
        parcelItemTypeCol.setPrefWidth(150); // Set minimum width for item type
        
        TableColumn<Parcel, String> parcelStatusCol = new TableColumn<>("Status");
        parcelStatusCol.setCellValueFactory(new PropertyValueFactory<>("parcelStatus"));
        parcelStatusCol.setPrefWidth(150); // Set minimum width for status
        
        parcelTable.getColumns().addAll(parcelIdCol, parcelLengthCol, parcelWidthCol, 
                           parcelHeightCol, parcelWeightCol, parcelItemTypeCol, parcelStatusCol);
        
        ObservableList<Parcel> parcelData = FXCollections.observableArrayList(s.getParcels());
        parcelTable.setItems(parcelData);
        
        // Wrap the parcel table with ScrollPane for both horizontal and vertical scrolling
        ScrollPane parcelScrollPane = new ScrollPane(parcelTable);
        parcelScrollPane.setFitToWidth(false);  // Allow horizontal scrolling
        parcelScrollPane.setFitToHeight(false); // Allow vertical scrolling
        parcelScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        parcelScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        parcelScrollPane.setPrefHeight(300);    // Increase height
        parcelScrollPane.setMinHeight(200);     // Set minimum height
        parcelScrollPane.setPrefWidth(650);     // Slightly increase width
        parcelScrollPane.setMinWidth(500);      // Set minimum width

        parcelScrollPane.setStyle("-fx-border-color: gray; -fx-border-width: 1;");

        grid.add(parcelScrollPane, 1, rowIdx++);
        
        // Label "Logs:" 
        grid.add(new Label("Logs:"), 0, rowIdx);
        rowIdx++;

        // Create TableView for Logs
        TableView<ShipmentLog> logTable = new TableView<>();
        logTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        TableColumn<ShipmentLog, LocalDateTime> logTimestampCol = new TableColumn<>("Timestamp");
        logTimestampCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        logTimestampCol.setPrefWidth(300); // Set minimum width for timestamp

        TableColumn<ShipmentLog, ShipmentStatus> logOldStatusCol = new TableColumn<>("Old Status");
        logOldStatusCol.setCellValueFactory(new PropertyValueFactory<>("oldShipmentStatus"));
        logOldStatusCol.setPrefWidth(180); // Set minimum width for old status

        TableColumn<ShipmentLog, ShipmentStatus> logNewStatusCol = new TableColumn<>("New Status");
        logNewStatusCol.setCellValueFactory(new PropertyValueFactory<>("newShipmentStatus"));
        logNewStatusCol.setPrefWidth(180); // Set minimum width for new status

        TableColumn<ShipmentLog, String> logMsgCol = new TableColumn<>("Message");
        logMsgCol.setCellValueFactory(new PropertyValueFactory<>("msg"));
        logMsgCol.setPrefWidth(1300);

        logTable.getColumns().addAll(logTimestampCol, logOldStatusCol, logNewStatusCol, logMsgCol);

        ObservableList<ShipmentLog> logData = FXCollections.observableArrayList(s.getLogs());
        logTable.setItems(logData);

        // Wrap the log table with ScrollPane for both horizontal and vertical scrolling
        ScrollPane logScrollPane = new ScrollPane(logTable);
        logScrollPane.setFitToWidth(false);  // Allow horizontal scrolling
        logScrollPane.setFitToHeight(false); // Allow vertical scrolling
        logScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        logScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        logScrollPane.setPrefHeight(300);    // Increase height
        logScrollPane.setMinHeight(200);     // Set minimum height
        logScrollPane.setPrefWidth(650);     // Slightly increase width
        logScrollPane.setMinWidth(500);      // Set minimum width

        logScrollPane.setStyle("-fx-border-color: gray; -fx-border-width: 1;");

        grid.add(logScrollPane, 1, rowIdx++);
        
        // Tombol Close di bawah
        Button btnClose = new Button("Close");
        btnClose.setOnAction(evt -> detailStage.close());
        HBox hbox = new HBox(btnClose);
        hbox.setAlignment(Pos.CENTER_RIGHT);
        grid.add(hbox, 1, rowIdx);

        // Wrap GridPane dengan ScrollPane
        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setPadding(new Insets(5));

        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);

        Scene scene = new Scene(scrollPane, 1000, 1000);
        detailStage.setScene(scene);
        detailStage.initOwner(tableView.getScene().getWindow());
        detailStage.show();
    }
}
