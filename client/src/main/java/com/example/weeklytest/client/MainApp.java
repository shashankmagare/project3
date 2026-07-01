package com.example.weeklytest.client;

import com.example.weeklytest.client.dto.Role;
import com.example.weeklytest.client.net.ApiClient;
import com.example.weeklytest.client.session.AppSession;
import com.example.weeklytest.client.ui.FacultyView;
import com.example.weeklytest.client.ui.LoginView;
import com.example.weeklytest.client.ui.StudentView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
  private Stage stage;
  private ApiClient apiClient;
  private AppSession session;

  @Override
  public void start(Stage stage) {
    this.stage = stage;
    this.apiClient = new ApiClient();
    stage.setTitle("Weekly Test System");
    showLogin();
    stage.show();
  }

  private void showLogin() {
    LoginView view = new LoginView(apiClient, s -> {
      this.session = s;
      if (Role.valueOf(s.getRole()) == Role.FACULTY) {
        showFaculty();
      } else {
        showStudent();
      }
    });
    stage.setScene(new Scene(view, 900, 600));
  }

  private void showFaculty() {
    stage.setScene(new Scene(new FacultyView(apiClient, session, this::showLogin), 1000, 720));
  }

  private void showStudent() {
    stage.setScene(new Scene(new StudentView(apiClient, session, this::showLogin), 1000, 720));
  }

  public static void main(String[] args) {
    launch(args);
  }
}

