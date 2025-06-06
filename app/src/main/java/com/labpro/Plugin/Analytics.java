package com.labpro.Plugin;
import java.util.ArrayList;
import java.util.Collection;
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
import javafx.scene.layout.VBox;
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
        
        Label title = new Label("Analytics Dashboard");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        
        PieChart pieChart = shippingStatusChart();
        
        container.getChildren().addAll(title, pieChart);
        
        return container;
    }

    private PieChart shippingStatusChart() {
        // Logic to track an event
        System.out.println("Creating shipping status chart...");
        ShipmentRepository shipRepo = Admin.getInstance().getAllShipments();
        Collection<Shipment> shipments = shipRepo.getAll().values();
        int[] statusCounts = new int[6];
        for (Shipment shipment : shipments) {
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
        pieChart.setTitle("Shipping Status Distribution");
        pieChart.setLegendVisible(true);
        return pieChart;
    }
    
}
