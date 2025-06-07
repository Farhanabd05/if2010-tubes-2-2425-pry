package com.labpro.Controller;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.DataLoaderSaver.DataLoader;
import com.labpro.DataLoaderSaver.DataSaver;
import com.labpro.Logistic.DomesticShipment;
import com.labpro.Logistic.InternationalShipment;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.ShipmentLog;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ShipmentType;
import com.labpro.util.IconUtil;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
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
import java.util.Optional;

import com.labpro.Logistic.enums.ParcelStatus;
import java.util.stream.Collectors;

import javafx.util.Callback;

import java.util.HashMap;
import java.util.Map;

/**
 * Tahap 3: Menambahkan fitur Create Shipment dengan form input.
 */
public class ShipmentController extends Application {

    private TableView<Shipment> tableView;
    // Jumlah baris per halaman (bisa di-tweak sesuai kebutuhan, misal 10 baris)
    private static final int ROWS_PER_PAGE = 10;

    // Pagination control untuk tabel
    private Pagination pagination;
    private List<Shipment> searchResults = null;
    private TableColumn<Shipment, Void> colAssignCourier; // <<< Tambahan

    // Add this field to store the main view
    private VBox mainView;

    // Add this method to get the view for MainController
    public VBox getView() {
        if (mainView == null) {
            createView();
        }
        return mainView;
    }

    // Refactor the existing start method to use createView
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Daftar Pengiriman (Shipment) - Tahap 3");
        
        if (mainView == null) {
            createView();
        }

