package com.labpro.test;

import java.util.HashMap;
import com.labpro.Plugin.PluginManager;
import com.labpro.Plugin.UIPlugin;
import com.labpro.Plugin.IPlugin;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Command line test for Analytics Plugin loading
 * This tests the plugin loading mechanism and shows that JavaFX components
 * can be created by runtime-loaded plugins
 */
public class AnalyticsPluginConsoleTest {
    
    public static void main(String[] args) {
        System.out.println("Testing Analytics Plugin Loading...");
        
        try {
            PluginManager pluginManager = new PluginManager();
            String jarPath = "/home/kirisame-ame/if2010-tubes-2-2425-pry/app/target/courier-app-1.0-SNAPSHOT-analytics-plugin.jar";
            
            System.out.println("Loading plugin from: " + jarPath);
            pluginManager.loadPlugin(jarPath);
            
            System.out.println("Loaded plugins:");
            for (IPlugin plugin : pluginManager.getAllPlugins()) {
                System.out.println("- " + plugin.getName() + ": " + plugin.getDescription());
                System.out.println("  Has UI: " + plugin.hasUI());
                
                // Test execution
                plugin.execute();
                
                if (plugin.hasUI()) {
                    System.out.println("  Plugin can create JavaFX UI components!");
                    // We can't show the UI in console mode, but we can verify it creates without errors
                    try {
                        UIPlugin uiPlugin = (UIPlugin) plugin;
                        uiPlugin.createUI(new HashMap<>());
                        System.out.println("  ✓ UI creation successful");
                    } catch (Exception e) {
                        System.out.println("  ✗ UI creation failed: " + e.getMessage());
                    }
                }
            }
            
        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
