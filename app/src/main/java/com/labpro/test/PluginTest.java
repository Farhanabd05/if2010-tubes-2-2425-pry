package com.labpro.test;

import com.labpro.Plugin.IPlugin;
import com.labpro.Plugin.PluginManager;
public class PluginTest {
    // This class is intended for testing the functionality of plugins.
    // It will contain methods to test various plugin operations such as
    // loading, executing, and managing plugins in the application.
    PluginManager pluginManager = new PluginManager();
    
    public void testPluginLoading() throws Exception {
        // Implementation for testing plugin loading
        System.out.println("Testing plugin loading...");
        // Assume we have a method loadPlugin that loads a plugin by name
        // loadPlugin("SamplePlugin");
        pluginManager.loadPlugin("/home/kirisame-ame/if2010-tubes-2-2425-pry/app/DummyPlugin.jar");
        System.out.println("✓ Plugin loaded successfully");
    }

    public void testPluginExecution() {
        // Implementation for testing plugin execution
        System.out.println("Testing plugin execution...");
        // Assume we have a method executePlugin that executes a loaded plugin
        // executePlugin("SamplePlugin");
        for (IPlugin plugin : pluginManager.getAllPlugins()) {
            System.out.println("Executing plugin: " + plugin.getName());
            plugin.execute();
        }
        System.out.println("✓ Plugin executed successfully");
    }
    public static void main(String[] args) {
        PluginTest pluginTest = new PluginTest();
         System.out.println("Running plugin tests...");
         System.out.println("=================================");
        try {
            pluginTest.testPluginLoading();
            pluginTest.testPluginExecution();
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("=================================");
    }
}
