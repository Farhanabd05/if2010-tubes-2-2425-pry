package com.labpro.Plugin;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.Logistic.GenericRepository;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ParcelStatus;
import com.labpro.Logistic.ShipmentRepository;

import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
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
    
    String category = "Shipments";
    String field = "status"; // Default field to filter by
    LocalDateTime endDate = null; // Default to no filter
    @Override
    public Node createUI(Map<String, Object> props) {
        System.out.println("Creating UI for Analytics plugin...");
        
        
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));

        HBox optionsBox = new HBox(10);
        optionsBox.setPadding(new Insets(10));
        ComboBox<String> category = new ComboBox<>();
        category.getItems().addAll("Shipments", "Parcels");
        category.setValue("Shipments");
        optionsBox.getChildren().add(category);

        category.setOnAction(e -> {
            this.category = category.getValue();
            System.out.println("Category changed to: " + this.category);
            // Refresh the chart based on the new category
            PieChart pieChart = refreshChart();
            if (container.getChildren().size() > 2) {
                container.getChildren().set(2, pieChart);
            } else {
                container.getChildren().add(pieChart);
            }
        });
        ComboBox<String> fieldSelector = new ComboBox<>();
        fieldSelector.getItems().addAll("status", "type");
        fieldSelector.setValue("status");
        optionsBox.getChildren().add(fieldSelector);

        fieldSelector.setOnAction(e -> {
            this.field = fieldSelector.getValue();
            System.out.println("Field changed to: " + this.field);
            // Refresh the chart based on the new field
            PieChart pieChart = refreshChart();
            if (container.getChildren().size() > 2) {
                container.getChildren().set(2, pieChart);
            } else {
                container.getChildren().add(pieChart);
            }
        });

        ComboBox<String> timeRange = new ComboBox<>();
        timeRange.getItems().addAll("Last 7 Days", "Last 30 Days", "Last 90 Days","All Time");
        timeRange.setValue("All Time");

        optionsBox.getChildren().add(timeRange);
        container.getChildren().add(optionsBox);
        
        Label title = new Label("Analytics Dashboard");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        EventHandler<ActionEvent> timeRangeListener = e -> {
            String selectedRange = timeRange.getValue();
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
            PieChart pieChart = refreshChart();
            
            // Replace the chart at index 2 (0=optionsBox, 1=title, 2=chart)
            if (container.getChildren().size() > 2) {
                container.getChildren().set(2, pieChart);
            } else {
                container.getChildren().add(pieChart);
            }
        };
        timeRange.setOnAction(timeRangeListener);
        
        // Add initial chart (Shipments by default)
        container.getChildren().add(title);
        PieChart initialChart = shippingStatusChart(null);
        container.getChildren().add(initialChart);
        
        return container;
    }
    private PieChart refreshChart(){
        if(category.equals("Shipments")) {
            if(field.equals("status")) {
                System.out.println("Creating shipment status chart...");
                return shippingStatusChart(endDate);

            } else if(field.equals("type")) {
                System.out.println("Creating shipment type chart...");
                return shipmentTypeChart(endDate);
            }
        } else if (category.equals("Parcels")) {
            System.out.println("Creating parcel chart...");
            if (field.equals("status")) {
                System.out.println("Creating parcel status chart...");
                return parcelStatusChart(endDate);

            } else if(field.equals("type")){
                return parcelTypeChart(endDate);
            }
        }
        return null; 
    }
    private PieChart parcelStatusChart(LocalDateTime endDate) {
        System.out.println("Creating parcel status chart...");
        Collection<Shipment> shipments = Admin.getInstance().getAllShipments().getAll().values();
        Collection<Shipment> filteredShipments = shipments.stream()
            .filter(shipment -> endDate == null || !shipment.getDateCreation().isBefore(endDate))
            .toList();
        Collection<Parcel> parcels = filteredShipments.stream()
            .flatMap(shipment -> shipment.getParcels().stream())
            .toList();
        int[] statusCounts = new int[4];
        for (Parcel parcel : parcels) {
            switch (parcel.getParcelStatus()) {
                case UNREGISTERED:
                    statusCounts[0]++;
                    break;
                case REGISTERED:
                    statusCounts[1]++;
                    break;
                case DELETED:
                    statusCounts[2]++;
                    break;
            }
        }
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        pieChartData.add(new PieChart.Data("Unregistered", statusCounts[0]));
        pieChartData.add(new PieChart.Data("Registered", statusCounts[1]));
        pieChartData.add(new PieChart.Data("Deleted", statusCounts[2]));
        PieChart pieChart = new PieChart(pieChartData);
        pieChart.setTitle("Parcel Status Distribution" + (endDate != null ? " (Until " + endDate.toLocalDate() + ")" : ""));
        pieChart.setLegendVisible(true);
        return pieChart;
    }

    private PieChart parcelTypeChart(LocalDateTime endDate) {
        System.out.println("Creating parcel type chart...");
        Collection<Shipment> shipments = Admin.getInstance().getAllShipments().getAll().values();
        Collection<Shipment> filteredShipments = shipments.stream()
            .filter(shipment -> endDate == null || !shipment.getDateCreation().isBefore(endDate))
            .toList();
        Collection<Parcel> parcels = filteredShipments.stream()
            .flatMap(shipment -> shipment.getParcels().stream())
            .toList();
        HashMap<String, Integer> typeCounts = new HashMap<>();
        for (Parcel parcel : parcels) {
            typeCounts.put(parcel.getItemType(), typeCounts.getOrDefault(parcel.getItemType(), 0) + 1);
        }
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        for (Map.Entry<String, Integer> entry : typeCounts.entrySet()) {
            pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }
        
        PieChart pieChart = new PieChart(pieChartData);
        pieChart.setTitle("Parcel Type Distribution" + (endDate != null ? " (Until " + endDate.toLocalDate() + ")" : ""));
        pieChart.setLegendVisible(true);
        return pieChart;
    }

    private PieChart shipmentTypeChart(LocalDateTime endDate) {
        System.out.println("Creating shipment type chart...");
        ShipmentRepository shipRepo = Admin.getInstance().getAllShipments();
        Collection<Shipment> shipments = shipRepo.getAll().values();
        int[] typeCounts = new int[2]; // Assuming 3 types: REGULAR, EXPRESS, INTERNATIONAL
        for (Shipment shipment : shipments) {
            if (endDate != null && shipment.getDateCreation().isBefore(endDate)) {
                continue; 
            }
            switch (shipment.getShipmentType()) {
                case DOMESTIC:
                    typeCounts[0]++;
                    break;
                case INTERNATIONAL:
                    typeCounts[1]++;
                    break;
            }
        }
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        pieChartData.add(new PieChart.Data("Regular", typeCounts[0]));
        pieChartData.add(new PieChart.Data("International", typeCounts[1]));
        PieChart pieChart = new PieChart(pieChartData);
        pieChart.setTitle("Shipment Type Distribution" + (endDate != null ? " (Until " + endDate.toLocalDate() + ")" : ""));
        pieChart.setLegendVisible(true);
        return pieChart;
    }

    private PieChart shippingStatusChart(LocalDateTime endDate) {
        System.out.println("Creating shipping status chart...");
        ShipmentRepository shipRepo = Admin.getInstance().getAllShipments();
        Collection<Shipment> shipments = shipRepo.getAll().values();
        int[] statusCounts = new int[6];
        for (Shipment shipment : shipments) {
            if (endDate != null && shipment.getDateCreation().isBefore(endDate)) {
                continue; 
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
