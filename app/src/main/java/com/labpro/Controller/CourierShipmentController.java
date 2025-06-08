package com.labpro.Controller;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.DataLoaderSaver.DataSaver;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Notification.NotificationService;
import com.labpro.Notification.ShipmentUpdateListener;
import com.labpro.Notification.CourierNotification;
import com.labpro.Notification.NotificationManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.*;
import java.util.ResourceBundle;

public class CourierShipmentController implements Initializable, ShipmentUpdateListener {

    @FXML private MenuButton avatarMenuButton;
    @FXML private TableView<Shipment> shipmentsTable;
    @FXML private TableColumn<Shipment,String> noResiColumn;
    @FXML private TableColumn<Shipment,String> penerimaColumn;
    @FXML private TableColumn<Shipment,String> alamatColumn;
    @FXML private TableColumn<Shipment,ShipmentStatus> statusColumn;
    @FXML private TableColumn<Shipment,Void> actionColumn;
    @FXML private TableColumn<Shipment,Void> saveColumn;
    @FXML private Pagination pagination;
    @FXML private Label menungguLabel, diprosesLabel, menungguKurirLabel, dikirimLabel, tibaDiTujuanLabel, gagalLabel, pageInfoLabel;

    private final ObservableList<Shipment> shipmentList = FXCollections.observableArrayList();
    private final ObservableList<Shipment> currentPageData = FXCollections.observableArrayList();
    private static final int ROWS_PER_PAGE = 15;
    private Courier loggedCourier;
    private NotificationManager notificationManager;

    private static final Map<ShipmentStatus,List<ShipmentStatus>> ALLOWED_TRANSITIONS = Map.of(
            ShipmentStatus.MENUNGGU_KONFIRMASI, List.of(ShipmentStatus.DIPROSES, ShipmentStatus.GAGAL),
            ShipmentStatus.DIPROSES,          List.of(ShipmentStatus.MENUNGGU_KURIR, ShipmentStatus.GAGAL),
            ShipmentStatus.MENUNGGU_KURIR,    List.of(ShipmentStatus.DIKIRIM, ShipmentStatus.GAGAL),
            ShipmentStatus.DIKIRIM,           List.of(ShipmentStatus.TIBA_DI_TUJUAN, ShipmentStatus.GAGAL)
    );

    public static void showForCourier(Courier c) {
        try {
            FXMLLoader loader = new FXMLLoader(CourierShipmentController.class.getResource("/fxml/couriershipment.fxml"));
            Parent root = loader.load();
            CourierShipmentController ctrl = loader.getController();
            Stage stage = new Stage();
            stage.setTitle("Courier Shipment Management");
            stage.setScene(new Scene(root, 1000, 600));
            // Set on shown handler to initialize after the window is visible
            stage.setOnShown(e -> ctrl.initForCourier(c, stage));

            stage.setOnCloseRequest(e -> ctrl.cleanup());

            stage.show();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        shipmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        noResiColumn.setCellValueFactory(new PropertyValueFactory<>("resiNumber"));
        penerimaColumn.setCellValueFactory(new PropertyValueFactory<>("receiverName"));
        alamatColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("shipmentStatus"));

        setupStatusColumn();
        setupActionColumn();
        setupActionSaveColumn();
        setupPagination();
        shipmentsTable.setItems(currentPageData);
    }

    public void initForCourier(Courier c, Stage stage) {
        loggedCourier = c;

        // Initialize notification manager immediately instead of using Platform.runLater
        notificationManager = NotificationManager.getInstance(stage);

//        // Add a debug notification to test if the system works
//        notificationManager.addNotification(new CourierNotification(
//                loggedCourier.getId(), -1, "Debug: Testing notification system"
//        ));

        NotificationService.addListener(this);

        setupAvatarMenu();
        avatarMenuButton.setText(c.getName());

        shipmentList.setAll(Admin.getInstance()
                .getAllShipments()
                .getShipmentsByCourierId(c.getId()));

        Platform.runLater(this::checkForPendingNotifications);

        updateStatusCounters();
        setupPagination();
        shipmentsTable.refresh();
    }

