package com.onepercent.one_percent.Controllers;

import com.onepercent.one_percent.models.Task;
import com.onepercent.one_percent.services.TaskService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.Alert;
import java.util.List;
import java.util.Map;

public class EmployeeKanbanController {

    @FXML private ListView<String> todoList;
    @FXML private ListView<String> progressList;
    @FXML private ListView<String> reviewList;
    @FXML private ListView<String> doneList;

    private final TaskService taskService = new TaskService();
    private int projectId;

    public void setProjectId(int id){
        this.projectId = id;
        loadKanban();
    }

    private void loadKanban(){
        try {
            Map<String, List<Task>> board = taskService.kanbanByProject(projectId);
            todoList.setItems(FXCollections.observableArrayList(
                    board.get("To-Do").stream().map(Task::getTitle).toList()));
            progressList.setItems(FXCollections.observableArrayList(
                    board.get("In Progress").stream().map(Task::getTitle).toList()));
            reviewList.setItems(FXCollections.observableArrayList(
                    board.get("Review").stream().map(Task::getTitle).toList()));
            doneList.setItems(FXCollections.observableArrayList(
                    board.get("Done").stream().map(Task::getTitle).toList()));
        } catch (Exception ex){
            new Alert(Alert.AlertType.ERROR, "Failed to load Kanban: "+ex.getMessage()).show();
        }
    }
}
