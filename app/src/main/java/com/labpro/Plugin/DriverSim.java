package com.labpro.Plugin;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.DataLoaderSaver.DataSaver;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ShipmentStatus;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class DriverSim implements IPlugin, UIPlugin {
    private StringProperty logProperty;
    private TextArea logArea; // Reference to the UI component
    
    public DriverSim() {
        logProperty = new SimpleStringProperty("");
        System.out.println("DriverSim plugin initialized.");
    }

    private void appendToLog(String message) {
        String currentLog = logProperty.get();
        logProperty.set(currentLog + message + "\n");
    }

    @Override
    public String getName() {
        return "DriverSim";
    }

    @Override
    public String getDescription() {
        return "Simulates a driver for testing purposes.";
    }


    Thread simulationThread;
    @Override
    public void execute() {
        // Implementation of the driver simulation logic
        System.out.println("Executing DriverSim...");
        if (simulationThread != null && simulationThread.isAlive()) {
            System.out.println("DriverSim is already running.");
            return; // Prevent starting a new thread if one is already running
        }
        appendToLog("DriverSim is starting...");
        simulationThread = new Thread(() -> {
            try {
                while (true) {
                    long sleepTime = (long) (Math.random() * 5000 + 1000); // Sleep between 1 to 6 seconds
                    int randShipmentCount = (int) (Math.random() * 3 + 1); // Randomly choose to process 1 to 3 shipments
                    System.out.println("DriverSim is running... (sleeping for " + sleepTime + " ms)");
                    Thread.sleep(sleepTime);
                    // Simulate some driver action here
                    Collection<Shipment> unassignedShipments = Admin.getInstance().getAllShipments().getAll().values().stream()
                            .filter(shipment -> shipment.getCourier() == null)
                            .limit(randShipmentCount)
                            .collect(Collectors.toList());
                    Collection<Courier> couriers = Admin.getInstance().getAllCouriers().getAll().values();
                    if (!unassignedShipments.isEmpty()) {
                        for (Shipment shipment : unassignedShipments){
                            int randomCourierIndex = (int) (Math.random() * couriers.size());
                            Courier courier = couriers.stream()
                                    .filter(c -> c.getId() == randomCourierIndex)
                                    .findAny()
                                    .orElse(couriers.stream().findFirst().orElse(null));
                            if (courier != null) {
                                shipment.setCourier(courier);
                                shipment.setShipmentStatus(ShipmentStatus.DIKIRIM);
                                Admin.getInstance().updateShipment(shipment);
                                DataSaver.saveData(Admin.getInstance().getCurrentPath(), Admin.getInstance().getCurrentExt());
                                appendToLog("Assigned shipment " + shipment.getId() + " to courier " + courier.getName());
                                System.out.println("Assigned shipment " + shipment.getId() + " to courier " + courier.getName());
                            } else {
                                System.out.println("No available courier to assign to shipment " + shipment.getId());
                        }
                    }
                    System.out.println("DriverSim action executed.");

                }else{
                        System.out.println("No unassigned shipments available.");
                        appendToLog("No unassigned shipments available.");
                }
            }
            } catch (InterruptedException e) {
                System.err.println("DriverSim interrupted: " + e.getMessage());
                appendToLog("DriverSim interrupted: ");
            }
        });
        simulationThread.start();
    }

    private void stop() {
        // Logic to stop the driver simulation
        if (simulationThread != null && simulationThread.isAlive()) {
            simulationThread.interrupt();
            System.out.println("DriverSim stopped.");
            appendToLog("DriverSim has been stopped.");
        } else {
            System.out.println("DriverSim is not running.");
        }
        System.out.println("DriverSim stopped.");
    }

    @Override
    public boolean hasUI() {
        // This plugin does not have a UI
        return true;
    }

    @Override
    public Node createUI(Map<String, Object> props) {
        // Create and return the UI for the driver simulation
        VBox container = new VBox();
        container.setSpacing(10);
        container.setStyle("-fx-padding: 10; -fx-background-color: #f0f0f0;");
        Label titleLabel = new Label("Driver Simulation");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        container.getChildren().add(titleLabel);
        HBox controlButtons = new HBox();
        controlButtons.setSpacing(10);
        Button startButton = new Button("Start Simulation");
        startButton.setOnAction(event -> {
            execute();
        });
        controlButtons.getChildren().add(startButton);
        Button stopButton = new Button("Stop Simulation");
        stopButton.setOnAction(event -> {
            System.out.println("Stopping DriverSim...");
            stop();
        });
        controlButtons.getChildren().add(stopButton);
        container.getChildren().add(controlButtons);

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(200);
        logArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
        
        // Bind the TextArea to the StringProperty for automatic updates
        logArea.textProperty().bind(logProperty);
        
        container.getChildren().add(logArea);
        return container;
    }
    
    
}
