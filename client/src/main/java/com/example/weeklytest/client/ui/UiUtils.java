package com.example.weeklytest.client.ui;

import com.example.weeklytest.client.net.ApiException;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class UiUtils {

  public static void showError(String header, Throwable ex) {
    String msg = ex.getMessage() == null ? ex.toString() : ex.getMessage();
    if (ex instanceof ApiException apiEx) {
      msg = "HTTP " + apiEx.getHttpStatus() + ": " + msg;
    }
    Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
    alert.setHeaderText(header);
    alert.showAndWait();
  }

  public static void showInfo(String header, String message) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
    alert.setHeaderText(header);
    alert.showAndWait();
  }

  public static <T> void runTask(javafx.stage.Stage stage, Task<T> task, java.util.function.Consumer<T> onSuccess) {
    task.setOnSucceeded(e -> onSuccess.accept(task.getValue()));
    task.setOnFailed(e -> showError("Request failed", task.getException()));
    new Thread(task).start();
  }
}

