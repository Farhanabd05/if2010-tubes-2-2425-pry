package com.labpro.Plugin;

public class DummyPlugin implements IPlugin {

    @Override
    public String getName() {
        return "PluginTest";
    }

    @Override
    public String getDescription() {
        return "This is a test plugin for demonstration purposes.";
    }

    @Override
    public void execute() {
        System.out.println("Executing PluginTest...");
        // Add your test logic here
        System.out.println("PluginTest executed successfully.");
    }
    
}
