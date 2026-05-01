package com.zenitsu.focus;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.lang.reflect.Type;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * AlarmManager handles alarm CRUD with JSON persistence via Gson.
 * Alarms are checked every second on a daemon thread.
 */
public class AlarmManager {

    private static final String SAVE_FILE = System.getProperty("user.home")
            + File.separator + ".zenitsu_alarms.json";

    private final ObservableList<Alarm> alarms = FXCollections.observableArrayList();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private SoundManager soundManager;
    private Timer checkTimer;
    private final Set<String> firedAlarmKeys = new HashSet<>();

    public AlarmManager(SoundManager soundManager) {
        this.soundManager = soundManager;
        loadFromDisk();
        startAlarmChecker();
    }

    // ── CRUD ────────────────────────────────────────────────

    public void addAlarm(Alarm alarm) {
        alarms.add(alarm);
        saveToDisk();
    }

    public void removeAlarm(Alarm alarm) {
        alarms.remove(alarm);
        saveToDisk();
    }

    public void updateAlarm() {
        saveToDisk();
    }

    public ObservableList<Alarm> getAlarms() {
        return alarms;
    }

    // ── Persistence ─────────────────────────────────────────

    private void saveToDisk() {
        try {
            List<AlarmData> dataList = new ArrayList<>();
            for (Alarm a : alarms) {
                dataList.add(a.toData());
            }
            String json = gson.toJson(dataList);
            try (FileWriter writer = new FileWriter(SAVE_FILE)) {
                writer.write(json);
            }
        } catch (IOException e) {
            System.err.println("Failed to save alarms: " + e.getMessage());
        }
    }

    private void loadFromDisk() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) return;
        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<AlarmData>>() {}.getType();
            List<AlarmData> dataList = gson.fromJson(reader, listType);
            if (dataList != null) {
                for (AlarmData d : dataList) {
                    alarms.add(Alarm.fromData(d));
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load alarms: " + e.getMessage());
        }
    }

    // ── Alarm Checker ───────────────────────────────────────

    private void startAlarmChecker() {
        checkTimer = new Timer(true); // daemon thread
        checkTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                LocalDateTime now = LocalDateTime.now();
                LocalTime nowTime = now.toLocalTime();
                DayOfWeek today = now.getDayOfWeek();

                for (Alarm alarm : alarms) {
                    if (!alarm.isEnabled()) continue;
                    if (!alarm.shouldFireOn(today)) continue;

                    // Check if time matches (within same minute)
                    if (nowTime.getHour() == alarm.getHour()
                            && nowTime.getMinute() == alarm.getMinute()) {
                        String key = alarm.getLabel() + "-" + alarm.getHour() + ":" + alarm.getMinute()
                                + "-" + now.toLocalDate();
                        if (!firedAlarmKeys.contains(key)) {
                            firedAlarmKeys.add(key);
                            Platform.runLater(() -> {
                                soundManager.playThunderQuiet(alarm.getVolume());
                            });
                        }
                    }
                }

                // Clean old fired keys each hour
                if (nowTime.getMinute() == 0 && nowTime.getSecond() == 0) {
                    firedAlarmKeys.clear();
                }
            }
        }, 0, 1000);
    }

    public void shutdown() {
        if (checkTimer != null) checkTimer.cancel();
    }

    // ── Alarm model ─────────────────────────────────────────

    public static class Alarm {
        private String label;
        private int hour;
        private int minute;
        private boolean enabled;
        private int snoozeDurationMinutes; // 5, 10, or 15
        private double volume; // 0.0 to 1.0
        private Set<DayOfWeek> repeatDays;

        public Alarm(String label, int hour, int minute) {
            this.label = label;
            this.hour = hour;
            this.minute = minute;
            this.enabled = true;
            this.snoozeDurationMinutes = 5;
            this.volume = 0.3; // quieter by default
            this.repeatDays = EnumSet.allOf(DayOfWeek.class);
        }

        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public int getHour() { return hour; }
        public void setHour(int hour) { this.hour = hour; }
        public int getMinute() { return minute; }
        public void setMinute(int minute) { this.minute = minute; }
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public int getSnoozeDurationMinutes() { return snoozeDurationMinutes; }
        public void setSnoozeDurationMinutes(int mins) { this.snoozeDurationMinutes = mins; }
        public double getVolume() { return volume; }
        public void setVolume(double volume) { this.volume = volume; }
        public Set<DayOfWeek> getRepeatDays() { return repeatDays; }
        public void setRepeatDays(Set<DayOfWeek> days) { this.repeatDays = days; }

        public boolean shouldFireOn(DayOfWeek day) {
            return repeatDays != null && repeatDays.contains(day);
        }

        public String getTimeString() {
            return String.format("%02d:%02d", hour, minute);
        }

        public AlarmData toData() {
            AlarmData d = new AlarmData();
            d.label = label;
            d.hour = hour;
            d.minute = minute;
            d.enabled = enabled;
            d.snoozeDurationMinutes = snoozeDurationMinutes;
            d.volume = volume;
            d.repeatDays = new ArrayList<>();
            if (repeatDays != null) {
                for (DayOfWeek day : repeatDays) {
                    d.repeatDays.add(day.name());
                }
            }
            return d;
        }

        public static Alarm fromData(AlarmData d) {
            Alarm a = new Alarm(d.label, d.hour, d.minute);
            a.enabled = d.enabled;
            a.snoozeDurationMinutes = d.snoozeDurationMinutes;
            a.volume = d.volume;
            a.repeatDays = EnumSet.noneOf(DayOfWeek.class);
            if (d.repeatDays != null) {
                for (String dayStr : d.repeatDays) {
                    try {
                        a.repeatDays.add(DayOfWeek.valueOf(dayStr));
                    } catch (IllegalArgumentException ignored) {}
                }
            }
            return a;
        }
    }

    /**
     * Plain data class for Gson serialization (no JavaFX types).
     */
    public static class AlarmData {
        public String label;
        public int hour;
        public int minute;
        public boolean enabled;
        public int snoozeDurationMinutes;
        public double volume;
        public List<String> repeatDays;
    }
}
