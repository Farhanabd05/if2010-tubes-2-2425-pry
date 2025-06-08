package com.labpro.Plugin;

public class DriverSim implements IPlugin {

    @Override
    public String getName() {
        return "DriverSim";
    }

    @Override
    public String getDescription() {
        return "Simulates a driver for testing purposes.";
    }


    @Override
    public void execute() {
        // Implementation of the driver simulation logic
        System.out.println("Executing DriverSim...");
    }

    @Override
    public boolean hasUI() {
        // This plugin does not have a UI
        return false;
    }
    
    
}
