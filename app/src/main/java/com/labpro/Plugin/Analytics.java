package com.labpro.Plugin;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EventListener;
import java.util.Map;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.Logistic.GenericRepository;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.ShipmentRepository;

import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.geometry.Insets;

public class Analytics implements IPlugin {

    @Override
    public String getName() {
        return "Analytics";
    }

    @Override
    public String getDescription() {
        return "This plugin provides analytics capabilities with interactive charts.";
    }

    @Override
    public void execute() {
        System.out.println("Executing Analytics plugin...");
        // Add your analytics logic here
        System.out.println("Analytics plugin executed successfully.");
    }
    
    @Override
    public boolean hasUI() {
        return true;
    }
    
    @Override
    public Node createUI(Map<String, Object> props) {
        System.out.println("Creating UI for Analytics plugin...");
        
        
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        HBox optionsBox = new HBox(10);
        optionsBox.setPadding(new Insets(10));
        ComboBox<String> category = new ComboBox<>();
        category.getItems().addAll("Shipments", "Couriers", "Parcels");
        category.setValue("Shipments");
        optionsBox.getChildren().add(category);

        ComboBox<String> timeRange = new ComboBox<>();
        timeRange.getItems().addAll("Last 7 Days", "Last 30 Days", "Last 90 Days","All Time");
        timeRange.setValue("All Time");

        optionsBox.getChildren().add(timeRange);
        container.getChildren().add(optionsBox);
        
        Label title = new Label("Analytics Dashboard");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        javafx.event.EventHandler<javafx.event.ActionEvent> timeRangeListener = e -> {
            String selectedRange = timeRange.getValue();
            LocalDateTime endDate = null;
            switch (selectedRange) {
                case "Last 7 Days":
                    endDate = LocalDateTime.now().minusDays(7);
                    break;
                case "Last 30 Days":
                    endDate = LocalDateTime.now().minusDays(30);
                    break;
                case "Last 90 Days":
                    endDate = LocalDateTime.now().minusDays(90);
                    break;
                case "All Time":
                    endDate = null; // No filter
                    break;
            }
            PieChart pieChart = shippingStatusChart(endDate);
            
            // Replace the chart at index 2 (0=optionsBox, 1=title, 2=chart)
            if (container.getChildren().size() > 2) {
                container.getChildren().set(2, pieChart);
            } else {
                container.getChildren().add(pieChart);
            }
        };
        timeRange.setOnAction(timeRangeListener);
        
        // Add initial chart
        container.getChildren().add(title);
        PieChart initialChart = shippingStatusChart(null); // Show all data initially
        container.getChildren().add(initialChart);
        
        return container;
    }

    private PieChart shippingStatusChart(LocalDateTime endDate) {
        // Logic to track an event
        System.out.println("Creating shipping status chart...");
        ShipmentRepository shipRepo = Admin.getInstance().getAllShipments();
        Collection<Shipment> shipments = shipRepo.getAll().values();
        int[] statusCounts = new int[6];
        for (Shipment shipment : shipments) {
            if (endDate != null && shipment.getDateCreation().isBefore(endDate)) {
                continue; // Skip shipments older than the endDate
            }
            switch (shipment.getShipmentStatus()) {
                case MENUNGGU_KONFIRMASI:
                    statusCounts[0]++;
                    break;
                case DIPROSES:
                    statusCounts[1]++;
                    break;
                case MENUNGGU_KURIR:
                    statusCounts[2]++;
                    break;
                case DIKIRIM:
                    statusCounts[3]++;
                    break;
                case TIBA_DI_TUJUAN:
                    statusCounts[4]++;
                    break;
                case GAGAL:
                    statusCounts[5]++;
                    break;
            }
        }
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        pieChartData.add(new PieChart.Data("Menunggu Konfirmasi", statusCounts[0]));
        pieChartData.add(new PieChart.Data("Diproses", statusCounts[1]));
        pieChartData.add(new PieChart.Data("Menunggu Kurir", statusCounts[2]));
        pieChartData.add(new PieChart.Data("Dikirim", statusCounts[3]));
        pieChartData.add(new PieChart.Data("Tiba di Tujuan", statusCounts[4]));
        pieChartData.add(new PieChart.Data("Gagal", statusCounts[5]));
        PieChart pieChart = new PieChart(pieChartData);
        pieChart.setTitle("Shipping Status Distribution" + (endDate != null ? " (Until " + endDate.toLocalDate() + ")" : ""));
        pieChart.setLegendVisible(true);
        return pieChart;
    }
    
}
