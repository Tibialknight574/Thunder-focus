package com.zenitsu.focus;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * TaskManager handles the list of tasks (Demons to be slain).
 * Demonstrates Encapsulation and Collection management.
 */
public class TaskManager {
    private static final String SAVE_FILE = System.getProperty("user.home")
            + File.separator + ".zenitsu_tasks.json";

    private final ObservableList<Task> tasks = FXCollections.observableArrayList();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public TaskManager() {
        loadFromDisk();
    }

    public void addTask(String description) {
        tasks.add(new Task(description));
        saveToDisk();
    }

    public void removeTask(Task task) {
        tasks.remove(task);
        saveToDisk();
    }

    public void clearTasks() {
        tasks.clear();
        saveToDisk();
    }

    public void renameTask(Task task, String newDescription) {
        task.setDescription(newDescription);
        saveToDisk();
    }

    public void saveToDisk() {
        try {
            List<TaskData> dataList = new ArrayList<>();
            for (Task t : tasks) {
                TaskData d = new TaskData();
                d.description = t.getDescription();
                d.isSlain = t.isSlain();
                dataList.add(d);
            }
            try (FileWriter writer = new FileWriter(SAVE_FILE)) {
                writer.write(gson.toJson(dataList));
            }
        } catch (Exception e) {
            System.err.println("Failed to save tasks: " + e.getMessage());
        }
    }

    private void loadFromDisk() {
        File file = new File(SAVE_FILE);
        if (!file.exists()) return;
        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<TaskData>>() {}.getType();
            List<TaskData> dataList = gson.fromJson(reader, listType);
            if (dataList != null) {
                for (TaskData d : dataList) {
                    Task t = new Task(d.description);
                    if (d.isSlain) t.slay();
                    tasks.add(t);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load tasks: " + e.getMessage());
        }
    }

    public ObservableList<Task> getTasks() {
        return tasks;
    }

    public static class TaskData {
        public String description;
        public boolean isSlain;
    }

    /**
     * Inner Task class demonstrating encapsulation.
     */
    public static class Task {
        private String description;
        private boolean isSlain;

        public Task(String description) {
            this.description = description;
            this.isSlain = false;
        }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public boolean isSlain() { return isSlain; }
        public void slay() { this.isSlain = true; }
    }
}
