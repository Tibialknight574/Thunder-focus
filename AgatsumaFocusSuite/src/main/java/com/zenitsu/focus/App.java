package com.zenitsu.focus;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.canvas.Canvas;
import javafx.stage.Stage;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;

public class App extends Application {

    private int secondsRemaining = 1500; // 25 minutes
    private Label timerLabel;
    private Timeline timeline;
    private boolean isAsleep = false;
    private TaskManager taskManager = new TaskManager();
    private BreathingForm currentForm = new BreathingForm.FirstForm();

    private SoundManager soundManager = new SoundManager();
    private VfxEngine vfxEngine = new VfxEngine();
    private Canvas lightningCanvas;
    private VBox taskListContainer;

    private ThemeManager themeManager;
    private AlarmManager alarmManager;
    private HamburgerMenu hamburgerMenu;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Agatsuma Focus Suite - Thunder Focus");

        // ── Root layout ─────────────────────────────────────
        StackPane rootBase = new StackPane();

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("main-container");
        root.setMinWidth(500);
        root.setMinHeight(800);

        lightningCanvas = new Canvas(500, 800);
        lightningCanvas.setMouseTransparent(true);
        lightningCanvas.setOpacity(0);

        // ── Init managers ───────────────────────────────────
        themeManager = new ThemeManager(rootBase, vfxEngine, lightningCanvas);
        alarmManager = new AlarmManager(soundManager);

        // ── Title ───────────────────────────────────────────
        Label titleLabel = new Label(currentForm.getFormName());
        titleLabel.getStyleClass().add("title-label");

        // ── Timer Section ───────────────────────────────────
        HBox timerBox = new HBox(15);
        timerBox.setAlignment(Pos.CENTER);

        Button decBtn = new Button("-");
        decBtn.getStyleClass().add("timer-control-btn");
        decBtn.setOnAction(e -> adjustTimer(-60));

        timerLabel = new Label("25:00");
        timerLabel.getStyleClass().add("timer-label");

        Button incBtn = new Button("+");
        incBtn.getStyleClass().add("timer-control-btn");
        incBtn.setOnAction(e -> adjustTimer(60));

        timerBox.getChildren().addAll(decBtn, timerLabel, incBtn);

        // ── Task Management Section ─────────────────────────
        VBox taskSection = new VBox(10);
        taskSection.setAlignment(Pos.CENTER);

        HBox inputField = new HBox(10);
        inputField.setAlignment(Pos.CENTER);
        TextField newTaskField = new TextField();
        newTaskField.setPromptText("Enter a task (Demon)...");
        newTaskField.setPrefWidth(250);

        Button addBtn = new Button("Add Task");
        addBtn.getStyleClass().add("action-button-small");
        addBtn.setOnAction(e -> {
            if (!newTaskField.getText().isEmpty()) {
                taskManager.addTask(newTaskField.getText());
                newTaskField.clear();
                updateTaskUI(taskListContainer);
            }
        });
        inputField.getChildren().addAll(newTaskField, addBtn);

        taskListContainer = new VBox(5);
        taskListContainer.getStyleClass().add("task-list");
        taskListContainer.setPrefHeight(250);
        updateTaskUI(taskListContainer);

        // ── Character State ─────────────────────────────────
        Label stateLabel = new Label("Zenitsu is Fearful...");
        stateLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-style: italic;");

        // ── Main Action ─────────────────────────────────────
        Button actionButton = new Button("GO TO SLEEP (FOCUS)");
        actionButton.getStyleClass().add("action-button");
        actionButton.setOnAction(e -> {
            if (!isAsleep) {
                startFocusSession();
                actionButton.setText("WAKE UP (STOP)");
                stateLabel.setText("Zenitsu is Sleeping... (Godspeed Mode)");
                isAsleep = true;
                soundManager.playThunder();
                vfxEngine.strikeLightning(lightningCanvas);
            } else {
                stopFocusSession();
                actionButton.setText("GO TO SLEEP (FOCUS)");
                stateLabel.setText("Zenitsu is Fearful...");
                isAsleep = false;
                vfxEngine.shakeNode(root);
            }
        });

        root.getChildren().addAll(titleLabel, timerBox, inputField, taskListContainer, stateLabel, actionButton);

        // ── Hamburger Menu ──────────────────────────────────
        hamburgerMenu = new HamburgerMenu(vfxEngine, soundManager, themeManager, alarmManager, lightningCanvas);

        // Position hamburger icon in top-left
        StackPane iconWrapper = new StackPane(hamburgerMenu.getHamburgerIcon());
        iconWrapper.setAlignment(Pos.TOP_LEFT);
        iconWrapper.setPickOnBounds(false);
        iconWrapper.setPadding(new javafx.geometry.Insets(12, 0, 0, 12));

        // Layer everything: root content → lightning → overlay → menu → icon
        rootBase.getChildren().addAll(
            root,
            lightningCanvas,
            hamburgerMenu.getOverlay(),
            hamburgerMenu.getMenuPanel(),
            iconWrapper
        );

        // Align menu panel to the left
        StackPane.setAlignment(hamburgerMenu.getMenuPanel(), Pos.CENTER_LEFT);

        Scene scene = new Scene(rootBase);
        String cssPath = getClass().getResource("/com/zenitsu/focus/style.css").toExternalForm();
        scene.getStylesheets().add(cssPath);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Shut down alarm checker thread on exit
        if (alarmManager != null) alarmManager.shutdown();
    }

    private void adjustTimer(int seconds) {
        if (!isAsleep) {
            secondsRemaining = Math.max(60, secondsRemaining + seconds);
            updateTimerLabel();
        }
    }

    private void updateTaskUI(VBox container) {
        container.getChildren().clear();
        for (TaskManager.Task task : taskManager.getTasks()) {
            HBox item = new HBox(10);
            item.getStyleClass().add("task-item");
            item.setAlignment(Pos.CENTER_LEFT);

            Label desc = new Label(task.getDescription());
            if (task.isSlain()) desc.getStyleClass().add("task-slain");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button slayBtn = new Button("✔");
            slayBtn.setTooltip(new Tooltip("Slay Demon"));
            slayBtn.setOnAction(e -> { 
                task.slay(); 
                taskManager.saveToDisk();
                updateTaskUI(container); 
            });

            Button delBtn = new Button("⚔");
            delBtn.setTooltip(new Tooltip("Delete Task"));
            delBtn.setOnAction(e -> { taskManager.removeTask(task); updateTaskUI(container); });

            item.getChildren().addAll(desc, spacer, slayBtn, delBtn);
            container.getChildren().add(item);
        }
    }

    private void startFocusSession() {
        if (timeline != null) timeline.stop();
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsRemaining--;
            updateTimerLabel();
            if (secondsRemaining <= 0) {
                timeline.stop();
                handleSessionComplete();
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void stopFocusSession() {
        if (timeline != null) timeline.stop();
    }

    private void updateTimerLabel() {
        int mins = Math.max(0, secondsRemaining / 60);
        int secs = Math.max(0, secondsRemaining % 60);
        timerLabel.setText(String.format("%02d:%02d", mins, secs));
    }

    private void handleSessionComplete() {
        timerLabel.setText("GODSPEED!");
        soundManager.playThunder();
        vfxEngine.strikeLightning(lightningCanvas);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
