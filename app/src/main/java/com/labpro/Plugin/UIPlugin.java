package com.labpro.Plugin;

import java.util.Map;

import javafx.scene.Node;

public interface UIPlugin {
    // New methods for UI plugins
    
    default Node createUI(Map<String, Object> props) {
        return null;
    }
}
