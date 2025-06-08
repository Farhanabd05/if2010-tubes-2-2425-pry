package com.labpro.Controller;

import com.labpro.util.IconUtil;
import com.labpro.util.ParcelService;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import com.labpro.BarcodeScanner.BarcodeScannerService; // Import BarcodeScannerService if it exists

import com.labpro.Admin.Admin;
import com.labpro.DataLoaderSaver.DataSaver;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ParcelStatus;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import org.jfree.data.general.Dataset;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.JButton;
import javax.swing.JPanel;
import com.github.sarxos.webcam.WebcamPanel; // Import WebcamPanel class
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

public class ParcelController implements Initializable {
    private BarcodeScannerService scanner;
    private Button scannerToggleButton;
    
    @FXML private Button addNewButton;
    @FXML private Button refreshButton;
    // @FXML private Button saveButton;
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
    @FXML private Button nextButton;
    @FXML private Button prevButton;
    @FXML private Label pageLabel;
    @FXML private HBox pageButtonsBox;
    @FXML private ImageView imgBarcode; 
    private ObservableList<ParcelData> allParcelList; // Store all parcels
    private ObservableList<ParcelData> parcelList;    // Store current page parcels
    private FilteredList<ParcelData> filteredList;
    private Admin admin;
    private String FILE_PATH;
    private static final int ITEMS_PER_PAGE = 20;
    private int currentPage = 0;
    private int totalPages = 0;
    private List<Button> pageButtons;
    private static final int MAX_PAGE_BUTTONS = 5;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // dapetin shipment terakhir dari shipmentRepo untuk mengatur counter menjadi ID yang terakhir
        Parcel latestParcel = Admin.getInstance().getAllParcels().getLastEntity();
        if (latestParcel != null) latestParcel.setCounter(Admin.getInstance().getAllParcels().getLatestId());
        
        admin = Admin.getInstance();
        pageButtons = new ArrayList<>();

        this.FILE_PATH = Admin.getInstance().getCurrentPath() + "/parcels." + Admin.getInstance().getCurrentExt().toLowerCase();
        
        // saveButton.setText("Save");
        // saveButton.getStyleClass().add("add-btn");
        
        setupTable();
        loadDataFromXML(); // This might be redundant if data is already loaded in Admin, for now leave it here
        setupEventHandlers();
        
        // Initialize scanner and toggle button
        scannerToggleButton = new Button("Start Scanner");
        scannerToggleButton.getStyleClass().add("scanner-toggle-btn");
        scannerToggleButton.setOnAction(e -> toggleScanner());
        
        // Add scanner button to the toolbar 
        HBox toolbar = (HBox) addNewButton.getParent();
        toolbar.getChildren().add(scannerToggleButton);

