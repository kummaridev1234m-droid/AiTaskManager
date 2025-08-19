import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Random;

public class SmartTaskManager extends Application {

    private TableView<Task> table;
    private ObservableList<Task> taskList;
    private TextArea assistantOutput;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("🤖 Smart Task Management System with AI Assistant");

        // Task list
        taskList = FXCollections.observableArrayList();

        // Table
        table = new TableView<>();
        table.setItems(taskList);

        TableColumn<Task, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Task, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<Task, String> priorityCol = new TableColumn<>("Priority");
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));

        table.getColumns().addAll(titleCol, descCol, priorityCol);

        // Input fields
        TextField titleInput = new TextField();
        titleInput.setPromptText("Task Title");

        TextField descInput = new TextField();
        descInput.setPromptText("Description");

        ComboBox<String> priorityInput = new ComboBox<>();
        priorityInput.getItems().addAll("High", "Medium", "Low");
        priorityInput.setPromptText("Priority");

        // Buttons
        Button addButton = new Button("Add Task");
        addButton.setOnAction(e -> {
            String title = titleInput.getText();
            String desc = descInput.getText();
            String priority = priorityInput.getValue();

            if (!title.isEmpty() && priority != null) {
                taskList.add(new Task(title, desc, priority));
                titleInput.clear();
                descInput.clear();
                priorityInput.setValue(null);
                assistantOutput.appendText("✅ AI: Task added → " + title + "\n");
                showSmartAdvice();
            } else {
                showAlert("Error", "Task title and priority are required!");
            }
        });

        Button deleteButton = new Button("Delete Task");
        deleteButton.setOnAction(e -> {
            Task selectedTask = table.getSelectionModel().getSelectedItem();
            if (selectedTask != null) {
                taskList.remove(selectedTask);
                assistantOutput.appendText("🗑️ AI: Task deleted → " + selectedTask.getTitle() + "\n");
                showSmartAdvice();
            } else {
                showAlert("Error", "Please select a task to delete.");
            }
        });

        Button clearButton = new Button("Clear All Tasks");
        clearButton.setOnAction(e -> {
            taskList.clear();
            assistantOutput.appendText("⚡ AI: All tasks cleared!\n");
            showSmartAdvice();
        });

        // AI Assistant Output
        assistantOutput = new TextArea();
        assistantOutput.setEditable(false);
        assistantOutput.setPromptText("AI Assistant will give you suggestions here...");

        // Pie chart for task priorities
        PieChart chart = new PieChart();
        chart.setTitle("📊 Task Priority Distribution");
        updateChart(chart);

        taskList.addListener((javafx.collections.ListChangeListener.Change<? extends Task> c) -> {
            updateChart(chart);
        });

        // Layouts
        HBox inputBox = new HBox(10, titleInput, descInput, priorityInput, addButton, deleteButton, clearButton);
        inputBox.setPadding(new Insets(10));

        VBox layout = new VBox(10, table, inputBox, chart, new Label("🤖 AI Assistant:"), assistantOutput);
        layout.setPadding(new Insets(10));

        Scene scene = new Scene(layout, 900, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Show alerts
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // AI Habit Advice System (smarter tips)
    private void showSmartAdvice() {
        if (taskList.isEmpty()) {
            assistantOutput.appendText("💡 Tip: Start by adding at least one goal today.\n");
            return;
        }

        long highPriority = taskList.stream().filter(t -> "High".equals(t.getPriority())).count();
        if (highPriority > 3) {
            assistantOutput.appendText("⚠️ Warning: Too many high-priority tasks! Try to balance.\n");
        }

        boolean hasExercise = taskList.stream().anyMatch(t -> t.getTitle().toLowerCase().contains("exercise"));
        if (!hasExercise) {
            assistantOutput.appendText("🏃 Suggestion: Add an exercise-related task for better health.\n");
        }

        boolean hasBreak = taskList.stream().anyMatch(t -> t.getTitle().toLowerCase().contains("break"));
        if (!hasBreak) {
            assistantOutput.appendText("☕ Suggestion: Don’t forget to take small breaks.\n");
        }

        // Random motivational tip
        String[] tips = {
                "🌟 Stay consistent with your goals.",
                "🥤 Drink water while working.",
                "📅 Plan your day in advance.",
                "🎯 Focus on one task at a time.",
                "💤 Don’t forget proper rest!"
        };
        Random random = new Random();
        assistantOutput.appendText(tips[random.nextInt(tips.length)] + "\n");
    }

    // Update Pie Chart
    private void updateChart(PieChart chart) {
        long high = taskList.stream().filter(t -> "High".equals(t.getPriority())).count();
        long medium = taskList.stream().filter(t -> "Medium".equals(t.getPriority())).count();
        long low = taskList.stream().filter(t -> "Low".equals(t.getPriority())).count();

        chart.setData(FXCollections.observableArrayList(
                new PieChart.Data("High", high),
                new PieChart.Data("Medium", medium),
                new PieChart.Data("Low", low)
        ));
    }

    // Task class
    public static class Task {
        private String title;
        private String description;
        private String priority;

        public Task(String title, String description, String priority) {
            this.title = title;
            this.description = description;
            this.priority = priority;
        }

        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getPriority() { return priority; }
    }
}
