package com.labpro.Controller;

import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ShipmentType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import java.util.Arrays;
import java.util.stream.Collectors;

public class CourierShipmentController {

    @FXML private MenuButton avatarMenuButton;
    @FXML private TableView<Shipment> shipmentsTable;
    @FXML private TableColumn<Shipment, String> noResiColumn;
    @FXML private TableColumn<Shipment, String> penerimaColumn;
    @FXML private TableColumn<Shipment, String> alamatColumn;
    @FXML private TableColumn<Shipment, ShipmentStatus> statusColumn;
    @FXML private TableColumn<Shipment, Void> actionColumn;
    @FXML private TableColumn<Shipment, Void> saveColumn; // Add this new column to FXML
    @FXML private Pagination pagination;

    private final ObservableList<Shipment> shipmentList = FXCollections.observableArrayList();
    private ObservableList<Shipment> currentPageData = FXCollections.observableArrayList();
    private final int ROWS_PER_PAGE = 10;

    @FXML
    private void initialize() {
        // Set up columns
        noResiColumn.setCellValueFactory(new PropertyValueFactory<>("resiNumber"));
        penerimaColumn.setCellValueFactory(new PropertyValueFactory<>("receiverName"));
        alamatColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("shipmentStatus"));

        // Configure status column display
        setupStatusColumn();

        // Configure action column (dropdown)
        setupActionColumn();

        // Configure save column (save button)
        setupSaveColumn();

        // Set up menu button action
        avatarMenuButton.setOnAction(evt -> {
            System.out.println("Avatar clicked → placeholder for switch‐account menu.");
        });

        // Add sample data
        loadSampleData();

        // Set up pagination
        setupPagination();

        // Set initial table data
        shipmentsTable.setItems(currentPageData);

        // Adjust table height based on current page data
        adjustTableHeight();