        // Initialize scanner with callback
        scanner = new BarcodeScannerService(barcodeText -> {
            Platform.runLater(() -> {
                try {
                    // Parse scanned barcode
                    int length = Integer.parseInt(barcodeText.substring(0, 4));
                    int width = Integer.parseInt(barcodeText.substring(4, 8));
                    int height = Integer.parseInt(barcodeText.substring(8, 12));
                    int weight = Integer.parseInt(barcodeText.substring(12,17));
                    int typeCode = Integer.parseInt(barcodeText.substring(17,19));

                    // Search for parcel with these dimensions
                    Optional<Parcel> matchingParcel = admin.getAllParcels().getAll().values().stream()
                        .filter(p -> p.getLength() == length 
                                && p.getWidth() == width
                                && p.getHeight() == height
                                && p.getWeight() == weight)
                        .findFirst();

                    if (matchingParcel.isPresent()) {
                        Parcel parcel = matchingParcel.get();
                        // Show parcel details dialog
                        showParcelDetails(new ParcelData(parcel));
                    } else {
                        showAlert("No Match", "No matching parcel found for scanned barcode.");
                    }
                } catch (Exception e) {
                    showAlert("Error", "Invalid barcode format: " + e.getMessage());
                }
            });
        });
    }
    
    private void setupTable() {
        allParcelList = FXCollections.observableArrayList();
        parcelList = FXCollections.observableArrayList();
        filteredList = new FilteredList<>(allParcelList, p -> true);
        parcelTable.setItems(parcelList); // Table still shows current page data
        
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
        
        // Set header alignment and text
        idColumn.setStyle("-fx-alignment: CENTER;");
        itemTypeColumn.setStyle("-fx-alignment: CENTER;");
        lengthColumn.setStyle("-fx-alignment: CENTER;");
        widthColumn.setStyle("-fx-alignment: CENTER;");
        heightColumn.setStyle("-fx-alignment: CENTER;");
        weightColumn.setStyle("-fx-alignment: CENTER;");
        statusColumn.setStyle("-fx-alignment: CENTER;");
        actionsColumn.setStyle("-fx-alignment: CENTER;");
        
        // Update column headers to show proper units
        weightColumn.setText("Weight (g)");
        lengthColumn.setText("Length (mm)");
        widthColumn.setText("Width (mm)");
        heightColumn.setText("Height (mm)");
        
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
        
        // Display dimensions without conversion
        lengthColumn.setCellFactory(col -> {
            TableCell<ParcelData, Double> cell = new TableCell<ParcelData, Double>() {
                @Override
                protected void updateItem(Double item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : String.format("%.1f", item));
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
                    setText(empty || item == null ? null : String.format("%.1f", item));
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
                    setText(empty || item == null ? null : String.format("%.1f", item));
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
                    setText(empty || item == null ? null : String.format("%.1f", item));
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
            private final Button viewBtn = IconUtil.createIconButton("i", "action-btn", "action-btn-view"); // Changed to info icon
            private final Button editBtn = IconUtil.createIconButton(IconUtil.SIMPLE_EDIT, "action-btn", "action-btn-edit");
            private final Button deleteBtn = IconUtil.createIconButton(IconUtil.SIMPLE_DELETE, "action-btn", "action-btn-delete");
            
            {
                viewBtn.setMinWidth(30);
                viewBtn.setPrefWidth(30);
                viewBtn.setMaxWidth(30);
                
                editBtn.setMinWidth(30);
                editBtn.setPrefWidth(30);
                editBtn.setMaxWidth(30);
                
                deleteBtn.setMinWidth(30);
                deleteBtn.setPrefWidth(30);
                deleteBtn.setMaxWidth(30);
                
                actionBox.setAlignment(Pos.CENTER);
                actionBox.getChildren().addAll(viewBtn, editBtn, deleteBtn);
                
                viewBtn.setOnAction(e -> {
                    ParcelData item = getTableRow().getItem();
                    if (item != null) showParcelDetails(item);
                });
                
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
                        
                        // Disable edit/delete buttons for REGISTERED parcels
                        boolean isRegistered = status.equals("REGISTERED");
                        editBtn.setDisable(isRegistered);
                        deleteBtn.setDisable(isRegistered);
                        
                        viewBtn.setDisable(false);
                        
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
        // saveButton.setOnAction(e -> saveDataToPath());
        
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
            currentPage = 0; // Reset to first page when search changes
            updatePagination();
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
            currentPage = 0; // Reset to first page when filter changes
            updatePagination();
            updateCountLabel();
        });
        
        // Pagination buttons
        nextButton.setOnAction(e -> goToNextPage());
        prevButton.setOnAction(e -> goToPrevPage());
    }
    
    private void loadDataFromXML() {
        this.FILE_PATH = Admin.getInstance().getCurrentPath() + "/parcels." + Admin.getInstance().getCurrentExt().toLowerCase();
        try {
            admin.loadAllParcelsFromXML(FILE_PATH);
            refreshTableData();
            updateStatusLabel("Data loaded successfully from XML");
        } catch (Exception e) {
            updateStatusLabel("Error loading data: " + e.getMessage());
            refreshTableData();
        }
    }
    
    public void refreshTableData() {
        allParcelList.clear();
        for (Parcel parcel : admin.getAllParcels().getAll().values()) {
            if (parcel.getParcelStatus() != ParcelStatus.DELETED) {
                allParcelList.add(new ParcelData(parcel));
            }
        }
        currentPage = 0;
        updatePagination();
        updateCountLabel();
    }
    
    private void updatePagination() {
        totalPages = (int) Math.ceil((double) filteredList.size() / ITEMS_PER_PAGE);
        currentPage = Math.min(currentPage, Math.max(totalPages - 1, 0)); // Ensure current page is within bounds
        
        // Update displayed parcels based on current page
        int fromIndex = currentPage * ITEMS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ITEMS_PER_PAGE, filteredList.size());
        
        parcelList.clear();
        if (fromIndex < filteredList.size()) {
            parcelList.addAll(filteredList.subList(fromIndex, toIndex));
        }
        
        updatePageButtons();
        // Update pagination controls
        prevButton.setDisable(currentPage == 0);
        nextButton.setDisable(currentPage >= totalPages - 1 || totalPages == 0);
        pageLabel.setText("Page " + (currentPage + 1) + " of " + Math.max(totalPages, 1));
    }

    private void updatePageButtons() {
        pageButtonsBox.getChildren().clear();
        pageButtons.clear();

        if (totalPages <= 0) return;

        // Calculate the range of page numbers to show
        int startPage = Math.max(0, currentPage - (MAX_PAGE_BUTTONS / 2));
        int endPage = Math.min(totalPages - 1, startPage + MAX_PAGE_BUTTONS - 1);

        // Adjust startPage if we're near the end
        if (endPage - startPage + 1 < MAX_PAGE_BUTTONS) {
            startPage = Math.max(0, endPage - MAX_PAGE_BUTTONS + 1);
        }

        // Create and add page buttons
        for (int i = startPage; i <= endPage; i++) {
            Button pageButton = new Button(String.valueOf(i + 1));
            pageButton.getStyleClass().add("page-button");
            
            if (i == currentPage) {
                pageButton.getStyleClass().add("current-page");
            }
            
            final int pageNum = i;
            pageButton.setOnAction(e -> {
                currentPage = pageNum;
                updatePagination();
            });
            
            pageButtons.add(pageButton);
            pageButtonsBox.getChildren().add(pageButton);
        }
    }
    
    private void goToNextPage() {
        if (currentPage < totalPages - 1) {
            currentPage++;
            updatePagination();
        }
    }
    
    private void goToPrevPage() {
        if (currentPage > 0) {
            currentPage--;
            updatePagination();
        }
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

        // Create a styled container
        VBox container = new VBox(12);
        container.setPadding(new Insets(20));
        container.getStyleClass().add("form-container");

        Label titleLabel = new Label("New Parcel Details");
        titleLabel.getStyleClass().add("settings-title");
        container.getChildren().add(titleLabel);

        // Create grid for form fields
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(10, 0, 10, 0));

        // Create styled form fields
        Label itemTypeLabel = new Label("Item Type:");
        itemTypeLabel.getStyleClass().add("form-label");
        TextField itemTypeField = new TextField();
        itemTypeField.getStyleClass().add("form-input");
        itemTypeField.setPromptText("Item Type");

        Label lengthLabel = new Label("Length (mm):");
        lengthLabel.getStyleClass().add("form-label");
        TextField lengthField = new TextField();
        lengthField.getStyleClass().add("form-input");
        lengthField.setPromptText("Length in mm");

        Label widthLabel = new Label("Width (mm):");
        widthLabel.getStyleClass().add("form-label");
        TextField widthField = new TextField();
        widthField.getStyleClass().add("form-input");
        widthField.setPromptText("Width in mm");

        Label heightLabel = new Label("Height (mm):");
        heightLabel.getStyleClass().add("form-label");
        TextField heightField = new TextField();
        heightField.getStyleClass().add("form-input");
        heightField.setPromptText("Height in mm");

        Label weightLabel = new Label("Weight (g):");
        weightLabel.getStyleClass().add("form-label");
        TextField weightField = new TextField();
        weightField.getStyleClass().add("form-input");
        weightField.setPromptText("Weight in g");

        // Add fields to grid
        grid.add(itemTypeLabel, 0, 0);
        grid.add(itemTypeField, 1, 0);
        grid.add(lengthLabel, 0, 1);
        grid.add(lengthField, 1, 1);
        grid.add(widthLabel, 0, 2);
        grid.add(widthField, 1, 2);
        grid.add(heightLabel, 0, 3);
        grid.add(heightField, 1, 3);
        grid.add(weightLabel, 0, 4);
        grid.add(weightField, 1, 4);

        // Set column constraints
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setMinWidth(100);
        col1.setPrefWidth(120);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setMinWidth(200);
        col2.setPrefWidth(220);
        col2.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(col1, col2);

        // Add grid to container
        container.getChildren().add(grid);

        // Add custom buttons
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        // Style the buttons
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.getStyleClass().add("save-button");

        // Add validation on button click before the dialog closes
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                double length = Double.parseDouble(lengthField.getText());
                double width = Double.parseDouble(widthField.getText());
                double height = Double.parseDouble(heightField.getText());
                double weight = Double.parseDouble(weightField.getText());
                String itemType = itemTypeField.getText().trim();
                
                if (itemType.isEmpty()) {
                    showAlert("Error", "Item type cannot be empty.");
                    event.consume(); // Prevent dialog from closing
                    return;
                }
                
                if (length <= 0 || width <= 0 || height <= 0 || weight <= 0) {
                    showAlert("Error", "Dimensions and weight must be positive numbers.");
                    event.consume(); // Prevent dialog from closing
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter valid numeric values for dimensions and weight.");
                event.consume(); // Prevent dialog from closing
                return;
            } catch (Exception e) {
                showAlert("Error", "Please enter valid values for all fields.");
                event.consume(); // Prevent dialog from closing
                return;
            }
        });

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(cancelButtonType);
        cancelButton.getStyleClass().add("cancel-button");

        dialog.getDialogPane().setContent(container);

        // Add stylesheets
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/css/login.css").toExternalForm());
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/css/courier-form.css").toExternalForm());

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                // At this point, validation has already passed in the event filter
                try {
                    return new Parcel(
                        Double.parseDouble(lengthField.getText()),
                        Double.parseDouble(widthField.getText()),
                        Double.parseDouble(heightField.getText()),
                        Double.parseDouble(weightField.getText()),
                        itemTypeField.getText().trim()
                    );
                } catch (Exception e) {
                    // This shouldn't happen since we validated in the event filter
                    return null;
                }
            }
            return null;
        });

        Optional<Parcel> result = dialog.showAndWait();
        result.ifPresent(parcel -> {
            admin.addParcel(parcel);
            allParcelList.add(new ParcelData(parcel));
            saveDataToPath();
            refreshTableData();
            updateCountLabel();
            updateStatusLabel("Parcel added successfully");
        });
    }

    private void editParcel(ParcelData parcelData) {
        if (parcelData == null) return;

        // Don't allow editing REGISTERED parcels
        if (parcelData.getStatus().equals("REGISTERED")) {
            showAlert("Cannot Edit", "Registered parcels cannot be edited.");
            return;
        }

        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Edit Parcel");

        // Create a styled container
        VBox container = new VBox(12);
        container.setPadding(new Insets(20));
        container.getStyleClass().add("form-container");

        Label titleLabel = new Label("Edit Parcel ID: " + parcelData.getId());
        titleLabel.getStyleClass().add("settings-title");
        container.getChildren().add(titleLabel);

        // Create grid for form fields
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(10, 0, 10, 0));

        // Store original item type to check if it changed
        String originalItemType = parcelData.getItemType();

        // Create styled form fields with current values pre-filled
        Label itemTypeLabel = new Label("Item Type:");
        itemTypeLabel.getStyleClass().add("form-label");
        TextField itemTypeField = new TextField(parcelData.getItemType());
        itemTypeField.getStyleClass().add("form-input");

        Label lengthLabel = new Label("Length (mm):");
        lengthLabel.getStyleClass().add("form-label");
        TextField lengthField = new TextField(String.valueOf(parcelData.getLength()));
        lengthField.getStyleClass().add("form-input");

        Label widthLabel = new Label("Width (mm):");
        widthLabel.getStyleClass().add("form-label");
        TextField widthField = new TextField(String.valueOf(parcelData.getWidth()));
        widthField.getStyleClass().add("form-input");

        Label heightLabel = new Label("Height (mm):");
        heightLabel.getStyleClass().add("form-label");
        TextField heightField = new TextField(String.valueOf(parcelData.getHeight()));
        heightField.getStyleClass().add("form-input");

        Label weightLabel = new Label("Weight (g):");
        weightLabel.getStyleClass().add("form-label");
        TextField weightField = new TextField(String.valueOf(parcelData.getWeight()));
        weightField.getStyleClass().add("form-input");

        Label statusLabel = new Label("Status:");
        statusLabel.getStyleClass().add("form-label");
        ComboBox<ParcelStatus> statusCombo = new ComboBox<>();
        statusCombo.getStyleClass().add("form-input");

        // Only allow REGISTERED and UNREGISTERED status options
        statusCombo.getItems().addAll(
                ParcelStatus.REGISTERED,
                ParcelStatus.UNREGISTERED
        );
        statusCombo.setValue(ParcelStatus.valueOf(parcelData.getStatus()));

        // Add fields to grid
        grid.add(itemTypeLabel, 0, 0);
        grid.add(itemTypeField, 1, 0);
        grid.add(lengthLabel, 0, 1);
        grid.add(lengthField, 1, 1);
        grid.add(widthLabel, 0, 2);
        grid.add(widthField, 1, 2);
        grid.add(heightLabel, 0, 3);
        grid.add(heightField, 1, 3);
        grid.add(weightLabel, 0, 4);
        grid.add(weightField, 1, 4);
        grid.add(statusLabel, 0, 5);
        grid.add(statusCombo, 1, 5);

        // Set column constraints
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setMinWidth(100);
        col1.setPrefWidth(120);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setMinWidth(200);
        col2.setPrefWidth(220);
        col2.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(col1, col2);

        // Add grid to container
        container.getChildren().add(grid);

        // Add custom buttons
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        // Style the buttons
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.getStyleClass().add("save-button");

        // Add validation on button click before the dialog closes
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                double length = Double.parseDouble(lengthField.getText());
                double width = Double.parseDouble(widthField.getText());
                double height = Double.parseDouble(heightField.getText());
                double weight = Double.parseDouble(weightField.getText());
                String itemType = itemTypeField.getText().trim();
                
                if (itemType.isEmpty()) {
                    showAlert("Error", "Item type cannot be empty.");
                    event.consume(); // Prevent dialog from closing
                    return;
                }
                
                if (length <= 0 || width <= 0 || height <= 0 || weight <= 0) {
                    showAlert("Error", "Dimensions and weight must be positive numbers.");
                    event.consume(); // Prevent dialog from closing
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter valid numeric values for dimensions and weight.");
                event.consume(); // Prevent dialog from closing
                return;
            } catch (Exception e) {
                showAlert("Error", "Please enter valid values for all fields.");
                event.consume(); // Prevent dialog from closing
                return;
            }
        });

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(cancelButtonType);
        cancelButton.getStyleClass().add("cancel-button");

        dialog.getDialogPane().setContent(container);

        // Add stylesheets
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/css/login.css").toExternalForm());
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/css/courier-form.css").toExternalForm());

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    // Get the actual parcel from admin repository
                    Parcel parcel = admin.getAllParcels().get(parcelData.getId());
                    if (parcel != null) {
                        String newItemType = itemTypeField.getText().trim();
                        
                        // Update parcel properties
                        parcel.setItemType(newItemType);
                        parcel.setLength(Double.parseDouble(lengthField.getText()));
                        parcel.setWidth(Double.parseDouble(widthField.getText()));
                        parcel.setHeight(Double.parseDouble(heightField.getText()));
                        parcel.setWeight(Double.parseDouble(weightField.getText()));
                        parcel.setParcelStatus(statusCombo.getValue());

                        // Generate new barcode if item type changed
                        if (!originalItemType.equals(newItemType)) {
                            try {
                                String appDir = System.getProperty("user.dir");
                                String outputDir = appDir + File.separator + "test_barcodes";
                                
                                // Create barcodes directory if it doesn't exist
                                File barcodesDir = new File(outputDir);
                                if (!barcodesDir.exists()) {
                                    barcodesDir.mkdirs();
                                }
                                // cek apakah barcode sudah ada di dalam foldernya
                                File existingBarcode = new File(outputDir + File.separator + parcel.getItemType() + ".png");
                                if (existingBarcode.exists()) {
                                    System.out.println("Barcode already exists for parcel Type: " + parcel.getItemType());
                                } else {
                                    // Generate new barcode and attach to parcel
                                    ParcelService.generateAndAttachBarcode(parcel, outputDir);
                                    System.out.println("New barcode generated for parcel ID: " + parcel.getId()
                                            + " with item type: " + newItemType);
                                }
                            } catch (Exception e) {
                                System.err.println("Failed to generate new barcode: " + e.getMessage());
                                showAlert("Warning", "Parcel updated but failed to generate new barcode: " + e.getMessage());
                            }
                        }

                        // Call updateParcel to ensure repository is updated
                        admin.updateParcel(parcel);

                        // Update ParcelData object for immediate table refresh
                        parcelData.setItemType(newItemType);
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
            saveDataToPath();
            refreshTableData();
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
                saveDataToPath(); // Save changes to XML or JSON based on current format
                refreshTableData(); // This will remove it from view since we filter DELETED
                updateStatusLabel("Parcel marked as deleted successfully");
            }
        }
    }
    
    private void saveDataToPath() {
        try {
            Admin admin = Admin.getInstance();
            DataSaver.saveData(admin.getCurrentPath(),admin.getCurrentExt());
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
    
    // Data model with setters for edit functionality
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
    
    private void showParcelDetails(ParcelData parcelData) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Parcel Details");
        dialog.setHeaderText("Parcel ID: " + parcelData.getId());
        
        VBox contentBox = new VBox(10);
        contentBox.setPadding(new Insets(20));
        contentBox.setStyle("-fx-font-size: 14px;");
        

        Label itemTypeLabel = createDetailLabel("Item Type:", parcelData.getItemType());
        Label dimensionsLabel = createDetailLabel("Dimensions (mm):", 
            String.format("%.1f × %.1f × %.1f", 
                parcelData.getLength(),
                parcelData.getWidth(),
                parcelData.getHeight()
            ));
        Label weightLabel = createDetailLabel("Weight (g):", String.format("%.1f", parcelData.getWeight()));
        Label statusValueLabel = createDetailLabel("Status:", parcelData.getStatus());
        

        String statusStyle;
        switch (parcelData.getStatus()) {
            case "REGISTERED":
                statusStyle = "-fx-text-fill: #166534;"; // Green
                break;
            case "UNREGISTERED":
                statusStyle = "-fx-text-fill: #dc2626;"; // Red
                break;
            default:
                statusStyle = "-fx-text-fill: #374151;"; // Gray
                break;
        }
        

        HBox statusContainer = (HBox) statusValueLabel.getGraphic();
        Label valueLabel = (Label) statusContainer.getChildren().get(1);
        valueLabel.setStyle(statusStyle);
        
        // === Tambah kode untuk load dan display barcode ===
        ImageView barcodeImageView = new ImageView();
        barcodeImageView.setFitWidth(200);
        barcodeImageView.setPreserveRatio(true);

        try {
            // Get the actual parcel from admin repository

            Parcel parcel = admin.getAllParcels().get(parcelData.getId());
            if (parcel != null && parcel.getBarcodePath() != null) {
                // dapatkan path ke dir app
                String appDir = System.getProperty("user.dir");
                File file = new File(appDir + File.separator + parcel.getBarcodePath());
                // print path
                System.out.println("Barcode file path: " + file.getAbsolutePath());
                if (file.exists()) {
                    Image img = new Image(file.toURI().toString());
                    barcodeImageView.setImage(img);
                } else {
                    barcodeImageView.setImage(null); // file tidak ditemukan
                }
            }
        } catch (Exception e) {
            barcodeImageView.setImage(null);
            System.err.println("Gagal load barcode: " + e.getMessage());
        }

        Label barcodeLabel = new Label("Barcode:");
        barcodeLabel.setStyle("-fx-font-weight: bold;");

        contentBox.getChildren().addAll(
            itemTypeLabel,
            dimensionsLabel,
            weightLabel,
            statusValueLabel,
            barcodeLabel,
            barcodeImageView
        );

        dialog.getDialogPane().setContent(contentBox);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        
        dialog.getDialogPane().setStyle("-fx-background-color: white;");
        
        dialog.showAndWait();
    }
    
    private Label createDetailLabel(String label, String value) {
        HBox container = new HBox(10);
        Label labelNode = new Label(label);
        Label valueNode = new Label(value);
        
        labelNode.setStyle("-fx-font-weight: bold;");
        valueNode.getStyleClass().add("value-label");
        
        container.getChildren().addAll(labelNode, valueNode);
        container.setAlignment(Pos.CENTER_LEFT);
        return new Label("", container);
    }

    private void toggleScanner() {
        if (scanner != null) {
            if (!scanner.isScanning()) {
                scanner.start();
                scannerToggleButton.setText("Stop Scanner");
                scannerToggleButton.getStyleClass().add("scanner-active");
            } else {
                scanner.stop();
                scannerToggleButton.setText("Start Scanner");
                scannerToggleButton.getStyleClass().remove("scanner-active");
            }
        }
    }
}