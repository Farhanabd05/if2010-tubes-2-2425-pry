package com.labpro.Plugin;

import java.util.Map;

import javafx.scene.Node;

public interface IPlugin {
    String getName();
    String getDescription();
    void execute();
    default boolean hasUI() {
        return false;
    }
    
}
