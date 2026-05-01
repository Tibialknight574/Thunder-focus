package com.zenitsu.focus;

import javafx.animation.*;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.time.DayOfWeek;
import java.util.EnumSet;

/**
 * HamburgerMenu — a slide-out side panel with Zenitsu-themed animations.
 * Contains theme selector, alarm manager, settings, and credits.
 */
public class HamburgerMenu {

    private final VBox menuPanel;
    private final StackPane hamburgerIcon;
    private final StackPane overlay;
    private boolean isOpen = false;

    private final VfxEngine vfxEngine;
    private final SoundManager soundManager;
    private final ThemeManager themeManager;
    private final AlarmManager alarmManager;
    private final Canvas lightningCanvas;

    private Timeline jitterTimeline;
    private Timeline glowTimeline;

    public HamburgerMenu(VfxEngine vfxEngine, SoundManager soundManager,
                         ThemeManager themeManager, AlarmManager alarmManager,
                         Canvas lightningCanvas) {
        this.vfxEngine = vfxEngine;
        this.soundManager = soundManager;
        this.themeManager = themeManager;
        this.alarmManager = alarmManager;
        this.lightningCanvas = lightningCanvas;

        // ── Hamburger Icon (3 gold bars) ────────────────────
        hamburgerIcon = createHamburgerIcon();

        // ── Dark overlay behind menu ────────────────────────
        overlay = new StackPane();
        overlay.getStyleClass().add("menu-overlay");
        overlay.setVisible(false);
        overlay.setOnMouseClicked(e -> closeMenu());

        // ── Side Menu Panel ─────────────────────────────────
        menuPanel = new VBox(0);
        menuPanel.getStyleClass().add("side-menu");
        menuPanel.setPrefWidth(320);
        menuPanel.setMaxWidth(320);
        menuPanel.setMinHeight(800);
        menuPanel.setTranslateX(-320); // start offscreen
        menuPanel.setVisible(false);

        buildMenuContent();
    }

    // ── Public API ──────────────────────────────────────────

    public StackPane getHamburgerIcon() { return hamburgerIcon; }
    public VBox getMenuPanel() { return menuPanel; }
    public StackPane getOverlay() { return overlay; }

    public void toggleMenu() {
        if (isOpen) {
            closeMenu();
        } else {
            openMenu();
        }
    }

    // ── Hamburger Icon ──────────────────────────────────────

    private StackPane createHamburgerIcon() {
        VBox bars = new VBox(5);
        bars.setAlignment(Pos.CENTER);
        bars.setPadding(new Insets(8));

        for (int i = 0; i < 3; i++) {
            Region bar = new Region();
            bar.getStyleClass().add("hamburger-bar");
            bar.setPrefSize(28, 3);
            bar.setMinHeight(3);
            bar.setMaxHeight(3);
            bars.getChildren().add(bar);
        }

        StackPane icon = new StackPane(bars);
        icon.getStyleClass().add("hamburger-icon");
        icon.setPrefSize(48, 48);
        icon.setMaxSize(48, 48);
        icon.setCursor(javafx.scene.Cursor.HAND);

        // ── Hover: Zenitsu tremble + yellow glow ────────────
        icon.setOnMouseEntered(e -> {
            jitterTimeline = vfxEngine.jitterNode(icon);
            jitterTimeline.play();
            glowTimeline = vfxEngine.glowPulse(icon);
            glowTimeline.play();
        });

        icon.setOnMouseExited(e -> {
            if (jitterTimeline != null) { jitterTimeline.stop(); jitterTimeline = null; }
            if (glowTimeline != null) { glowTimeline.stop(); glowTimeline = null; }
            icon.setTranslateX(0);
            icon.setTranslateY(0);
            icon.setEffect(null);
        });

        // ── Click: lightning strike then slide menu ─────────
        icon.setOnMouseClicked(e -> {
            soundManager.playThunder();
            vfxEngine.menuLightningStrike(lightningCanvas, this::toggleMenu);
        });

        return icon;
    }

    // ── Open / Close ────────────────────────────────────────

    private void openMenu() {
        isOpen = true;
        menuPanel.setVisible(true);
        overlay.setVisible(true);

        // Fade in overlay
        FadeTransition overlayFade = new FadeTransition(Duration.millis(200), overlay);
        overlayFade.setFromValue(0);
        overlayFade.setToValue(1);
        overlayFade.play();

        // Slide in menu from left
        TranslateTransition slide = new TranslateTransition(Duration.millis(300), menuPanel);
        slide.setFromX(-320);
        slide.setToX(0);
        slide.setInterpolator(Interpolator.EASE_OUT);
        slide.play();

        // Stagger-animate menu items
        animateMenuItems();
    }

