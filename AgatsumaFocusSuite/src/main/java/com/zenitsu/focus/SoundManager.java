package com.zenitsu.focus;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.io.File;

/**
 * SoundManager handles the thunder crack and focus ambient sounds.
 * Supports full-volume and quiet playback for alarms.
 */
public class SoundManager {
    private static final String THUNDER_PATH = "C:\\Users\\Noelm\\Downloads\\freesound_community-200817-thunder-pretty-close-crack-4pm-62574.mp3";
    private MediaPlayer thunderPlayer;
    private MediaPlayer alarmPlayer;

    /**
     * Plays the thunder sound at full volume.
     */
    public void playThunder() {
        playSound(1.0, false);
    }

    /**
     * Plays the thunder sound at a given volume (for alarms).
     * @param volume 0.0 to 1.0
     */
    public void playThunderQuiet(double volume) {
        playSound(Math.max(0.05, Math.min(volume, 1.0)), true);
    }

    private void playSound(double volume, boolean isAlarm) {
        try {
            File file = new File(THUNDER_PATH);
            if (file.exists()) {
                Media media = new Media(file.toURI().toString());
                MediaPlayer player = new MediaPlayer(media);
                player.setVolume(volume);

                if (isAlarm) {
                    if (alarmPlayer != null) alarmPlayer.stop();
                    alarmPlayer = player;
                } else {
                    if (thunderPlayer != null) thunderPlayer.stop();
                    thunderPlayer = player;
                }
                player.play();
            } else {
                System.err.println("Thunder sound file not found: " + THUNDER_PATH);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
