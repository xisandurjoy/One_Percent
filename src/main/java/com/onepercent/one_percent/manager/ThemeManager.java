package com.onepercent.one_percent.manager;

import javafx.scene.Scene;
import java.net.URL;

public final class ThemeManager {
    private ThemeManager(){}

    private static String resolveCss(String fileName) {
        // 1) try resources root: /zadmin_dark.css
        URL url = ThemeManager.class.getResource("/" + fileName);
        if (url == null) {
            // 2) fallback: /com/onepercent/one_percent/zadmin_dark.css
            url = ThemeManager.class.getResource("/com/onepercent/one_percent/" + fileName);
        }
        return (url != null) ? url.toExternalForm() : null;
    }

    public static void apply(Scene scene, String theme){
        if (scene == null) return;
        scene.getStylesheets().clear();

        String file = "Dark".equalsIgnoreCase(theme) ? "zadmin_dark.css" : "zadmin_light.css";
        String cssUrl = resolveCss(file);

        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl);
        } else {
            System.err.println("Theme CSS not found: " + file);
        }
    }
}
