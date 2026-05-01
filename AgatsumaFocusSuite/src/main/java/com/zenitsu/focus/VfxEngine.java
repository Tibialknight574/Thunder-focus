package com.zenitsu.focus;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import java.util.Random;

/**
 * VfxEngine handles lightning particle effects, UI shaking,
 * trembling (jitter), glow pulses, and menu lightning strikes.
 */
public class VfxEngine {
    private final Random random = new Random();

    /**
     * Creates a screen shake effect for a "Fearful" Zenitsu.
     */
    public void shakeNode(Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), node);
        shake.setFromX(-5);
        shake.setToX(5);
        shake.setCycleCount(10);
        shake.setAutoReverse(true);
        shake.play();
    }

    /**
     * Creates a rapid jitter/tremble effect — like Zenitsu shaking in fear.
     * Used on the hamburger icon hover.
     */
    public Timeline jitterNode(Node node) {
        Timeline jitter = new Timeline();
        jitter.setCycleCount(Timeline.INDEFINITE);
        jitter.getKeyFrames().addAll(
            new KeyFrame(Duration.millis(0), e -> {
                node.setTranslateX((random.nextDouble() - 0.5) * 3);
                node.setTranslateY((random.nextDouble() - 0.5) * 3);
            }),
            new KeyFrame(Duration.millis(40), e -> {
                node.setTranslateX((random.nextDouble() - 0.5) * 3);
                node.setTranslateY((random.nextDouble() - 0.5) * 3);
            }),
            new KeyFrame(Duration.millis(80))
        );
        return jitter;
    }

    /**
     * Creates a pulsing yellow glow effect on a node.
     * Returns the Timeline so it can be stopped on mouse exit.
     */
    public Timeline glowPulse(Node node) {
        DropShadow glow = new DropShadow();
        glow.setColor(Color.GOLD);
        glow.setRadius(0);
        glow.setSpread(0.6);
        node.setEffect(glow);

        Timeline pulse = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(glow.radiusProperty(), 5, Interpolator.EASE_BOTH)),
            new KeyFrame(Duration.millis(400),
                new KeyValue(glow.radiusProperty(), 20, Interpolator.EASE_BOTH)),
            new KeyFrame(Duration.millis(800),
                new KeyValue(glow.radiusProperty(), 5, Interpolator.EASE_BOTH))
        );
        pulse.setCycleCount(Timeline.INDEFINITE);
        return pulse;
    }

    /**
     * Draws a lightning bolt downward on a canvas, flashes, then calls onComplete.
     * Used when the hamburger menu is clicked.
     */
    public void menuLightningStrike(Canvas canvas, Runnable onComplete) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        gc.clearRect(0, 0, width, height);

        // Draw bright bolt in center-ish area
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3);
        gc.setGlobalAlpha(1.0);

        double startX = width * 0.15 + random.nextDouble() * 40;
        drawBolt(gc, startX, 0, height * 0.6, 0);

        // Yellow glow layer
        gc.setStroke(Color.GOLD);
        gc.setLineWidth(6);
        gc.setGlobalAlpha(0.3);
        double startX2 = width * 0.15 + random.nextDouble() * 40;
        drawBolt(gc, startX2, 0, height * 0.5, 0);

        // Flash in then fade out
        canvas.setOpacity(1.0);
        FadeTransition flash = new FadeTransition(Duration.millis(350), canvas);
        flash.setFromValue(1.0);
        flash.setToValue(0.0);
        flash.setDelay(Duration.millis(80));
        flash.setOnFinished(e -> {
            gc.clearRect(0, 0, width, height);
            if (onComplete != null) onComplete.run();
        });
        flash.play();
    }

    /**
     * Draws a procedural lightning bolt on a Canvas.
     */
    public void strikeLightning(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        gc.clearRect(0, 0, width, height);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.setGlobalAlpha(1.0);

        double startX = random.nextDouble() * width;
        double startY = 0;

        drawBolt(gc, startX, startY, height, 0);

        // Flash effect: fade out the canvas
        FadeTransition flash = new FadeTransition(Duration.millis(500), canvas);
        flash.setFromValue(1.0);
        flash.setToValue(0.0);
        flash.play();
    }

    private void drawBolt(GraphicsContext gc, double x, double y, double targetHeight, int depth) {
        if (y >= targetHeight || depth > 20) return;

        double nextX = x + (random.nextDouble() - 0.5) * 40;
        double nextY = y + random.nextDouble() * 30;

        gc.strokeLine(x, y, nextX, nextY);

        // Occasional branching
        if (random.nextDouble() > 0.8) {
            drawBolt(gc, nextX, nextY, targetHeight, depth + 1);
        }

        drawBolt(gc, nextX, nextY, targetHeight, depth + 1);
    }
}
