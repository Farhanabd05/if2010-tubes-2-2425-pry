package com.labpro.Plugin;

import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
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
        trackEvent("Plugin Executed");
        System.out.println("Analytics plugin executed successfully.");
    }
    
    @Override
    public boolean hasUI() {
        return true;
    }
    
    @Override
    public Node createUI() {
        System.out.println("Creating UI for Analytics plugin...");
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));
        
        Label title = new Label("Analytics Dashboard");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // Create a sample bar chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Months");
        yAxis.setLabel("Shipments");
        
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Monthly Shipment Statistics");
        barChart.setPrefHeight(400);
        
        // Sample data - in a real implementation, you'd get this from your data source
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Shipments");
        series.getData().add(new XYChart.Data<>("Jan", 23));
        series.getData().add(new XYChart.Data<>("Feb", 45));
        series.getData().add(new XYChart.Data<>("Mar", 67));
        series.getData().add(new XYChart.Data<>("Apr", 34));
        series.getData().add(new XYChart.Data<>("May", 78));
        series.getData().add(new XYChart.Data<>("Jun", 56));
        
        barChart.getData().add(series);
        
        container.getChildren().addAll(title, barChart);
        
        return container;
    }

    private void trackEvent(String eventName) {
        // Logic to track an event
        System.out.println("Tracking event: " + eventName);
    }
    
}