        Scene scene = new Scene(mainView, 1000, 900);
        // Load CSS for the scene
        try {
            String cssPath = getClass().getResource("/css/shipment-style.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("Could not load CSS file: " + e.getMessage());
        }
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Extract view creation logic to separate method
    private void createView() {
        // dapetin shipment terakhir dari shipmentRepo untuk mengatur counter menjadi ID yang terakhir
        Shipment latestShipment = Admin.getInstance().getAllShipments().getLastEntity();
        if (latestShipment != null) latestShipment.setCounter(Admin.getInstance().getAllShipments().getLatestId());
        
        // ===== Buat TableView (sama seperti tahap sebelumnya) =====
        tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setupShipmentColumns(tableView);
        
        // Container untuk Search
        HBox searchBox = new HBox(10);
        searchBox.setPadding(new Insets(5, 10, 5, 10));
        searchBox.getStyleClass().add("search-container"); // Add CSS class

        Label lblSearch = new Label("Search:");
        TextField tfSearch = new TextField();
        tfSearch.setPromptText("ID / Resi / Tujuan");

        Label lblTypeFilter = new Label("Type:");
        ComboBox<String> cbTypeFilter = new ComboBox<>();
        cbTypeFilter.getItems().addAll("ALL", "DOMESTIC", "INTERNATIONAL");
        cbTypeFilter.setValue("ALL");
        
        Label lblStatusFilter = new Label("Status:");
        ComboBox<String> cbStatusFilter = new ComboBox<>();
        cbStatusFilter.getItems().add("ALL");
        for (ShipmentStatus st : ShipmentStatus.values()) {
            cbStatusFilter.getItems().add(st.toString());
        }
        cbStatusFilter.setValue("ALL");
        
        Button btnSearch = new Button("Search");
        btnSearch.setDefaultButton(true);
        searchBox.getChildren().addAll(
            lblSearch, tfSearch,
            lblTypeFilter, cbTypeFilter,
            lblStatusFilter, cbStatusFilter,
            btnSearch
        );

        // Jika tfSearch dikosongkan, otomatis tampilkan semua Shipment
        tfSearch.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) {
                refreshTable(); // Kembali ke mode normal pagination
            }
        });

        btnSearch.setOnAction(evt -> {
            // Ambil nilai filter
            String query = tfSearch.getText().trim();
            String typeFilter = cbTypeFilter.getValue();
            String statusFilter = cbStatusFilter.getValue();
            
            // Siapkan criteria Map
            Map<String, String> criteria = new HashMap<>();
            criteria.put("query", query.isEmpty() ? "" : query);
            criteria.put("type", typeFilter);
            criteria.put("status", statusFilter);

            // Panggil search di repository
            List<Shipment> result = Admin.getInstance()
                                        .getAllShipments()
                                        .search(criteria);

            // Update pagination dengan hasil search
            updatePaginationWithSearchResults(result);
        });
                
        // ===== 2. Buat Toolbar dengan tombol "Create Shipment" =====
        ToolBar toolBar = new ToolBar();
        Button btnCreate = new Button("Create Shipment");
        toolBar.getItems().add(btnCreate);

        btnCreate.setOnAction(evt -> {
            // Get the current stage from the button
            Stage currentStage = (Stage) btnCreate.getScene().getWindow();
            openCreateForm(currentStage);
        });
        
        // Inisialisasi Pagination
        pagination = new Pagination(1, 0);
        pagination.setPageFactory(this::createPage);
        pagination.getStyleClass().add("pagination-control");
        // ===== 4. Susun Layout Utama: MenuBar + Settings sejajar di atas =====
        mainView = new VBox();
        mainView.getStyleClass().add("main-container"); // Add CSS class
        // Setelah penambahan pagination:
        mainView.getChildren().addAll(toolBar, searchBox, pagination);
        VBox.setMargin(pagination, new Insets(10, 10, 10, 10));

        // Load CSS file
        try {
            String cssPath = getClass().getResource("/css/shipment-style.css").toExternalForm();
            mainView.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("Could not load CSS file: " + e.getMessage());
        }
        // Muat data awal (jika sudah ada di-memory dari Login)
        refreshTable();
    }

    /**
     * Membuka jendela form untuk membuat Shipment baru.
     */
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
        grid.getStyleClass().add("form-container"); // Add CSS class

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

        // Label & TextField Sender Name
        Label lblSenderName = new Label("Sender Name:");
        TextField tfSenderName = new TextField();
        grid.add(lblSenderName, 0, 2);
        grid.add(tfSenderName, 1, 2);

        // Label & TextField Sender Phone
        Label lblSenderPhone = new Label("Sender Phone:");
        TextField tfSenderPhone = new TextField();
        grid.add(lblSenderPhone, 0, 3);
        grid.add(tfSenderPhone, 1, 3);

        // Label & TextField Receiver Name
        Label lblReceiverName = new Label("Receiver Name:");
        TextField tfReceiverName = new TextField();
        grid.add(lblReceiverName, 0, 4);
        grid.add(tfReceiverName, 1, 4);

        // Label & TextField Receiver Phone
        Label lblReceiverPhone = new Label("Receiver Phone:");
        TextField tfReceiverPhone = new TextField();
        grid.add(lblReceiverPhone, 0, 5);
        grid.add(tfReceiverPhone, 1, 5);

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
                    grid.add(lblTaxCode[0], 0, 6);
                    grid.add(tfTaxCode[0], 1, 6);

                    lblFilePath[0] = new Label("File Path for Tax Code:");
                    tfFilePath[0] = new TextField();
                    tfFilePath[0].setPromptText("e.g., /path/to/taxcode.txt");
                    grid.add(lblFilePath[0], 0, 7);
                    grid.add(tfFilePath[0], 1, 7);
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
        // =====<— INSERT DI SINI: Two‐ListView untuk Parcels —>=====
        Label lblAvailable = new Label("Available Parcels:");
        ListView<Parcel> lvAvailable = new ListView<>();
        lvAvailable.setPrefSize(200, 150);
        
        // Custom cell factory untuk menampilkan parcel dengan format yang lebih bersih
        lvAvailable.setCellFactory(param -> new ListCell<Parcel>() {
            @Override
            protected void updateItem(Parcel parcel, boolean empty) {
                super.updateItem(parcel, empty);
                if (empty || parcel == null) {
                    setText(null);
                } else {
                    // Format yang lebih bersih: ID - ItemType (Dimensions) - Weight
                    String text = String.format("ID: %d - %s\n%.0f×%.0f×%.0fmm - %.0fg",
                        parcel.getId(),
                        parcel.getItemType(),
                        parcel.getLength(),
                        parcel.getWidth(), 
                        parcel.getHeight(),
                        parcel.getWeight()
                    );
                    setText(text);
                }
            }
        });

        // Muat semua parcel dari repo ke ListView available
        lvAvailable.getItems().setAll(
            Admin.getInstance().getAllParcels()
                .getAll()
                .values()
                .stream()
                .filter(p -> p.getParcelStatus() == ParcelStatus.UNREGISTERED)
                .collect(Collectors.toList())
        );

        Label lblSelected = new Label("Selected Parcels:");
        ListView<Parcel> lvSelected = new ListView<>();
        lvSelected.setPrefSize(200, 150);
        
        // Apply same cell factory to selected parcels ListView
        lvSelected.setCellFactory(param -> new ListCell<Parcel>() {
            @Override
            protected void updateItem(Parcel parcel, boolean empty) {
                super.updateItem(parcel, empty);
                if (empty || parcel == null) {
                    setText(null);
                } else {
                    String text = String.format("ID: %d - %s\n%.0f×%.0f×%.0fmm - %.0fg",
                        parcel.getId(),
                        parcel.getItemType(),
                        parcel.getLength(),
                        parcel.getWidth(), 
                        parcel.getHeight(),
                        parcel.getWeight()
                    );
                    setText(text);
                }
            }
        });

        // Tombol untuk memindah dari available → selected
        Button btnAdd = new Button("»");
        btnAdd.setOnAction(evt -> {
            Parcel p = lvAvailable.getSelectionModel().getSelectedItem();
            if (p != null && !lvSelected.getItems().contains(p)) {
                lvSelected.getItems().add(p);
                lvAvailable.getItems().remove(p);
            }
        });

        // Tombol untuk memindah dari selected → available
        Button btnRemove = new Button("«");
        btnRemove.setOnAction(evt -> {
            Parcel p = lvSelected.getSelectionModel().getSelectedItem();
            if (p != null) {
                lvSelected.getItems().remove(p);
                lvAvailable.getItems().add(p);
            }
        });

        // HBox di antara dua ListView untuk tombol Add/Remove
        VBox vboxButtons = new VBox(5, btnAdd, btnRemove);
        vboxButtons.setAlignment(Pos.CENTER);

        // Gunakan SplitPane agar tata letak lebih rapi
        HBox parcelContainer = new HBox(10,
            new VBox(lblAvailable, lvAvailable),
            vboxButtons,
            new VBox(lblSelected, lvSelected)
        );
        grid.add(parcelContainer, 0, 8, 2, 1);

        final ListView<Parcel> finalLvSelected = lvSelected;
        // =====<— INSERT SELESAI DI SINI —>=====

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
            ShipmentStatus status = ShipmentStatus.MENUNGGU_KONFIRMASI; // Set default status
            String senderName = tfSenderName.getText().trim();
            String senderPhone = tfSenderPhone.getText().trim();
            String receiverName = tfReceiverName.getText().trim();
            String receiverPhone = tfReceiverPhone.getText().trim();
            // Validasi nomor telepon sebelum membuat shipment
            if (!senderPhone.matches("\\d{10,15}")) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Validation Error");
                err.setHeaderText(null);
                err.setContentText("Nomor telepon pengirim harus berupa angka dengan panjang 10-15 karakter!");
                err.showAndWait();
                return;
            }
            
            if (!receiverPhone.matches("\\d{10,15}")) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Validation Error");
                err.setHeaderText(null);
                err.setContentText("Nomor telepon penerima harus berupa angka dengan panjang 10-15 karakter!");
                err.showAndWait();
                return;
            }
            
            // Validasi nama
            if (senderName.length() < 3) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Validation Error");
                err.setHeaderText(null);
                err.setContentText("Nama pengirim harus memiliki minimal 3 karakter!");
                err.showAndWait();
                return;
            }
            
            if (receiverName.length() < 3) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Validation Error");
                err.setHeaderText(null);
                err.setContentText("Nama penerima harus memiliki minimal 3 karakter!");
                err.showAndWait();
                return;
            }
    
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
               // Buat shipment baru (tanpa parcel terlebih dahulu)
            String taxCode = (tfTaxCode[0] != null) ? tfTaxCode[0].getText().trim() : "";
            String filePath = (tfFilePath[0] != null) ? tfFilePath[0].getText().trim() : "";
            Shipment newShipment;
            if (type == ShipmentType.INTERNATIONAL) {
                newShipment = new InternationalShipment(
                    destination, status, senderName, senderPhone, receiverName, receiverPhone,
                    new ArrayList<>(), new ArrayList<>(), taxCode, filePath
                );
            } else {
                newShipment = new DomesticShipment(
                    destination, status, senderName, senderPhone, receiverName, receiverPhone,
                    new ArrayList<>(), new ArrayList<>()
                );
            }
            Admin.getInstance().addShipment(newShipment);

            // Tambahkan semua parcel yang ada di lvSelected ke newShipment
            for (Parcel p : finalLvSelected.getItems()) {
                newShipment.addParcel(p);  // method addParcel akan set status parcel ke REGISTERED :contentReference[oaicite:1]{index=1}
            }

            // Simpan data ke file setelah form ditutup
            Admin admin = Admin.getInstance();
            DataSaver.saveData(admin.getCurrentPath(), admin.getCurrentExt());
            // Tutup form, lalu refresh tabel utama
            formStage.close();
            refreshTable();

        });

        Scene formScene = new Scene(grid, 700, 700);
        // Load CSS for form scene
        try {
            String cssPath = getClass().getResource("/css/shipment-style.css").toExternalForm();
            formScene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("Could not load CSS file: " + e.getMessage());
        }
        formStage.setScene(formScene);
        formStage.initOwner(owner);
        formStage.show();
    }

    /**
     * Merefresh isi TableView dari repository Admin (dipanggil setelah loadData atau create).
     */
    public void refreshTable() {
        // Reset search results agar kembali ke mode normal
        searchResults = null;
        // Ambil semua Shipment dari Admin repo
        List<Shipment> all = new ArrayList<>(Admin.getInstance().getAllShipments().getAll().values());
        int totalItems = all.size();

        // Hitung jumlah halaman (dibulatkan ke atas)
        int pageCount = (int) Math.ceil((double) totalItems / ROWS_PER_PAGE);
        pageCount = pageCount == 0 ? 1 : pageCount; // minimal 1 halaman meski kosong

        // Set jumlah halaman ke pagination
        pagination.setPageCount(pageCount);

        // Jika halaman yang aktif lebih besar dari total halaman, set index kembali ke 0
        if (pagination.getCurrentPageIndex() >= pageCount) {
            pagination.setCurrentPageIndex(0);
        }else{
            // Jika masih dalam range, tetap gunakan halaman yang aktif
            pagination.setCurrentPageIndex(pagination.getCurrentPageIndex());
        }

        // Panggil ulang pageFactory agar halaman saat ini ter-refresh
        pagination.setPageFactory(this::createPage);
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
        // Fix: Gunakan pagination scene sebagai owner, bukan tableView
        if (pagination.getScene() != null && pagination.getScene().getWindow() != null) {
            detailStage.initOwner(pagination.getScene().getWindow());
        }
        detailStage.show();
    }
        /**
     * Membuka form Edit untuk Shipment s.
     * Mirip dengan openCreateForm, tetapi field‐field diisi dulu dari entitas s,
     * lalu saat Save, cukup update objek s (tanpa menambah baru).
     */
    private void openEditForm(Shipment s) {
        if (s == null) return;

        Stage formStage = new Stage();
        formStage.setTitle("Edit Shipment - ID: " + s.getId());

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setHgap(10);
        grid.setVgap(10);
        grid.getStyleClass().add("form-container"); // Add CSS class

        // Label & TextField Destination
        Label lblDestination = new Label("Destination:");
        TextField tfDestination = new TextField();
        grid.add(lblDestination, 0, 0);
        grid.add(tfDestination, 1, 0);

        // Label & ComboBox ShipmentStatus (pindah ke row 1)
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
        grid.add(lblStatus, 0, 1);
        grid.add(cbStatus, 1, 1);

        // Label & TextField Sender Name (row 2)
        Label lblSenderName = new Label("Sender Name:");
        TextField tfSenderName = new TextField();
        grid.add(lblSenderName, 0, 2);
        grid.add(tfSenderName, 1, 2);

        // Label & TextField Sender Phone (row 3)
        Label lblSenderPhone = new Label("Sender Phone:");
        TextField tfSenderPhone = new TextField();
        grid.add(lblSenderPhone, 0, 3);
        grid.add(tfSenderPhone, 1, 3);

        // Label & TextField Receiver Name (row 4)
        Label lblReceiverName = new Label("Receiver Name:");
        TextField tfReceiverName = new TextField();
        grid.add(lblReceiverName, 0, 4);
        grid.add(tfReceiverName, 1, 4);

        // Label & TextField Receiver Phone (row 5)
        Label lblReceiverPhone = new Label("Receiver Phone:");
        TextField tfReceiverPhone = new TextField();
        grid.add(lblReceiverPhone, 0, 5);
        grid.add(tfReceiverPhone, 1, 5);
        Label lblTaxCode = new Label("Tax Code:");
        TextField tfTaxCode = new TextField();

        Label lblFilePath = new Label("File Path:");
        TextField tfFilePath = new TextField();
        tfFilePath.setPromptText("e.g., /path/to/taxcode.txt");
        
        // =====<— INSERT SELESAI DI SINI —>=====
        // Tampilkan field Tax Code dan File Path hanya jika shipment adalah International
        if (s instanceof InternationalShipment) {
            grid.add(lblTaxCode, 0, 6);
            grid.add(tfTaxCode, 1, 6);
            grid.add(lblFilePath, 0, 7);
            grid.add(tfFilePath, 1, 7);
        }
        // ListView untuk menampilkan daftar Parcel yang terkait dengan Shipment ini
        // =====<— INSERT DI SINI: Two‐ListView untuk edit parcel —>=====
        Label lblAvailable = new Label("Available Parcels:");
        ListView<Parcel> lvAvailable = new ListView<>();
        lvAvailable.setPrefSize(200, 150);
        
        // Custom cell factory untuk menampilkan parcel dengan format yang lebih bersih
        lvAvailable.setCellFactory(param -> new ListCell<Parcel>() {
            @Override
            protected void updateItem(Parcel parcel, boolean empty) {
                super.updateItem(parcel, empty);
                if (empty || parcel == null) {
                    setText(null);
                } else {
                    // Format yang lebih bersih: ID - ItemType (Dimensions) - Weight
                    String text = String.format("ID: %d - %s\n%.0f×%.0f×%.0fmm - %.0fg",
                        parcel.getId(),
                        parcel.getItemType(),
                        parcel.getLength(),
                        parcel.getWidth(), 
                        parcel.getHeight(),
                        parcel.getWeight()
                    );
                    setText(text);
                }
            }
        });

        // ambil semua parcel repo, lalu hapus yang sudah ada di shipment
        lvAvailable.getItems().setAll(
        Admin.getInstance().getAllParcels()
            .getAll()
            .values()
            .stream()
            .filter(p -> p.getParcelStatus() == ParcelStatus.UNREGISTERED)
            .collect(Collectors.toList())
        );

        // lvAvailable.getItems().removeAll(s.getParcels());

        Label lblSelected = new Label("Selected Parcels:");
        ListView<Parcel> lvSelected = new ListView<>();
        lvSelected.setPrefSize(200, 150);
        
        // Apply same cell factory to selected parcels ListView
        lvSelected.setCellFactory(param -> new ListCell<Parcel>() {
            @Override
            protected void updateItem(Parcel parcel, boolean empty) {
                super.updateItem(parcel, empty);
                if (empty || parcel == null) {
                    setText(null);
                } else {
                    String text = String.format("ID: %d - %s\n%.0f×%.0f×%.0fmm - %.0fg",
                        parcel.getId(),
                        parcel.getItemType(),
                        parcel.getLength(),
                        parcel.getWidth(), 
                        parcel.getHeight(),
                        parcel.getWeight()
                    );
                    setText(text);
                }
            }
        });

        lvSelected.getItems().setAll(s.getParcels()); // parcel yang sudah terkait

        Button btnAddP = new Button("»");
        btnAddP.setOnAction(evt -> {
            Parcel p = lvAvailable.getSelectionModel().getSelectedItem();
            if (p != null && !lvSelected.getItems().contains(p)) {
                lvSelected.getItems().add(p);
                lvAvailable.getItems().remove(p);
            }
        });

        Button btnRemoveP = new Button("«");
        btnRemoveP.setOnAction(evt -> {
            Parcel p = lvSelected.getSelectionModel().getSelectedItem();
            if (p != null) {
                lvSelected.getItems().remove(p);
                lvAvailable.getItems().add(p);
            }
        });

        VBox vboxBtns = new VBox(5, btnAddP, btnRemoveP);
        vboxBtns.setAlignment(Pos.CENTER);

        HBox parcelBox = new HBox(10,
            new VBox(lblAvailable, lvAvailable),
            vboxBtns,
            new VBox(lblSelected, lvSelected)
        );
        grid.add(parcelBox, 0, 8, 2, 1); // Ubah dari row 9 ke row 8

        final ListView<Parcel> finalLvSelEdit = lvSelected;


        // Isi field‐field dari entitas s
        populateInputFromEntity(s, tfDestination, cbStatus, tfSenderName, tfSenderPhone, tfReceiverName, tfReceiverPhone);

        if (s instanceof InternationalShipment) {
            InternationalShipment is = (InternationalShipment) s;
            // Pertama, pastikan field terkait sudah muncul (paksa tampil jika cbType belum men-trigger listener)
            if (!grid.getChildren().contains(lblTaxCode)) {
                grid.add(lblTaxCode, 0, 7);
                grid.add(tfTaxCode, 1, 7);
                grid.add(lblFilePath, 0, 8);
                grid.add(tfFilePath, 1, 8);
            }
            tfTaxCode.setText(is.getTaxCode());
            tfFilePath.setText(is.getFilepath());
        }
        // Tombol Save & Cancel
        Button btnSave = new Button("Save");
        Button btnCancel = new Button("Cancel");
        HBox hboxButtons = new HBox(10, btnSave, btnCancel);
        hboxButtons.setAlignment(Pos.CENTER_RIGHT);
        grid.add(hboxButtons, 1, 9); // Ubah dari row 10 ke row 9

        // EventHandler Cancel
        btnCancel.setOnAction(evt -> formStage.close());
    
        // EventHandler Save: update entitas s dan refreshTable()
        btnSave.setOnAction(evt -> {
            s.setDestination(tfDestination.getText().trim());
            s.setShipmentStatus(cbStatus.getValue());
            String senderName = tfSenderName.getText().trim();
            String senderPhone = tfSenderPhone.getText().trim();
            String receiverName = tfReceiverName.getText().trim();
            String receiverPhone = tfReceiverPhone.getText().trim();
            
            // Validasi nomor telepon
            if (!senderPhone.matches("\\d{10,15}")) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Validation Error");
                err.setHeaderText(null);
                err.setContentText("Nomor telepon pengirim harus berupa angka dengan panjang 10-15 karakter!");
                err.showAndWait();
                return;
            }
            
            if (!receiverPhone.matches("\\d{10,15}")) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Validation Error");
                err.setHeaderText(null);
                err.setContentText("Nomor telepon penerima harus berupa angka dengan panjang 10-15 karakter!");
                err.showAndWait();
                return;
            }
            
            // Validasi nama
            if (senderName.length() < 3) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Validation Error");
                err.setHeaderText(null);
                err.setContentText("Nama pengirim harus memiliki minimal 3 karakter!");
                err.showAndWait();
                return;
            }
            
            if (receiverName.length() < 3) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Validation Error");
                err.setHeaderText(null);
                err.setContentText("Nama penerima harus memiliki minimal 3 karakter!");
                err.showAndWait();
                return;
            }
            
            s.setSenderName(senderName);
            s.setSenderPhone(senderPhone);
            s.setReceiverName(receiverName);
            s.setReceiverPhone(receiverPhone);
            // =====<— INSERT MULAI DI SINI: Simpan taxCode & filePath —>=====
            if (s instanceof InternationalShipment) {
                InternationalShipment is = (InternationalShipment) s;
                // Update taxCode & filePath
                is.setTaxCode(tfTaxCode.getText().trim());
                is.setFilepath(tfFilePath.getText().trim());
            }
            // =====<— INSERT SELESAI DI SINI —>=====

            // Hapus semua parcel lama dari shipment
            List<Parcel> toRemove = new ArrayList<>(s.getParcels());
            for (Parcel p : toRemove) {
                s.removeParcel(p);  // method removeParcel juga akan set status Parcel kembali ke UNREGISTERED :contentReference[oaicite:4]{index=4}
            }

            // Tambahkan ulang parcel yang dipilih di edit form
            for (Parcel p : finalLvSelEdit.getItems()) {
                s.addParcel(p);    // method addParcel akan set ParcelStatus ke REGISTERED :contentReference[oaicite:5]{index=5}
            }

            // Jika ada adapter XML, panggil simpan semula: AdapterToXMLShipment.saveAll(...)
            Admin.getInstance().updateShipment(s);
            // Simpan data ke file setelah form ditutup
            Admin admin = Admin.getInstance();
            DataSaver.saveData(admin.getCurrentPath(), admin.getCurrentExt());
            tableView.refresh();
            formStage.close();
            refreshTable();
        });

        Scene formScene = new Scene(grid, 700, 700);
        // Load CSS for form scene
        try {
            String cssPath = getClass().getResource("/css/shipment-style.css").toExternalForm();
            formScene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("Could not load CSS file: " + e.getMessage());
        }
        formStage.setScene(formScene);
        // Fix: Gunakan pagination scene sebagai owner, bukan tableView
        if (pagination.getScene() != null && pagination.getScene().getWindow() != null) {
            formStage.initOwner(pagination.getScene().getWindow());
        }
        formStage.show();
    }

    private void populateInputFromEntity(
        Shipment s,
        TextField tfDestination,
        ComboBox<ShipmentStatus> cbStatus,
        TextField tfSenderName,
        TextField tfSenderPhone,
        TextField tfReceiverName,
        TextField tfReceiverPhone
    ) {
        if (s == null) return;
        tfDestination.setText(s.getDestination());
        cbStatus.setValue(s.getShipmentStatus());
        tfSenderName.setText(s.getSenderName());
        tfSenderPhone.setText(s.getSenderPhone());
        tfReceiverName.setText(s.getReceiverName());
        tfReceiverPhone.setText(s.getReceiverPhone());
    }
    /**
     * Method ini dipanggil oleh Pagination untuk setiap halaman yang diminta.
     * @param pageIndex indeks halaman (0-based)
     * @return Node yang akan ditampilkan (TableView yang sudah diisi sesuai sublist)
     */