    @Override
    public void onShipmentUpdated(Shipment shipment) {
        if (shipment.getCourier() != null &&
                Objects.equals(shipment.getCourier().getId(), loggedCourier.getId()) &&
                shipment.getShipmentStatus() == ShipmentStatus.MENUNGGU_KONFIRMASI) {

            // Build notification with courier ID and shipment ID
            CourierNotification notif = new CourierNotification(
                    loggedCourier.getId(),
                    shipment.getId(),
                    "New shipment waiting for confirmation: " + shipment.getResiNumber()
            );

            if (notificationManager != null) {
                notificationManager.addNotification(notif);
            } else {
                System.err.println("NotificationManager is null");
            }
        }
    }

    public void cleanup() {
        // Remove this controller from the list of listeners
        NotificationService.removeListener(this);

        // Clear all pending notifications for this courier from the NotificationManager
        if (notificationManager != null && loggedCourier != null) {
            System.out.println("Cleaning up notifications for courier ID: " + loggedCourier.getId());
            notificationManager.clearNotificationsForCourier(loggedCourier.getId());
        }
    }

    public static void resetNotificationState() {
        if (NotificationManager.getInstance(null) != null) {
            NotificationManager.getInstance(null).resetProcessedNotifications();
        }
    }

    private void setupAvatarMenu() {
        // menu item
        MenuItem profileItem = new MenuItem("Profil");
        profileItem.setOnAction(this::handleProfile);
        MenuItem logoutItem  = new MenuItem("Logout");
        logoutItem.setOnAction(this::handleLogout);
        avatarMenuButton.getItems().setAll(profileItem, logoutItem);

        // gambar & nama
        ImageView iv = new ImageView(getCourierAvatar(loggedCourier, 24));
        iv.setFitWidth(24);
        iv.setFitHeight(24);
        iv.setPreserveRatio(true);
        iv.setClip(new Circle(12, 12, 12));   // bulat

        avatarMenuButton.setGraphic(iv);
        avatarMenuButton.setText(loggedCourier.getName());
    }

    private Image getCourierAvatar(Courier c, double size) {

        /* default resource berdasar gender */
		String res;
		switch (c.getGender()) {
			case MALE:
				res = "/img/male.png";
				break;
			case FEMALE:
				res = "/img/female.png";
				break;
			default:
				res = "/img/neutral.png";
				break;
		}

        if (c.getPhotoPath() != null &&
                !c.getPhotoPath().isBlank() &&
                !c.getPhotoPath().equalsIgnoreCase("null"))
        {
            try {
                String path = c.getPhotoPath();
                if (!path.startsWith("file:") && !path.startsWith("http"))
                    path = "file:" + path;
                Image img = new Image(path, size, size, true, true);
                if (!img.isError()) return img;
            } catch (Exception ignore) {
                // fallback to default if error occure
            }
        }

        URL url = CourierShipmentController.class.getResource(res);
        return (url != null)
                ? new Image(url.toString(), size, size, true, true)
                : new Image("file:", size, size, true, true);
    }

