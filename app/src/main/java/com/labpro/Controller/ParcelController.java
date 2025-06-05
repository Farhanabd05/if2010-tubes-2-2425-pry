package com.labpro.Controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;

import com.labpro.Admin.Admin;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.enums.ParcelStatus;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.Optional;

public class ParcelController implements Initializable {
    
    @FXML private Button addNewButton;
    @FXML private Button refreshButton;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TableView<ParcelData> parcelTable;
    @FXML private TableColumn<ParcelData, Integer> idColumn;
    @FXML private TableColumn<ParcelData, String> itemTypeColumn;
    @FXML private TableColumn<ParcelData, Double> lengthColumn;
    @FXML private TableColumn<ParcelData, Double> widthColumn;
    @FXML private TableColumn<ParcelData, Double> heightColumn;
    @FXML private TableColumn<ParcelData, Double> weightColumn;
    @FXML private TableColumn<ParcelData, String> statusColumn;
    @FXML private TableColumn<ParcelData, Void> actionsColumn;
    @FXML private Label statusLabel;
    @FXML private Label countLabel;
    
    private ObservableList<ParcelData> parcelList;
    private FilteredList<ParcelData> filteredList;
    private Admin admin;
    private static final String XML_FILE_PATH = "src/data/Parcel.xml";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        admin = Admin.getInstance();
        setupTable();
        loadDataFromXML();
        setupEventHandlers();
    }
    
    private void setupTable() {
        parcelList = FXCollections.observableArrayList();
        filteredList = new FilteredList<>(parcelList, p -> true);
        parcelTable.setItems(filteredList);
        
        // PERFORMANCE: Optimizations for smooth scrolling
        parcelTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        parcelTable.setFixedCellSize(40.0);
        
        // Setup cell value factories
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        itemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));
        lengthColumn.setCellValueFactory(new PropertyValueFactory<>("length"));
        widthColumn.setCellValueFactory(new PropertyValueFactory<>("width"));
        heightColumn.setCellValueFactory(new PropertyValueFactory<>("height"));
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Set header alignment
        idColumn.setStyle("-fx-alignment: CENTER;");
        itemTypeColumn.setStyle("-fx-alignment: CENTER;");
        lengthColumn.setStyle("-fx-alignment: CENTER;");
        widthColumn.setStyle("-fx-alignment: CENTER;");
        heightColumn.setStyle("-fx-alignment: CENTER;");
        weightColumn.setStyle("-fx-alignment: CENTER;");
        statusColumn.setStyle("-fx-alignment: CENTER;");
        actionsColumn.setStyle("-fx-alignment: CENTER;");

        // Add cell factory for item type
        itemTypeColumn.setCellFactory(col -> {
            TableCell<ParcelData, String> cell = new TableCell<ParcelData, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item);
                    setAlignment(Pos.CENTER);
                }
            };
            return cell;
        });

        // Setup other cell factories
        setupSimpleAlignment();
        setupSimpleStatusColumn();
        setupSimpleActionsColumn();
    }
    
    private void setupSimpleAlignment() {
        // Center align ID and all number columns
        idColumn.setCellFactory(col -> {
            TableCell<ParcelData, Integer> cell = new TableCell<ParcelData, Integer>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.toString());
                    setAlignment(Pos.CENTER);
                }
            };
            return cell;
        });
        
        // Simple number column alignment (no units, just numbers)
        lengthColumn.setCellFactory(col -> {
            TableCell<ParcelData, Double> cell = new TableCell<ParcelData, Double>() {
                @Override
                protected void updateItem(Double item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : String.valueOf(item.intValue()));
                    setAlignment(Pos.CENTER);
                }
            };
            return cell;
        });
        
        widthColumn.setCellFactory(col -> {
            TableCell<ParcelData, Double> cell = new TableCell<ParcelData, Double>() {
                @Override
                protected void updateItem(Double item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : String.valueOf(item.intValue()));
                    setAlignment(Pos.CENTER);
                }
            };
            return cell;
        });
        
        heightColumn.setCellFactory(col -> {
            TableCell<ParcelData, Double> cell = new TableCell<ParcelData, Double>() {
                @Override
                protected void updateItem(Double item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : String.valueOf(item.intValue()));
                    setAlignment(Pos.CENTER);
                }
            };
            return cell;
        });
        
        weightColumn.setCellFactory(col -> {
            TableCell<ParcelData, Double> cell = new TableCell<ParcelData, Double>() {
                @Override
                protected void updateItem(Double item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : String.valueOf(item.intValue()));
                    setAlignment(Pos.CENTER);
                }
            };
            return cell;
        });
    }
    
    private void setupSimpleStatusColumn() {
        statusColumn.setCellFactory(col -> new TableCell<ParcelData, String>() {
            private final Label statusLabel = new Label();
            
            {
                statusLabel.setAlignment(Pos.CENTER);
                statusLabel.setMaxWidth(Double.MAX_VALUE);
            }
            
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                } else {
                    statusLabel.setText(status.replace("_", " "));
                    
                    switch (status) {
                        case "REGISTERED":
                            statusLabel.setStyle("-fx-text-fill: #166534;"); // Green
                            break;
                        case "UNREGISTERED":
                            statusLabel.setStyle("-fx-text-fill: #dc2626;"); // Red
                            break;
                        default:
                            statusLabel.setStyle("-fx-text-fill: #374151;"); // Gray
                    }
                    setGraphic(statusLabel);
                }
                setAlignment(Pos.CENTER);
            }
        });
    }
    
    private void setupSimpleActionsColumn() {
        actionsColumn.setCellFactory(col -> new TableCell<ParcelData, Void>() {
            private final HBox actionBox = new HBox(8);
            private final Button editBtn = new Button("✎");
            private final Button deleteBtn = new Button("✕");
            
            {
                editBtn.getStyleClass().addAll("action-btn", "action-btn-edit");
                deleteBtn.getStyleClass().addAll("action-btn", "action-btn-delete");
                
                editBtn.setMinWidth(30);
                editBtn.setPrefWidth(30);
                editBtn.setMaxWidth(30);
                
                deleteBtn.setMinWidth(30);
                deleteBtn.setPrefWidth(30);
                deleteBtn.setMaxWidth(30);
                
                actionBox.setAlignment(Pos.CENTER);
                actionBox.getChildren().addAll(editBtn, deleteBtn);
                
                editBtn.setOnAction(e -> {
                    ParcelData item = getTableRow().getItem();
                    if (item != null) editParcel(item);
                });
                
                deleteBtn.setOnAction(e -> {
                    ParcelData item = getTableRow().getItem();
                    if (item != null) deleteParcel(item);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                
                if (empty) {
                    setGraphic(null);
                } else {
                    ParcelData parcelData = getTableRow().getItem();
                    if (parcelData != null) {
                        String status = parcelData.getStatus();
                        
                        // Disable buttons for REGISTERED parcels
                        boolean isRegistered = status.equals("REGISTERED");
                        editBtn.setDisable(isRegistered);
                        deleteBtn.setDisable(isRegistered);
                        
                        // Add visual feedback for disabled state
                        if (isRegistered) {
                            editBtn.setStyle("-fx-opacity: 0.5");
                            deleteBtn.setStyle("-fx-opacity: 0.5");
                        } else {
                            editBtn.setStyle("");
                            deleteBtn.setStyle("");
                        }
                    }
                    setGraphic(actionBox);
                }
            }
        });
    }
    
    private void setupEventHandlers() {
        addNewButton.setOnAction(e -> showAddParcelDialog());
        refreshButton.setOnAction(e -> loadDataFromXML());
        
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(parcel -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return String.valueOf(parcel.getId()).contains(lowerCaseFilter) ||
                       parcel.getItemType().toLowerCase().contains(lowerCaseFilter) ||
                       parcel.getStatus().toLowerCase().contains(lowerCaseFilter);
            });
            updateCountLabel();
        });
        
        statusFilter.getItems().addAll("All", "REGISTERED", "UNREGISTERED");
        statusFilter.setValue("All");
        statusFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(parcel -> {
                if (newValue == null || newValue.equals("All")) {
                    return true;
                }
                return parcel.getStatus().equals(newValue);
            });
            updateCountLabel();
        });
    }
    
    private void loadDataFromXML() {
        try {
            admin.loadAllParcelsFromXML(XML_FILE_PATH);
            refreshTableData();
            updateStatusLabel("Data loaded successfully from XML");
        } catch (Exception e) {
            updateStatusLabel("Error loading data: " + e.getMessage());
            refreshTableData();
        }
    }
    
    private void refreshTableData() {
        parcelList.clear();
        for (Parcel parcel : admin.getAllParcels().getAll().values()) {
            // Only show non-deleted parcels
            if (parcel.getParcelStatus() != ParcelStatus.DELETED) {
                parcelList.add(new ParcelData(parcel));
            }
        }
        updateCountLabel();
    }
    
    private int getNextAvailableId() {
        int maxId = 0;
        for (Parcel parcel : admin.getAllParcels().getAll().values()) {
            if (parcel.getId() > maxId) {
                maxId = parcel.getId();
            }
        }
        return maxId + 1;
    }

    private void showAddParcelDialog() {
        Dialog<Parcel> dialog = new Dialog<>();
        dialog.setTitle("Add New Parcel");
        dialog.setHeaderText("Enter parcel details");
        
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField itemTypeField = new TextField();
        itemTypeField.setPromptText("Item Type");
        TextField lengthField = new TextField();
        lengthField.setPromptText("Length (mm)");
        TextField widthField = new TextField();
        widthField.setPromptText("Width (mm)");
        TextField heightField = new TextField();
        heightField.setPromptText("Height (mm)");
        TextField weightField = new TextField();
        weightField.setPromptText("Weight (g)");
        ComboBox<ParcelStatus> statusCombo = new ComboBox<>();
        
        // Only show valid initial statuses
        statusCombo.getItems().addAll(
            ParcelStatus.REGISTERED,
            ParcelStatus.UNREGISTERED
        );
        statusCombo.setValue(ParcelStatus.UNREGISTERED);
        
        grid.add(new Label("Item Type:"), 0, 0);
        grid.add(itemTypeField, 1, 0);
        grid.add(new Label("Length (mm):"), 0, 1);
        grid.add(lengthField, 1, 1);
        grid.add(new Label("Width (mm):"), 0, 2);
        grid.add(widthField, 1, 2);
        grid.add(new Label("Height (mm):"), 0, 3);
        grid.add(heightField, 1, 3);
        grid.add(new Label("Weight (g):"), 0, 4);
        grid.add(weightField, 1, 4);
        grid.add(new Label("Status:"), 0, 5);
        grid.add(statusCombo, 1, 5);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    int nextId = getNextAvailableId();
                    return new Parcel(
                        nextId,
                        Double.parseDouble(lengthField.getText()),
                        Double.parseDouble(widthField.getText()),
                        Double.parseDouble(heightField.getText()),
                        Double.parseDouble(weightField.getText()),
                        itemTypeField.getText(),
                        ParcelStatus.UNREGISTERED  // Always start as UNREGISTERED
                    );
                } catch (Exception e) {
                    showAlert("Error", "Please enter valid values for all fields.");
                    return null;
                }
            }
            return null;
        });
        
        Optional<Parcel> result = dialog.showAndWait();
        result.ifPresent(parcel -> {
            admin.addParcel(parcel);
            parcelList.add(new ParcelData(parcel));
            saveDataToXML();
            updateCountLabel();
            updateStatusLabel("Parcel added successfully");
        });
    }
    
    // IMPROVED: Full edit functionality implementation
    private void editParcel(ParcelData parcelData) {
        if (parcelData == null) return;
        
        // Don't allow editing REGISTERED parcels
        if (parcelData.getStatus().equals("REGISTERED")) {
            showAlert("Cannot Edit", "Registered parcels cannot be edited.");
            return;
        }

        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Edit Parcel");
        dialog.setHeaderText("Edit Parcel ID: " + parcelData.getId());
        
        // Create form with current values pre-filled
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField itemTypeField = new TextField(parcelData.getItemType());
        TextField lengthField = new TextField(String.valueOf(parcelData.getLength()));
        TextField widthField = new TextField(String.valueOf(parcelData.getWidth()));
        TextField heightField = new TextField(String.valueOf(parcelData.getHeight()));
        TextField weightField = new TextField(String.valueOf(parcelData.getWeight()));
        ComboBox<ParcelStatus> statusCombo = new ComboBox<>();
        
        // Only allow REGISTERED and UNREGISTERED status options
        statusCombo.getItems().addAll(
            ParcelStatus.REGISTERED,
            ParcelStatus.UNREGISTERED
        );
        statusCombo.setValue(ParcelStatus.valueOf(parcelData.getStatus()));
        
        grid.add(new Label("Item Type:"), 0, 0);
        grid.add(itemTypeField, 1, 0);
        grid.add(new Label("Length (mm):"), 0, 1);
        grid.add(lengthField, 1, 1);
        grid.add(new Label("Width (mm):"), 0, 2);
        grid.add(widthField, 1, 2);
        grid.add(new Label("Height (mm):"), 0, 3);
        grid.add(heightField, 1, 3);
        grid.add(new Label("Weight (g):"), 0, 4);
        grid.add(weightField, 1, 4);
        grid.add(new Label("Status:"), 0, 5);
        grid.add(statusCombo, 1, 5);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    // Get the actual parcel from admin repository
                    Parcel parcel = admin.getAllParcels().get(parcelData.getId());
                    if (parcel != null) {
                        // Update parcel properties
                        parcel.setItemType(itemTypeField.getText());
                        parcel.setLength(Double.parseDouble(lengthField.getText()));
                        parcel.setWidth(Double.parseDouble(widthField.getText()));
                        parcel.setHeight(Double.parseDouble(heightField.getText()));
                        parcel.setWeight(Double.parseDouble(weightField.getText()));
                        parcel.setParcelStatus(statusCombo.getValue());

                        // Call updateParcel to ensure repository is updated
                        admin.updateParcel(parcel);
                        
                        // Update ParcelData object for immediate table refresh
                        parcelData.setItemType(itemTypeField.getText());
                        parcelData.setLength(Double.parseDouble(lengthField.getText()));
                        parcelData.setWidth(Double.parseDouble(widthField.getText()));
                        parcelData.setHeight(Double.parseDouble(heightField.getText()));
                        parcelData.setWeight(Double.parseDouble(weightField.getText()));
                        parcelData.setStatus(statusCombo.getValue().toString());
                        
                        return true;
                    }
                } catch (NumberFormatException e) {
                    showAlert("Error", "Please enter valid numeric values for dimensions and weight.");
                } catch (Exception e) {
                    showAlert("Error", "Please enter valid values for all fields.");
                }
            }
            return false;
        });
        
        Optional<Boolean> result = dialog.showAndWait();
        if (result.isPresent() && result.get()) {
            // Refresh the table to show updated values
            parcelTable.refresh();
            saveDataToXML();
            updateStatusLabel("Parcel updated successfully");
        }
    }
    
    private void deleteParcel(ParcelData parcelData) {
        if (parcelData == null) return;
        
        // Don't allow deleting REGISTERED parcels
        if (parcelData.getStatus().equals("REGISTERED")) {
            showAlert("Cannot Delete", "Registered parcels cannot be deleted.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Parcel");
        alert.setHeaderText("Delete Parcel ID: " + parcelData.getId());
        alert.setContentText("Are you sure you want to delete this parcel?");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Get the actual parcel and update its status
            Parcel parcel = admin.getAllParcels().get(parcelData.getId());
            if (parcel != null) {
                parcel.setParcelStatus(ParcelStatus.DELETED);
                admin.updateParcel(parcel);
                refreshTableData(); // This will remove it from view since we filter DELETED
                saveDataToXML();
                updateStatusLabel("Parcel marked as deleted successfully");
            }
        }
    }
    
    private void saveDataToXML() {
        try {
            admin.saveAllParcelsToXML(XML_FILE_PATH);
            updateStatusLabel("Data saved successfully to XML");
        } catch (Exception e) {
            updateStatusLabel("Error saving data: " + e.getMessage());
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void updateStatusLabel(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }
    
    private void updateCountLabel() {
        if (countLabel != null) {
            int count = filteredList.size();
            countLabel.setText(count + (count == 1 ? " parcel" : " parcels"));
        }
    }
    
    // ENHANCED: Data model with setters for edit functionality
    public static class ParcelData {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty itemType;
        private final SimpleDoubleProperty length;
        private final SimpleDoubleProperty width;
        private final SimpleDoubleProperty height;
        private final SimpleDoubleProperty weight;
        private final SimpleStringProperty status;
        
        public ParcelData(Parcel parcel) {
            this.id = new SimpleIntegerProperty(parcel.getId());
            this.itemType = new SimpleStringProperty(parcel.getItemType());
            this.length = new SimpleDoubleProperty(parcel.getLength());
            this.width = new SimpleDoubleProperty(parcel.getWidth());
            this.height = new SimpleDoubleProperty(parcel.getHeight());
            this.weight = new SimpleDoubleProperty(parcel.getWeight());
            this.status = new SimpleStringProperty(parcel.getParcelStatus().toString());
        }
        
        // Getters
        public int getId() { return id.get(); }
        public String getItemType() { return itemType.get(); }
        public double getLength() { return length.get(); }
        public double getWidth() { return width.get(); }
        public double getHeight() { return height.get(); }
        public double getWeight() { return weight.get(); }
        public String getStatus() { return status.get(); }
        
        // Setters for edit functionality
        public void setItemType(String itemType) { this.itemType.set(itemType); }
        public void setLength(double length) { this.length.set(length); }
        public void setWidth(double width) { this.width.set(width); }
        public void setHeight(double height) { this.height.set(height); }
        public void setWeight(double weight) { this.weight.set(weight); }
        public void setStatus(String status) { this.status.set(status); }
        
        // Property getters for TableView binding
        public SimpleIntegerProperty idProperty() { return id; }
        public SimpleStringProperty itemTypeProperty() { return itemType; }
        public SimpleDoubleProperty lengthProperty() { return length; }
        public SimpleDoubleProperty widthProperty() { return width; }
        public SimpleDoubleProperty heightProperty() { return height; }
        public SimpleDoubleProperty weightProperty() { return weight; }
        public SimpleStringProperty statusProperty() { return status; }
    }
}