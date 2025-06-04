package com.labpro.Controller;

import com.labpro.Admin.Admin;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ShipmentType;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tahap 1: Kasaran GUI untuk menampilkan semua data Shipment
 * - Memanggil data yang sudah diload oleh DataLoader (via Admin)
 * - Menampilkan TableView dengan atribut dasar Shipment
 */
public class ShipmentController extends Application {

    private TableView<Shipment> tableView;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Daftar Pengiriman (Shipment)");

        // Buat TableView dan kolom-kolomnya
        tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Kolom ID (property "id")
        TableColumn<Shipment, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        // Kolom Resi Number (property "resiNumber")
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

        // Kolom DateCreation (property "dateCreation")
        TableColumn<Shipment, LocalDateTime> colDateCreation = new TableColumn<>("Tanggal Buat");
        colDateCreation.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));

        // Kolom DateUpdate (property "dateUpdate")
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

        // Tambahkan semua kolom ke tableView
        tableView.getColumns().addAll(
                colId, colResi, colDestination, colType, colStatus,
                colDateCreation, colDateUpdate,
                colSenderName, colSenderPhone, colReceiverName, colReceiverPhone
        );

        // Muat data Shipment dari Admin
        Map<Integer, Shipment> allShipments = Admin.getInstance().getAllShipments().getAll();
        ObservableList<Shipment> dataList = FXCollections.observableArrayList(allShipments.values());
        tableView.setItems(dataList);

        // Layout: gunakan BorderPane
        BorderPane root = new BorderPane();
        root.setCenter(tableView);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 1000, 500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Testing sederhana untuk memastikan data Shipment berhasil di-load dan ditampilkan.
     * Langkah:
     * 1. Bersihkan semua shipment jika ada.
     * 2. Tambahkan 2 Shipment dummy.
     * 3. Pastikan koleksi tidak kosong.
     */
    public static boolean testLoadAndDisplay() {
        Admin admin = Admin.getInstance();
        // Kosongkan repository
        admin.clearAllShipments();

        // Buat daftar Parcel dan Log minimal (bisa kosong untuk testing kasaran ini)
        List<com.labpro.Logistic.Parcel> dummyParcels = new ArrayList<>();
        List<com.labpro.Logistic.ShipmentLog> dummyLogs = new ArrayList<>();

        // Tambah 2 Shipment dummy
        Shipment s1 = new Shipment(
                "Jakarta",
                ShipmentType.DOMESTIC,
                ShipmentStatus.MENUNGGU_KONFIRMASI,
                "John Doe",
                "081234567890",
                "Jane Roe",
                "089876543210",
                dummyParcels,
                dummyLogs
        );
        // Buat jeda 1 detik agar dateCreation berbeda
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}

        Shipment s2 = new Shipment(
                "Bandung",
                ShipmentType.DOMESTIC,
                ShipmentStatus.DIPROSES,
                "Alice",
                "082233445566",
                "Bob",
                "083344556677",
                dummyParcels,
                dummyLogs
        );

        admin.addShipment(s1);
        admin.addShipment(s2);

        // Periksa ukuran koleksi
        int size = admin.getAllShipments().getAll().size();
        assert size == 2 : "Seharusnya ada 2 shipment, tapi ditemukan " + size;
        return true;
    }

    /**
     * Method ini dipanggil setelah login Admin berhasil,
     * misalnya: new ShipmentController().start(new Stage());
     */
    public static void show() {
        Application.launch(ShipmentController.class);
    }

    public static void main(String[] args) {
        // Jalankan test sebelum membuka GUI
        assert testLoadAndDisplay() : "Test Load & Display gagal!";
        Application.launch(ShipmentController.class, args);
    }
}