/**
 * Method ini dipanggil oleh Pagination untuk setiap halaman yang diminta.
 * Sekarang setiap kali dipanggil, kita buat TableView<Shipment> baru,
 * lengkap dengan kolom-kolomnya, dan lalu set data untuk halaman ini.
 */
private Node createPage(int pageIndex) {
    // 1. Ambil semua Shipment dari Admin repository & sort by ID
    List<Shipment> all;
    if (searchResults != null) {
        all = new ArrayList<>(searchResults);
    } else {
        all = new ArrayList<>(Admin.getInstance().getAllShipments().getAll().values());
        all.sort((s1, s2) -> Integer.compare(s1.getId(), s2.getId()));
    }
    int totalItems = all.size();

    // 2. Hitung indeks mulai dan akhir untuk subList pada halaman ini
    int fromIndex = pageIndex * ROWS_PER_PAGE;
    int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, totalItems);

    // 3. Jika fromIndex di luar jangkauan, kembalikan TableView kosong
    if (fromIndex >= totalItems) {
        TableView<Shipment> emptyTable = new TableView<>();
        setupShipmentColumns(emptyTable);
        emptyTable.setItems(FXCollections.observableArrayList());
        return emptyTable;
    }

    // 4. Buat TableView baru untuk halaman ini
    TableView<Shipment> pageTable = new TableView<>();
    pageTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    setupShipmentColumns(pageTable); // pindahkan definisi kolom ke method terpisah

    // 5. Ambil subList dan assign ke pageTable
    List<Shipment> subList = all.subList(fromIndex, toIndex);
    ObservableList<Shipment> pageData = FXCollections.observableArrayList(subList);
    pageTable.setItems(pageData);

    // 6. Kembalikan pageTable sebagai Node untuk Pagination
    return pageTable;
}

    /**
    /**
     * Helper untuk men-setup kolom-kolom Shipment (ID, Resi, Destination, Type, dll.).
     * Pindahkan semua definisi kolom dari kode lama di start() ke sini,
     * agar bisa dipakai ulang setiap kali kita buat TableView baru.
     */
    private void setupShipmentColumns(TableView<Shipment> table) {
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

        // Kolom Courier Name
        TableColumn<Shipment, String> colCourierName = new TableColumn<>("Kurir");
        colCourierName.setCellValueFactory(cellData -> {
            Shipment shipment = cellData.getValue();
            if (shipment.getCourier() != null) {
                return new javafx.beans.property.SimpleStringProperty(shipment.getCourier().getName());
            } else {
                return new javafx.beans.property.SimpleStringProperty("Belum Ditugaskan");
            }
        });

        // Kolom Assign Courier
        TableColumn<Shipment, Void> colAssignCourier = new TableColumn<>("Assign Courier");
        
        Callback<TableColumn<Shipment, Void>, TableCell<Shipment, Void>> cellFactory = 
            new Callback<>() {
                @Override
                public TableCell<Shipment, Void> call(final TableColumn<Shipment, Void> param) {
                    return new TableCell<>() {
                        private final Button btnAssign = new Button("Assign Courier");

                        {
                            // style (opsional) agar tombol terlihat konsisten:
                            btnAssign.getStyleClass().add("btn-assign"); 
                            btnAssign.setOnAction(event -> {
                                Shipment data = getTableView().getItems().get(getIndex());
                                // Panggil method assignCourierToShipment dari controller
                                try {
                                    assignCourierToShipment(data);
                                } catch (IllegalArgumentException ex) {
                                    // Contoh: show alert sederhana kalau status bukan MENUNGGU_KONFIRMASI
                                    System.err.println(ex.getMessage());
                                }
                            });
                        }

                        @Override
                        protected void updateItem(Void item, boolean empty) {
                            super.updateItem(item, empty);
                            if (empty) {
                                setGraphic(null);
                            } else {
                                Shipment current = getTableView().getItems().get(getIndex());
                                // Tampilkan tombol HANYA jika status = MENUNGGU_KONFIRMASI
                                if (current.getShipmentStatus() == ShipmentStatus.MENUNGGU_KONFIRMASI) {
                                    setGraphic(btnAssign);
                                } else {
                                    setGraphic(null);
                                }
                            }
                        }
                    };
                }
        };

        // Pasang factory ke kolom colAssignCourier
        colAssignCourier.setCellFactory(cellFactory);
        colAssignCourier.setPrefWidth(120);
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

        // Kolom Delete
        // Kolom Actions (menggabungkan Edit dan Delete)
        TableColumn<Shipment, Void> colActions = new TableColumn<>("Actions");
        colActions.setCellFactory(new Callback<TableColumn<Shipment, Void>, TableCell<Shipment, Void>>() {
            @Override
            public TableCell<Shipment, Void> call(final TableColumn<Shipment, Void> param) {
                return new TableCell<Shipment, Void>() {
                    private final Button btnEdit = IconUtil.createIconButton(IconUtil.SIMPLE_EDIT, "action-btn", "action-btn-edit");
                    private final Button btnDelete = IconUtil.createIconButton(IconUtil.SIMPLE_DELETE, "action-btn", "action-btn-delete");
                    private final HBox actionContainer = new HBox(5); // Spacing 5px between buttons

                    {
                        // Setup action container
                        actionContainer.setAlignment(Pos.CENTER);
                        actionContainer.getChildren().addAll(btnEdit, btnDelete);
                        
                        // Edit button action
                        btnEdit.setOnAction(evt -> {
                            Shipment s = getTableView().getItems().get(getIndex());
                            openEditForm(s);
                        });
                        
                        // Delete button action
                        btnDelete.setOnAction(evt -> {
                            Shipment s = getTableView().getItems().get(getIndex());
                            Alert conf = new Alert(Alert.AlertType.CONFIRMATION);
                            conf.setTitle("Konfirmasi Hapus");
                            conf.setHeaderText(null);
                            conf.setContentText("Yakin ingin menghapus Shipment ID: " + s.getId() + " ?");
                            conf.showAndWait().ifPresent(response -> {
                                if (response == ButtonType.OK) {
                                    Admin.getInstance().removeShipment(s.getId());
                                    refreshTable();
                                }
                            });
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            Shipment s = getTableView().getItems().get(getIndex());
                            
                            // Update edit button state based on shipment status
                            if (s.getShipmentStatus() != ShipmentStatus.MENUNGGU_KONFIRMASI) {
                                btnEdit.setDisable(true);
                                btnEdit.getStyleClass().removeAll("action-btn-edit");
                                btnEdit.getStyleClass().add("action-btn-edit-disabled");
                            } else {
                                btnEdit.setDisable(false);
                                btnEdit.getStyleClass().removeAll("action-btn-edit-disabled");
                                btnEdit.getStyleClass().add("action-btn-edit");
                            }

                            if (s.getShipmentStatus() == ShipmentStatus.TIBA_DI_TUJUAN) {
                                btnDelete.setDisable(true);
                                btnDelete.getStyleClass().removeAll("action-btn-delete");
                                btnDelete.getStyleClass().add("action-btn-edit:disabled");
                            } else {
                                btnDelete.setDisable(false);
                                btnDelete.getStyleClass().removeAll("action-btn-edit:disabled");
                                btnDelete.getStyleClass().add("action-btn-delete");
                            }
                            
                            setGraphic(actionContainer);
                        }
                    }
                };
            }
        });
        colActions.setPrefWidth(80);
        colActions.setMinWidth(80);
        colActions.setMaxWidth(80);


        // Add double-click row functionality for shipment detail
        table.setRowFactory(tv -> {
            TableRow<Shipment> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Shipment selected = row.getItem();
                    openShipmentDetail(selected);
                }
            });
            return row;
        });

        // Tambahkan semua kolom ke table
        table.getColumns().clear();
        table.getColumns().addAll(
            colId, colResi, colDestination, colType, colStatus, colCourierName,
            colAssignCourier,
            colDateCreation, colDateUpdate,
            colSenderName, colSenderPhone, colReceiverName, colReceiverPhone,
            colActions
        );

        // Set default sorting berdasarkan kolom ID
        table.getSortOrder().add(colId);
        colId.setSortType(TableColumn.SortType.ASCENDING);
    }
    /**
     * Update pagination dengan hasil search
     */
    private void updatePaginationWithSearchResults(List<Shipment> results) {
        searchResults = new ArrayList<>(results);
        int totalItems = searchResults.size();
        
        // Hitung jumlah halaman (dibulatkan ke atas)
        int pageCount = (int) Math.ceil((double) totalItems / ROWS_PER_PAGE);
        pageCount = pageCount == 0 ? 1 : pageCount; // minimal 1 halaman meski kosong
        
        // Set jumlah halaman ke pagination
        pagination.setPageCount(pageCount);
        pagination.setCurrentPageIndex(0); // Kembali ke halaman pertama
        
        // Panggil ulang pageFactory agar halaman saat ini ter-refresh
        pagination.setPageFactory(this::createPage);
    }
        /**
     *  Meng-assign courier ke shipment tertentu, hanya jika status-nya MENUNGGU_KONFIRMASI.
     *  Sesuai spesifikasi: status awal MENUNGGU_KONFIRMASI (waiting for courier) :contentReference[oaicite:1]{index=1}.
     */
    public void assignCourierToShipment(Shipment shipment) {
        assert shipment != null : "Shipment tidak boleh null";

        // 1. Pastikan status memang MENUNGGU_KONFIRMASI
        if (shipment.getShipmentStatus() != ShipmentStatus.MENUNGGU_KONFIRMASI) {
            throw new IllegalArgumentException(
                "Hanya shipment dengan status MENUNGGU_KONFIRMASI yang boleh di-assign courier."
            );
        }

        // 2. Ambil daftar semua courier yang tersedia dari Admin singleton
        List<Courier> allCouriers = new ArrayList<>(Admin.getInstance().getAllCouriers().getAll().values());
        if (allCouriers.isEmpty()) {
            // Kalau tidak ada courier tersimpan, batalkan
            System.err.println("Tidak ada data courier yang bisa di-assign.");
            return;
        }

        // 3. Buat list nama courier dan map untuk memetakan nama ke object courier
        List<String> courierNames = new ArrayList<>();
        Map<String, Courier> nameToCourierMap = new HashMap<>();
        
        for (Courier courier : allCouriers) {
            String name = courier.getName();
            courierNames.add(name);
            nameToCourierMap.put(name, courier);
        }

        // 4. Tampilkan ChoiceDialog dengan nama courier
        ChoiceDialog<String> dialog = new ChoiceDialog<>(courierNames.get(0), courierNames);
        dialog.setTitle("Assign Courier");
        dialog.setHeaderText("Pilih Courier untuk Shipment: " + shipment.getId());
        dialog.setContentText("Courier:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String selectedCourierName = result.get();
            Courier selectedCourier = nameToCourierMap.get(selectedCourierName);

            // 5. Set courier ke shipment
            shipment.setCourier(selectedCourier);

            // (Opsional) Tidak mengubah status di sini, karena spesifikasi menyatakan:
            // "status MENUNGGU_KONFIRMASI – menunggu konfirmasi dari kurir (default)"
            // Courier akan mengonfirmasi dari sisi Kurir (boleh ditangani di KurirController).
            // Jika ingin langsung ubah status ke DIPROSES, uncomment baris berikut:
            // shipment.setStatus(ShipmentStatus.DIPROSES);

            // 6. Refresh tampilan tabel agar perubahan courier muncul
            DataSaver.saveData(Admin.getInstance().getCurrentPath(), Admin.getInstance().getCurrentExt());
            refreshTable();
        }
        // Jika pengguna membatalkan dialog, tidak terjadi apa-apa
    }

}
