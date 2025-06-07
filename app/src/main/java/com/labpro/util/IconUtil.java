package com.labpro.util;

import javafx.scene.control.Button;

public class IconUtil {
    
    // Font Awesome-style icons using Unicode
    public static final String EDIT_ICON = "\uf044"; // fa-edit
    public static final String DELETE_ICON = "\uf1f8"; // fa-trash
    public static final String PENCIL_ICON = "\uf040"; // fa-pencil
    public static final String TRASH_ICON = "\uf014"; // fa-trash-o
    public static final String DETAILS_ICON = "\uf06e"; // fa-eye
    
    // Material Design icons
    public static final String MD_EDIT = "\ue3c9"; // edit
    public static final String MD_DELETE = "\ue872"; // delete
    public static final String MD_VISIBILITY = "\ue8f4"; // visibility
    public static final String MD_SAVE = "\ue161"; // save icon
    
    // Simple geometric icons
    public static final String SIMPLE_EDIT = "✎";
    public static final String SIMPLE_DELETE = "✕";
    public static final String SIMPLE_VIEW = "👁";
    
    public static Button createIconButton(String icon, String... styleClasses) {
        Button button = new Button(icon);
        button.getStyleClass().addAll(styleClasses);
        return button;
    }
    
    public static void setIconFont(Button button, String fontFamily) {
        button.setStyle("-fx-font-family: '" + fontFamily + "';");
    }
}