    @FXML
    private void handleProfile(ActionEvent e) {
        try {
            FXMLLoader fx = new FXMLLoader(getClass().getResource("/fxml/profile_dialog.fxml"));
            Parent root = fx.load();
            // set css
            root.getStylesheets().add(getClass().getResource("/css/profile.css").toExternalForm());
            ProfileDialogController pc = fx.getController();
            pc.setCourier(loggedCourier);

            Stage st = new Stage();
            st.setTitle("Profil Kurir");
            st.setScene(new Scene(root));
            st.initOwner(avatarMenuButton.getScene().getWindow());
            st.setResizable(false);
            st.showAndWait();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    // Add this method to update the page info label
    private void updatePageInfoLabel(int pageIndex) {
        int totalPages = pagination.getPageCount();
        pageInfoLabel.setText(String.format("Showing page %d of %d", pageIndex + 1, totalPages));
    }

    private void setupStatusColumn() {
        statusColumn.setCellFactory(col -> new TableCell<>() {
            private final Label badge = new Label();
            @Override protected void updateItem(ShipmentStatus st, boolean empty) {
                super.updateItem(st, empty);
                if (empty || st == null) { setGraphic(null); return; }
                badge.setText(st.toString());
                badge.setStyle(badgeStyle(st));
                setGraphic(badge);
            }
        });
    }
    private String badgeStyle(ShipmentStatus st) {
        switch (st) {
            case MENUNGGU_KONFIRMASI: return css("#6C757D");
            case DIPROSES: return css("#007BFF");
            case MENUNGGU_KURIR: return css("#FFC107");
            case DIKIRIM: return css("#17A2B8");
            case TIBA_DI_TUJUAN: return css("#28A745");
            case GAGAL: return css("#DC3545");
            default: return css("#6C757D"); // fallback color
        }
    }
    private String css(String bg) {
        return "-fx-background-color:" + bg + ";-fx-text-fill:white;-fx-padding:3 6 3 6;-fx-background-radius:4;";
    }

    private void setupActionColumn() {
        actionColumn.setCellFactory(col -> new TableCell<>() {

            private final ComboBox<String> cb = new ComboBox<>();
            { cb.setPrefWidth(160); cb.setPromptText("Pilih…"); }

            @Override protected void updateItem(Void u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || rowEmpty()) { setGraphic(null); return; }

                Shipment s = getRowShipment();
                List<ShipmentStatus> opts = ALLOWED_TRANSITIONS
                        .getOrDefault(s.getShipmentStatus(), Collections.emptyList());

                /* ubah label jika asal status MENUNGGU_KONFIRMASI */
                List<String> labels = new ArrayList<>();
                for (ShipmentStatus st : opts) {
                    if (s.getShipmentStatus() == ShipmentStatus.MENUNGGU_KONFIRMASI
                            && st == ShipmentStatus.DIPROSES) {
                        labels.add("ACCEPT");                 // tampil “ACCEPT”
                    } else {
                        labels.add(st.toString());
                    }
                }
                cb.getItems().setAll(labels);
                cb.setDisable(labels.isEmpty());
                cb.setValue(null);
                getTableRow().getProperties().put("statusComboBox", cb);
                setGraphic(cb);
            }

            private boolean rowEmpty() { return getTableRow() == null || getTableRow().getItem() == null; }
            private Shipment getRowShipment() { return (Shipment) getTableRow().getItem(); }
        });
    }

    private void setupActionSaveColumn() {
        saveColumn.setCellFactory(col -> new TableCell<>() {
            private final Button saveBtn = new Button("Simpan");
            private final Button deleteBtn = new Button("Hapus");
            {
                saveBtn.setOnAction(e -> onSave());
                deleteBtn.setOnAction(e -> onDelete());
            }
            @Override protected void updateItem(Void u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || rowEmpty()) { setGraphic(null); return; }
                Shipment s = getRowShipment();
                setGraphic(s.getShipmentStatus() == ShipmentStatus.GAGAL ? deleteBtn : saveBtn);
            }
            private void onSave() {
                if (rowEmpty()) return;

                Shipment s  = getRowShipment();
                ComboBox<?> cb = (ComboBox<?>) getTableRow().getProperties().get("statusComboBox");
                if (cb == null || cb.getValue() == null) return;

                String sel = cb.getValue().toString();
                ShipmentStatus chosen;

                if ("ACCEPT".equals(sel)) {
                    chosen = ShipmentStatus.DIPROSES;        // map label → status
                } else {
                    chosen = ShipmentStatus.valueOf(sel);
                }

                if (chosen == ShipmentStatus.GAGAL) s.unsetCourier();
                s.setShipmentStatus(chosen);

                Admin.getInstance().updateShipment(s);
                refreshRowAndPage();
                updateStatusCounters();
                DataSaver.saveData(Admin.getInstance().getCurrentPath(), Admin.getInstance().getCurrentExt());
            }
            private void onDelete() {
                if (rowEmpty()) return;
                Shipment s = getRowShipment();
                shipmentList.remove(s);
                currentPageData.remove(s);
                setupPagination();
                refreshRowAndPage();
                updateStatusCounters();
                DataSaver.saveData(Admin.getInstance().getCurrentPath(), Admin.getInstance().getCurrentExt());
            }
            private boolean rowEmpty() { return getTableRow() == null || getTableRow().getItem() == null; }
            private Shipment getRowShipment() { return (Shipment) getTableRow().getItem(); }
            private void refreshRowAndPage() { shipmentsTable.refresh(); updateCurrentPageData(); }
        });
    }