    private void closeMenu() {
        isOpen = false;

        FadeTransition overlayFade = new FadeTransition(Duration.millis(200), overlay);
        overlayFade.setFromValue(1);
        overlayFade.setToValue(0);
        overlayFade.setOnFinished(e -> overlay.setVisible(false));
        overlayFade.play();

        TranslateTransition slide = new TranslateTransition(Duration.millis(250), menuPanel);
        slide.setToX(-320);
        slide.setInterpolator(Interpolator.EASE_IN);
        slide.setOnFinished(e -> menuPanel.setVisible(false));
        slide.play();
    }

    // ── Menu Content ────────────────────────────────────────

    private void buildMenuContent() {
        // Menu header
        Label header = new Label("⚡ Agatsuma Menu");
        header.getStyleClass().add("menu-header");

        // Separator
        Region sep1 = createSeparator();

        // ── Theme Selector ──────────────────────────────────
        VBox themeSection = createSection("🎨 Theme");
        ToggleGroup themeGroup = new ToggleGroup();

        for (ThemeManager.Theme theme : ThemeManager.Theme.values()) {
            RadioButton rb = new RadioButton(getThemeIcon(theme) + " " + theme.getDisplayName());
            rb.getStyleClass().add("menu-radio");
            rb.setToggleGroup(themeGroup);
            if (theme == themeManager.getCurrentTheme()) rb.setSelected(true);
            rb.setOnAction(e -> themeManager.applyTheme(theme));
            themeSection.getChildren().add(rb);
        }

        Region sep2 = createSeparator();

        // ── Alarm Section ───────────────────────────────────
        VBox alarmSection = createSection("⏰ Alarms");
        VBox alarmList = new VBox(5);
        alarmList.getStyleClass().add("alarm-list");
        refreshAlarmList(alarmList);

        // Listen for changes
        alarmManager.getAlarms().addListener((ListChangeListener<AlarmManager.Alarm>) c -> {
            refreshAlarmList(alarmList);
        });

        Button addAlarmBtn = new Button("+ New Alarm");
        addAlarmBtn.getStyleClass().add("menu-action-btn");
        addAlarmBtn.setOnAction(e -> showCreateAlarmDialog(alarmList));

        alarmSection.getChildren().addAll(alarmList, addAlarmBtn);

        Region sep3 = createSeparator();

        // ── Settings ────────────────────────────────────────
        VBox settingsSection = createSection("⚙ Settings");

        HBox darkModeRow = new HBox(10);
        darkModeRow.setAlignment(Pos.CENTER_LEFT);
        Label darkLabel = new Label("Dark Mode");
        darkLabel.getStyleClass().add("menu-item-text");
        CheckBox darkToggle = new CheckBox();
        darkToggle.setSelected(themeManager.isDarkMode());
        darkToggle.setOnAction(e -> themeManager.setDarkMode(darkToggle.isSelected()));
        darkModeRow.getChildren().addAll(darkLabel, darkToggle);

        settingsSection.getChildren().add(darkModeRow);

        Region sep4 = createSeparator();

        // ── About / Credits ─────────────────────────────────
        VBox aboutSection = createSection("📜 About");
        Label aboutText = new Label(
            "Agatsuma Focus Suite v1.0\n" +
            "Inspired by Zenitsu Agatsuma\n" +
            "Demon Slayer: Kimetsu no Yaiba\n\n" +
            "\"I can do it... Even if I'm the\n" +
            " only one in the world who\n" +
            " believes in me.\"\n\n" +
            "⚡ Thunder Breathing ⚡"
        );
        aboutText.getStyleClass().add("about-text");
        aboutSection.getChildren().add(aboutText);

        // ScrollPane wrapper for everything
        VBox allContent = new VBox(0);
        allContent.getChildren().addAll(
            header, sep1,
            themeSection, sep2,
            alarmSection, sep3,
            settingsSection, sep4,
            aboutSection
        );

        ScrollPane scrollPane = new ScrollPane(allContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("menu-scroll");

        menuPanel.getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    private VBox createSection(String title) {
        VBox section = new VBox(8);
        section.getStyleClass().add("menu-section");
        section.setPadding(new Insets(12, 16, 12, 16));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("menu-section-title");
        section.getChildren().add(titleLabel);

        return section;
    }

    private Region createSeparator() {
        Region sep = new Region();
        sep.getStyleClass().add("menu-separator");
        sep.setPrefHeight(1);
        sep.setMaxHeight(1);
        return sep;
    }

    private String getThemeIcon(ThemeManager.Theme theme) {
        switch (theme) {
            case ZENITSU: return "⚡";
            case SLEEPY_ZENITSU: return "😴";
            case THUNDER_GOD: return "🌩";
            default: return "";
        }
    }

    // ── Alarm UI ────────────────────────────────────────────

    private void refreshAlarmList(VBox alarmList) {
        alarmList.getChildren().clear();

        if (alarmManager.getAlarms().isEmpty()) {
            Label empty = new Label("No alarms yet");
            empty.getStyleClass().add("alarm-empty");
            alarmList.getChildren().add(empty);
            return;
        }

        for (AlarmManager.Alarm alarm : alarmManager.getAlarms()) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("alarm-row");

            // Enabled toggle
            CheckBox enabledCb = new CheckBox();
            enabledCb.setSelected(alarm.isEnabled());
            enabledCb.setOnAction(e -> {
                alarm.setEnabled(enabledCb.isSelected());
                alarmManager.updateAlarm();
            });

            // Time + label
            VBox info = new VBox(2);
            Label timeLbl = new Label(alarm.getTimeString());
            timeLbl.getStyleClass().add("alarm-time");
            Label nameLbl = new Label(alarm.getLabel());
            nameLbl.getStyleClass().add("alarm-name");
            info.getChildren().addAll(timeLbl, nameLbl);
            HBox.setHgrow(info, Priority.ALWAYS);

            // Edit button
            Button editBtn = new Button("✏");
            editBtn.getStyleClass().add("alarm-btn");
            editBtn.setTooltip(new Tooltip("Edit"));
            editBtn.setOnAction(e -> showEditAlarmDialog(alarm, alarmList));

            // Delete button
            Button delBtn = new Button("⚔");
            delBtn.getStyleClass().add("alarm-btn");
            delBtn.setTooltip(new Tooltip("Delete"));
            delBtn.setOnAction(e -> {
                alarmManager.removeAlarm(alarm);
                refreshAlarmList(alarmList);
            });

            row.getChildren().addAll(enabledCb, info, editBtn, delBtn);
            alarmList.getChildren().add(row);
        }
    }

    private void showCreateAlarmDialog(VBox alarmList) {
        Dialog<AlarmManager.Alarm> dialog = new Dialog<>();
        dialog.setTitle("⚡ New Alarm");
        dialog.setHeaderText("Create a new alarm");

        DialogPane pane = dialog.getDialogPane();
        pane.getStyleClass().add("alarm-dialog");

        // Form fields
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField labelField = new TextField("Wake Up");
        Spinner<Integer> hourSpinner = new Spinner<>(0, 23, 7);
        hourSpinner.setEditable(true);
        hourSpinner.setPrefWidth(80);
        Spinner<Integer> minSpinner = new Spinner<>(0, 59, 0);
        minSpinner.setEditable(true);
        minSpinner.setPrefWidth(80);

        ComboBox<String> snoozeBox = new ComboBox<>();
        snoozeBox.getItems().addAll("5 min", "10 min", "15 min");
        snoozeBox.setValue("5 min");

        Slider volumeSlider = new Slider(0.05, 1.0, 0.3);
        volumeSlider.setShowTickLabels(true);
        volumeSlider.setMajorTickUnit(0.25);

        // Repeat days
        HBox daysBox = new HBox(5);
        String[] dayLabels = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
        DayOfWeek[] dayValues = DayOfWeek.values();
        CheckBox[] dayCbs = new CheckBox[7];
        for (int i = 0; i < 7; i++) {
            dayCbs[i] = new CheckBox(dayLabels[i]);
            dayCbs[i].setSelected(true);
            daysBox.getChildren().add(dayCbs[i]);
        }

        // Quick presets
        HBox presets = new HBox(8);
        Button weekdaysBtn = new Button("Weekdays");
        weekdaysBtn.getStyleClass().add("preset-btn");
        weekdaysBtn.setOnAction(e -> {
            for (int i = 0; i < 7; i++) dayCbs[i].setSelected(i < 5);
        });
        Button weekendsBtn = new Button("Weekends");
        weekendsBtn.getStyleClass().add("preset-btn");
        weekendsBtn.setOnAction(e -> {
            for (int i = 0; i < 7; i++) dayCbs[i].setSelected(i >= 5);
        });
        Button allDaysBtn = new Button("Every Day");
        allDaysBtn.getStyleClass().add("preset-btn");
        allDaysBtn.setOnAction(e -> {
            for (int i = 0; i < 7; i++) dayCbs[i].setSelected(true);
        });
        presets.getChildren().addAll(weekdaysBtn, weekendsBtn, allDaysBtn);

        grid.add(new Label("Label:"), 0, 0);   grid.add(labelField, 1, 0, 2, 1);
        grid.add(new Label("Hour:"), 0, 1);     grid.add(hourSpinner, 1, 1);
        grid.add(new Label("Min:"), 0, 2);      grid.add(minSpinner, 1, 2);
        grid.add(new Label("Snooze:"), 0, 3);   grid.add(snoozeBox, 1, 3);
        grid.add(new Label("Volume:"), 0, 4);   grid.add(volumeSlider, 1, 4, 2, 1);
        grid.add(new Label("Repeat:"), 0, 5);   grid.add(daysBox, 1, 5, 2, 1);
        grid.add(presets, 1, 6, 2, 1);

        pane.setContent(grid);
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                AlarmManager.Alarm alarm = new AlarmManager.Alarm(
                    labelField.getText(),
                    hourSpinner.getValue(),
                    minSpinner.getValue()
                );
                alarm.setVolume(volumeSlider.getValue());

                String snoozeStr = snoozeBox.getValue();
                alarm.setSnoozeDurationMinutes(Integer.parseInt(snoozeStr.split(" ")[0]));

                EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
                for (int i = 0; i < 7; i++) {
                    if (dayCbs[i].isSelected()) days.add(dayValues[i]);
                }
                alarm.setRepeatDays(days);
                return alarm;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(alarm -> {
            alarmManager.addAlarm(alarm);
            refreshAlarmList(alarmList);
        });
    }

    private void showEditAlarmDialog(AlarmManager.Alarm alarm, VBox alarmList) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("✏ Edit Alarm");
        dialog.setHeaderText("Edit: " + alarm.getLabel());

        DialogPane pane = dialog.getDialogPane();
        pane.getStyleClass().add("alarm-dialog");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField labelField = new TextField(alarm.getLabel());
        Spinner<Integer> hourSpinner = new Spinner<>(0, 23, alarm.getHour());
        hourSpinner.setEditable(true);
        hourSpinner.setPrefWidth(80);
        Spinner<Integer> minSpinner = new Spinner<>(0, 59, alarm.getMinute());
        minSpinner.setEditable(true);
        minSpinner.setPrefWidth(80);

        ComboBox<String> snoozeBox = new ComboBox<>();
        snoozeBox.getItems().addAll("5 min", "10 min", "15 min");
        snoozeBox.setValue(alarm.getSnoozeDurationMinutes() + " min");

        Slider volumeSlider = new Slider(0.05, 1.0, alarm.getVolume());
        volumeSlider.setShowTickLabels(true);
        volumeSlider.setMajorTickUnit(0.25);

        HBox daysBox = new HBox(5);
        String[] dayLabels = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
        DayOfWeek[] dayValues = DayOfWeek.values();
        CheckBox[] dayCbs = new CheckBox[7];
        for (int i = 0; i < 7; i++) {
            dayCbs[i] = new CheckBox(dayLabels[i]);
            dayCbs[i].setSelected(alarm.getRepeatDays().contains(dayValues[i]));
            daysBox.getChildren().add(dayCbs[i]);
        }

        grid.add(new Label("Label:"), 0, 0);   grid.add(labelField, 1, 0, 2, 1);
        grid.add(new Label("Hour:"), 0, 1);     grid.add(hourSpinner, 1, 1);
        grid.add(new Label("Min:"), 0, 2);      grid.add(minSpinner, 1, 2);
        grid.add(new Label("Snooze:"), 0, 3);   grid.add(snoozeBox, 1, 3);
        grid.add(new Label("Volume:"), 0, 4);   grid.add(volumeSlider, 1, 4, 2, 1);
        grid.add(new Label("Repeat:"), 0, 5);   grid.add(daysBox, 1, 5, 2, 1);

        pane.setContent(grid);
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                alarm.setLabel(labelField.getText());
                alarm.setHour(hourSpinner.getValue());
                alarm.setMinute(minSpinner.getValue());
                alarm.setVolume(volumeSlider.getValue());
                String snoozeStr = snoozeBox.getValue();
                alarm.setSnoozeDurationMinutes(Integer.parseInt(snoozeStr.split(" ")[0]));

                EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
                for (int i = 0; i < 7; i++) {
                    if (dayCbs[i].isSelected()) days.add(dayValues[i]);
                }
                alarm.setRepeatDays(days);
                alarmManager.updateAlarm();
                return true;
            }
            return false;
        });

        dialog.showAndWait().ifPresent(ok -> {
            if (ok) refreshAlarmList(alarmList);
        });
    }

    // ── Menu Item Breathing Animations ──────────────────────

    private void animateMenuItems() {
        int index = 0;
        for (javafx.scene.Node child : menuPanel.lookupAll(".menu-section")) {
            child.setTranslateX(-30);
            child.setOpacity(0);

            TranslateTransition slide = new TranslateTransition(Duration.millis(250), child);
            slide.setFromX(-30);
            slide.setToX(0);
            slide.setDelay(Duration.millis(80 * index));
            slide.setInterpolator(Interpolator.EASE_OUT);

            FadeTransition fade = new FadeTransition(Duration.millis(250), child);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.setDelay(Duration.millis(80 * index));

            slide.play();
            fade.play();
            index++;
        }
    }
}
