package com.example.weeklytest.client.ui;

import com.example.weeklytest.client.dto.*;
import com.example.weeklytest.client.net.ApiClient;
import com.example.weeklytest.client.session.AppSession;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class LoginView extends BorderPane {
  private final ApiClient apiClient;
  private final Consumer<AppSession> onLoginSuccess;

  public LoginView(ApiClient apiClient, Consumer<AppSession> onLoginSuccess) {
    this.apiClient = apiClient;
    this.onLoginSuccess = onLoginSuccess;

    TabPane tabs = new TabPane();
    tabs.getTabs().add(buildLoginTab());
    tabs.getTabs().add(buildRegisterTab());
    tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

    setCenter(tabs);
    BorderPane.setMargin(tabs, new Insets(16));
  }

  private Tab buildLoginTab() {
    Tab tab = new Tab("Login");

    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(10);
    grid.setPadding(new Insets(16));

    TextField email = new TextField();
    PasswordField password = new PasswordField();
    Button loginBtn = new Button("Login");

    grid.add(new Label("Email:"), 0, 0);
    grid.add(email, 1, 0);
    grid.add(new Label("Password:"), 0, 1);
    grid.add(password, 1, 1);
    grid.add(loginBtn, 1, 2);

    loginBtn.setOnAction(e -> {
      String em = email.getText();
      String pw = password.getText();
      if (em == null || em.isBlank() || pw == null || pw.isBlank()) {
        UiUtils.showError("Missing fields", new IllegalArgumentException("Enter email and password"));
        return;
      }

      Task<LoginResponse> task = new Task<>() {
        @Override
        protected LoginResponse call() throws Exception {
          return apiClient.login(new LoginRequest(em, pw));
        }
      };

      javafx.stage.Stage st = (javafx.stage.Stage) getScene().getWindow();
      UiUtils.runTask(st, task, resp -> {
        AppSession session = new AppSession(resp.token(), resp.userId(), resp.role(), em);
        onLoginSuccess.accept(session);
      });
    });

    tab.setContent(grid);
    return tab;
  }

  private Tab buildRegisterTab() {
    Tab tab = new Tab("Register");

    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(10);
    grid.setPadding(new Insets(16));

    TextField name = new TextField();
    TextField email = new TextField();
    PasswordField password = new PasswordField();
    ComboBox<Role> role = new ComboBox<>();
    role.getItems().addAll(Role.FACULTY, Role.STUDENT);
    role.getSelectionModel().select(Role.STUDENT);

    Button registerBtn = new Button("Create Account");

    grid.add(new Label("Name:"), 0, 0);
    grid.add(name, 1, 0);
    grid.add(new Label("Email:"), 0, 1);
    grid.add(email, 1, 1);
    grid.add(new Label("Password:"), 0, 2);
    grid.add(password, 1, 2);
    grid.add(new Label("Role:"), 0, 3);
    grid.add(role, 1, 3);
    grid.add(registerBtn, 1, 4);

    registerBtn.setOnAction(e -> {
      String nm = name.getText();
      String em = email.getText();
      String pw = password.getText();
      if (nm == null || nm.isBlank() || em == null || em.isBlank() || pw == null || pw.isBlank()) {
        UiUtils.showError("Missing fields", new IllegalArgumentException("Enter name, email and password"));
        return;
      }

      Role selectedRole = role.getValue();
      Task<Void> task = new Task<>() {
        @Override
        protected Void call() throws Exception {
          apiClient.register(new RegisterRequest(nm, em, pw, selectedRole));
          return null;
        }
      };

      javafx.stage.Stage st = (javafx.stage.Stage) getScene().getWindow();
      UiUtils.runTask(st, task, ignored -> {
        Alert ok = new Alert(Alert.AlertType.INFORMATION, "Account created. Please login.");
        ok.setHeaderText("Registration successful");
        ok.showAndWait();
      });
    });

    tab.setContent(grid);
    return tab;
  }
}

