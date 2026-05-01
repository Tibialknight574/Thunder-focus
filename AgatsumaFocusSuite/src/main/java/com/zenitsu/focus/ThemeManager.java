package com.zenitsu.focus;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

/**
 * ThemeManager controls the visual theme of the application.
 * Supports Zenitsu (default), Sleepy Zenitsu, and Thunder God Mode.
 */
public class ThemeManager {

    public enum Theme {
        ZENITSU("Zenitsu", "theme-zenitsu"),
        SLEEPY_ZENITSU("Sleepy Zenitsu", "theme-sleepy"),
        THUNDER_GOD("Thunder God Mode", "theme-thunder-god");

        private final String displayName;
        private final String cssClass;

        Theme(String displayName, String cssClass) {
            this.displayName = displayName;
            this.cssClass = cssClass;
        }

        public String getDisplayName() { return displayName; }
        public String getCssClass() { return cssClass; }
    }

    private Theme currentTheme = Theme.ZENITSU;
    private boolean darkMode = false;
    private Pane rootNode;
    private Timeline lightningPulseTimeline;
    private VfxEngine vfxEngine;
    private Canvas lightningCanvas;

    public ThemeManager(Pane rootNode, VfxEngine vfxEngine, Canvas lightningCanvas) {
        this.rootNode = rootNode;
        this.vfxEngine = vfxEngine;
        this.lightningCanvas = lightningCanvas;
        applyTheme(Theme.ZENITSU);
    }

    public void applyTheme(Theme theme) {
        // Remove old theme classes
        for (Theme t : Theme.values()) {
            rootNode.getStyleClass().remove(t.getCssClass());
        }
        stopLightningPulse();

        this.currentTheme = theme;
        rootNode.getStyleClass().add(theme.getCssClass());

        switch (theme) {
            case ZENITSU:
                startLightningPulse(4000); // moderate pulse
                break;
            case SLEEPY_ZENITSU:
                // calm — no lightning pulse
                break;
            case THUNDER_GOD:
                startLightningPulse(1500); // aggressive pulse
                break;
        }
    }

    public Theme getCurrentTheme() {
        return currentTheme;
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    public void setDarkMode(boolean enabled) {
        this.darkMode = enabled;
        if (enabled) {
            if (!rootNode.getStyleClass().contains("dark-mode")) {
                rootNode.getStyleClass().add("dark-mode");
            }
        } else {
            rootNode.getStyleClass().remove("dark-mode");
        }
    }

    private void startLightningPulse(double intervalMs) {
        lightningPulseTimeline = new Timeline(new KeyFrame(Duration.millis(intervalMs), e -> {
            vfxEngine.strikeLightning(lightningCanvas);
        }));
        lightningPulseTimeline.setCycleCount(Timeline.INDEFINITE);
        lightningPulseTimeline.play();
    }

    private void stopLightningPulse() {
        if (lightningPulseTimeline != null) {
            lightningPulseTimeline.stop();
            lightningPulseTimeline = null;
        }
    }
}
