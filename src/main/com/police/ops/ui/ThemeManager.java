package com.police.ops.ui;

import javafx.scene.Scene;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ThemeManager {

    public String theme = "Police Blue";
    public int fontSize = 13;
    public String stationName = "Central Police Station";
    public String motto = "Service • Integrity • Justice";

    public void apply(Scene scene) {
        if (scene == null) return;
        scene.getStylesheets().clear();
        String css = buildCss();
        String encoded = Base64.getEncoder()
                .encodeToString(css.getBytes(StandardCharsets.UTF_8));
        scene.getStylesheets().add("data:text/css;base64," + encoded);
    }

    private String buildCss() {
        String bg = "#f2f6fb";
        String card = "#ffffff";
        String primary = "#0b4f9c";
        String accent = "#1976d2";
        String text = "#102a43";
        String border = "#cbd5e1";

        if (theme.equals("Dark Tactical")) {
            bg = "#0f172a";
            card = "#1e293b";
            primary = "#1d4ed8";
            accent = "#38bdf8";
            text = "#e2e8f0";
            border = "#334155";
        } else if (theme.equals("High Contrast")) {
            bg = "#ffffff";
            card = "#ffffff";
            primary = "#000000";
            accent = "#d97706";
            text = "#000000";
            border = "#000000";
        }

        return ".root{-fx-background-color:" + bg
                + ";-fx-font-family:'Segoe UI',Arial,sans-serif;"
                + "-fx-font-size:" + fontSize + "px;}"
                + ".label{-fx-text-fill:" + text + ";}"
                + ".header-bar{-fx-background-color:linear-gradient(to right,"
                + primary + "," + accent + ");-fx-padding:12;}"
                + ".header-title{-fx-text-fill:white;-fx-font-size:"
                + (fontSize + 6) + "px;-fx-font-weight:bold;}"
                + ".header-sub{-fx-text-fill:#e0f2fe;-fx-font-size:"
                + (fontSize - 1) + "px;}"
                + ".card{-fx-background-color:" + card
                + ";-fx-padding:14;-fx-background-radius:8;"
                + "-fx-border-color:" + border + ";-fx-border-radius:8;}"
                + ".stat-value{-fx-font-size:" + (fontSize + 14)
                + "px;-fx-font-weight:bold;-fx-text-fill:" + primary + ";}"
                + ".stat-title{-fx-font-size:" + (fontSize - 1)
                + "px;-fx-text-fill:" + text + ";}"
                + ".btn-primary{-fx-background-color:" + primary
                + ";-fx-text-fill:white;-fx-font-weight:bold;"
                + "-fx-background-radius:6;-fx-padding:7 14;}"
                + ".btn-secondary{-fx-background-color:" + accent
                + ";-fx-text-fill:white;-fx-background-radius:6;"
                + "-fx-padding:7 14;}"
                + ".menu-bar{-fx-background-color:" + card + ";}"
                + ".dev-title{-fx-font-size:" + (fontSize + 3)
                + "px;-fx-font-weight:bold;-fx-text-fill:" + primary + ";}"
                + ".dev-role{-fx-font-size:" + fontSize
                + "px;-fx-text-fill:" + accent + ";-fx-font-weight:bold;}"
                + ".table-view{-fx-background-color:" + card + ";}";
    }

    public String currentTheme() { return theme; }
    public int currentFontSize() { return fontSize; }
    public String currentStation() { return stationName; }
    public String currentMotto() { return motto; }
}
