package com.labpro.Plugin;

import java.util.Map;

import javafx.scene.Node;

public interface IPlugin {
    String getName();
    String getDescription();
    void execute();
    
    // New methods for UI plugins
    default boolean hasUI() {
        return false;
    }
    
    default Node createUI(Map<String, Object> props) {
        return null;
    }
}