        // Listen for pagination changes to adjust height
        pagination.currentPageIndexProperty().addListener((obs, oldVal, newVal) -> {
            // Height adjustment is now handled once in adjustTableHeight()
            // No need to adjust again on page change
        });
    }

    private void setupStatusColumn() {
        statusColumn.setCellFactory(col -> new TableCell<Shipment, ShipmentStatus>() {
            private final Label statusLabel = new Label();

            @Override
            protected void updateItem(ShipmentStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    statusLabel.setText(status.toString());
                    switch (status) {
                        case MENUNGGU_KONFIRMASI:
                            statusLabel.setStyle("-fx-background-color: #6C757D; -fx-text-fill: white; -fx-padding: 3 6 3 6; -fx-background-radius: 4;");
                            break;
                        case DIPROSES:
                            statusLabel.setStyle("-fx-background-color: #007BFF; -fx-text-fill: white; -fx-padding: 3 6 3 6; -fx-background-radius: 4;");
                            break;
                        case MENUNGGU_KURIR:
                            statusLabel.setStyle("-fx-background-color: #FFC107; -fx-text-fill: white; -fx-padding: 3 6 3 6; -fx-background-radius: 4;");
                            break;
                        case DIKIRIM:
                            statusLabel.setStyle("-fx-background-color: #17A2B8; -fx-text-fill: white; -fx-padding: 3 6 3 6; -fx-background-radius: 4;");
                            break;
                        case TIBA_DI_TUJUAN:
                            statusLabel.setStyle("-fx-background-color: #28A745; -fx-text-fill: white; -fx-padding: 3 6 3 6; -fx-background-radius: 4;");
                            break;
                        case GAGAL:
                            statusLabel.setStyle("-fx-background-color: #DC3545; -fx-text-fill: white; -fx-padding: 3 6 3 6; -fx-background-radius: 4;");
                            break;
                        default:
                            statusLabel.setStyle("");
                            break;
                    }
                    setGraphic(statusLabel);
                }
            }
        });
    }

    private void setupActionColumn() {
        actionColumn.setCellFactory(col -> new TableCell<Shipment, Void>() {
            private final ComboBox<ShipmentStatus> comboBox = new ComboBox<>();

            {
                comboBox.getItems().setAll(
                        Arrays.stream(ShipmentStatus.values())
                                .filter(status -> status != ShipmentStatus.MENUNGGU_KONFIRMASI && status != ShipmentStatus.DIPROSES)
                                .collect(Collectors.toList())
                );
                comboBox.setPrefWidth(150);

                // Store combo box reference for save button access
                comboBox.setOnAction(evt -> {
                    // Store the combo box reference in the row's properties
                    if (getTableRow() != null) {
                        getTableRow().getProperties().put("statusComboBox", comboBox);
                    }
                });
            }

            @Override
            protected void updateItem(Void unused, boolean empty) {
                super.updateItem(unused, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Shipment s = (Shipment) getTableRow().getItem();
                    comboBox.setValue(s.getShipmentStatus());
                    // Store combo box reference in row properties
                    getTableRow().getProperties().put("statusComboBox", comboBox);
                    setGraphic(comboBox);
                }
            }
        });
    }

    private void setupSaveColumn() {
        saveColumn.setCellFactory(col -> new TableCell<Shipment, Void>() {
            private final Button saveButton = new Button("Simpan");

            {
                saveButton.setOnAction(evt -> {
                    if (getTableRow() != null && getTableRow().getItem() != null) {
                        Shipment current = (Shipment) getTableRow().getItem();

                        // Get combo box from row properties
                        ComboBox<ShipmentStatus> comboBox =
                                (ComboBox<ShipmentStatus>) getTableRow().getProperties().get("statusComboBox");

                        if (comboBox != null) {
                            ShipmentStatus chosenStatus = comboBox.getValue();
                            if (chosenStatus != null) {
                                current.setShipmentStatus(chosenStatus);

//                                // Update in main list to persist across pagination
//                                int mainIndex = shipmentList.indexOf(current);
//                                if (mainIndex >= 0) {
//                                    shipmentList.get(mainIndex).setShipmentStatus(chosenStatus);
//                                }

                                // Refresh the table to update status display immediately
                                shipmentsTable.refresh();

                                // Force update of the current page data to reflect changes
                                updateCurrentPageData();

                                // Show confirmation
                                System.out.println("Status updated for " + current.getResiNumber() + " to " + chosenStatus);

                                // Show alert to user
                                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                                alert.setTitle("Success");
                                alert.setHeaderText(null);
                                alert.setContentText("Status berhasil diupdate untuk " + current.getResiNumber());
                                alert.showAndWait();
                            }
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void unused, boolean empty) {
                super.updateItem(unused, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    setGraphic(saveButton);
                }
            }
        });
    }

    private void loadSampleData() {
        shipmentList.addAll( // admin.getShipmentRepository().getAllShipments());
                new Shipment("Jl. menuju hokage", ShipmentType.DOMESTIC, ShipmentStatus.MENUNGGU_KURIR, "John Doe", "08123456789", "Jane Smith", "08234567890", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.INTERNATIONAL, ShipmentStatus.MENUNGGU_KURIR, "Alice Johnson", "08345678901", "Bob Brown", "08456789012", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.DOMESTIC, ShipmentStatus.MENUNGGU_KURIR, "Charlie White", "08567890123", "Diana Green", "08678901234", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.INTERNATIONAL, ShipmentStatus.MENUNGGU_KURIR, "Eve Black", "08789012345", "Frank Blue", "08890123456", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.DOMESTIC, ShipmentStatus.DIKIRIM, "George Brown", "08901234567", "Helen Gray", "08012345678", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.INTERNATIONAL, ShipmentStatus.TIBA_DI_TUJUAN, "Ivan White", "08123456780", "Julia Red", "08234567801", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.DOMESTIC, ShipmentStatus.GAGAL, "Kevin Yellow", "08345678012", "Laura Purple", "08456780123", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.INTERNATIONAL, ShipmentStatus.MENUNGGU_KURIR, "Mike Orange", "08567801234", "Nancy Pink", "08678012345", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.DOMESTIC, ShipmentStatus.MENUNGGU_KURIR, "Oscar Teal", "08789012345", "Pam Gold", "08890123456", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.INTERNATIONAL, ShipmentStatus.MENUNGGU_KURIR, "Quinn Silver", "08901234567", "Roy Bronze", "08012345678", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.DOMESTIC, ShipmentStatus.DIKIRIM, "Sam Cyan", "08123456789", "Tom Magenta", "08234567890", null, null),
                new Shipment("Jl. menuju hokage", ShipmentType.INTERNATIONAL, ShipmentStatus.TIBA_DI_TUJUAN, "Uma Lime", "08345678901", "Victor Olive", "08456789012", null, null)
        );
    }

    private void setupPagination() {
        // Calculate total pages
        int pageCount = (int) Math.ceil((double) shipmentList.size() / ROWS_PER_PAGE);
        pagination.setPageCount(Math.max(1, pageCount));

        // Set page factory to update table on page change
        pagination.setPageFactory(this::createPage);

        // Initialize first page
        updatePageData(0);
    }

    private Node createPage(int pageIndex) {
        updatePageData(pageIndex);
        return new Label(""); // Return empty node as table is updated separately
    }

    private void updatePageData(int pageIndex) {
        int fromIndex = pageIndex * ROWS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, shipmentList.size());

        // Clear current page data and add new data
        currentPageData.clear();
        if (fromIndex < shipmentList.size()) {
            currentPageData.addAll(shipmentList.subList(fromIndex, toIndex));
        }
    }

    private void updateCurrentPageData() {
        // Update current page data with latest changes from main list
        int currentPageIndex = pagination.getCurrentPageIndex();
        int fromIndex = currentPageIndex * ROWS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, shipmentList.size());

        // Update current page data
        currentPageData.clear();
        if (fromIndex < shipmentList.size()) {
            currentPageData.addAll(shipmentList.subList(fromIndex, toIndex));
        }
    }

    private void adjustTableHeight() {
        // Calculate height based on maximum possible items per page for consistent sizing
        double headerHeight = 30; // Height of table header
        double rowHeight = 30; // Height of each row
        double padding = 20; // Extra padding

        // Always use ROWS_PER_PAGE (10) for consistent table height
        double calculatedHeight = headerHeight + (ROWS_PER_PAGE * rowHeight) + padding;

        shipmentsTable.setPrefHeight(calculatedHeight);
        shipmentsTable.setMaxHeight(calculatedHeight);
        shipmentsTable.setMinHeight(calculatedHeight);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        // Close the current window using a known Node from the scene
        Stage stage = (Stage) shipmentsTable.getScene().getWindow();
        stage.close();

        // Open the login window
        try {
            new LoginController().showRoleSelection(new Stage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}