    private void setupPagination() {
        int pages = (int) Math.ceil((double) shipmentList.size() / ROWS_PER_PAGE);
        pagination.setPageCount(Math.max(1, pages));
        pagination.setPageFactory(i -> { updatePage(i); return new Label(); });
        updatePageInfoLabel(pagination.getCurrentPageIndex());
        updatePage(0);
    }
    private void updatePage(int idx) {
        int from = idx * ROWS_PER_PAGE, to = Math.min(from + ROWS_PER_PAGE, shipmentList.size());
        updatePageInfoLabel(pagination.getCurrentPageIndex());
        currentPageData.setAll(shipmentList.subList(from, to));
    }
    private void updateCurrentPageData() { updatePage(pagination.getCurrentPageIndex()); }


    @FXML
    private void handleLogout(ActionEvent e) {
        cleanup();
        ((Stage) shipmentsTable.getScene().getWindow()).close();
        try { new LoginController().showRoleSelection(new Stage()); }
        catch (Exception ex) { ex.printStackTrace(); }
    }

    private void updateStatusCounters() {
        long menunggu = shipmentList.stream()
                .filter(s -> s.getShipmentStatus() == ShipmentStatus.MENUNGGU_KONFIRMASI)
                .count();

        long diproses = shipmentList.stream()
                .filter(s -> s.getShipmentStatus() == ShipmentStatus.DIPROSES)
                .count();

        long menungguKurir = shipmentList.stream()
                .filter(s -> s.getShipmentStatus() == ShipmentStatus.MENUNGGU_KURIR)
                .count();

        long dikirim = shipmentList.stream()
                .filter(s -> s.getShipmentStatus() == ShipmentStatus.DIKIRIM)
                .count();

        long tibaDiTujuan = shipmentList.stream()
                .filter(s -> s.getShipmentStatus() == ShipmentStatus.TIBA_DI_TUJUAN)
                .count();

        long gagal = shipmentList.stream()
                .filter(s -> s.getShipmentStatus() == ShipmentStatus.GAGAL)
                .count();

        menungguLabel.setText(String.valueOf(menunggu));
        diprosesLabel.setText(String.valueOf(diproses));
        menungguKurirLabel.setText(String.valueOf(menungguKurir));
        dikirimLabel.setText(String.valueOf(dikirim));
        tibaDiTujuanLabel.setText(String.valueOf(tibaDiTujuan));
        gagalLabel.setText(String.valueOf(gagal));
    }

    // Modify the checkForPendingNotifications method
    private void checkForPendingNotifications() {
        for (Shipment shipment : shipmentList) {
            if (shipment.getShipmentStatus() == ShipmentStatus.MENUNGGU_KONFIRMASI) {
                System.out.println("checkPendingNotifications");
                // Create and show notification for pending shipments
                CourierNotification notification = new CourierNotification(
                        loggedCourier.getId(),
                        shipment.getId(),
                        "New shipment waiting for confirmation: " + shipment.getResiNumber()
                );

                if (notificationManager != null) {
                    notificationManager.addNotification(notification);
                } else {
                    System.err.println("NotificationManager is null when checking for pending notifications");
                }
            }
        }
    }
}
