package com.example.weeklytest.client.ui;

import com.example.weeklytest.client.dto.*;
import com.example.weeklytest.client.net.ApiClient;
import com.example.weeklytest.client.session.AppSession;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

public class StudentView extends BorderPane {
  private final ApiClient apiClient;
  private final AppSession session;
  private final Runnable onLogout;

  private final TableView<WeeklyTestDto> testsTable = new TableView<>();
  private final TableView<ResultDto> resultsTable = new TableView<>();

  private final TextField weekNumberField = new TextField();

  private final Label statusLabel = new Label("");

  private final TabPane mainTabs = new TabPane();

  public StudentView(ApiClient apiClient, AppSession session, Runnable onLogout) {
    this.apiClient = apiClient;
    this.session = session;
    this.onLogout = onLogout;

    setPadding(new Insets(10));

    HBox top = new HBox(10);
    Label who = new Label("Logged in as student: " + session.getEmail());
    Button logout = new Button("Logout");
    logout.setOnAction(e -> onLogout.run());
    top.getChildren().addAll(who, logout);
    setTop(top);

    mainTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
    mainTabs.getTabs().add(new Tab("Available Tests", buildAvailableTestsTab()));
    mainTabs.getTabs().add(new Tab("My Results", buildMyResultsTab()));
    setCenter(mainTabs);

    setupTables();
    weekNumberField.setText(String.valueOf(currentIsoWeek()));

    loadMyResults();
    loadAvailableTests();
  }

  private void setupTables() {
    testsTable.setPlaceholder(new Label("No weekly tests available for this week"));
    TableColumn<WeeklyTestDto, String> subjectCol = new TableColumn<>("Subject");
    subjectCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().subjectName()));
    TableColumn<WeeklyTestDto, Number> weekCol = new TableColumn<>("Week");
    weekCol.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().weekNumber()));
    TableColumn<WeeklyTestDto, Number> totalCol = new TableColumn<>("Questions");
    totalCol.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().numQuestions()));
    testsTable.getColumns().addAll(subjectCol, weekCol, totalCol);

    resultsTable.setPlaceholder(new Label("No submissions yet"));
    TableColumn<ResultDto, String> subjectNameCol = new TableColumn<>("Subject");
    subjectNameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().subjectName()));
    TableColumn<ResultDto, Number> scoreCol = new TableColumn<>("Score");
    scoreCol.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().score()));
    TableColumn<ResultDto, Number> weekResultCol = new TableColumn<>("Week");
    weekResultCol.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().weekNumber()));
    resultsTable.getColumns().addAll(subjectNameCol, scoreCol, weekResultCol);
  }

  private VBox buildAvailableTestsTab() {
    VBox root = new VBox(10);
    root.setPadding(new Insets(12));

    HBox controls = new HBox(10);
    Button loadBtn = new Button("Load Tests");
    Button takeBtn = new Button("Take Selected Test");
    controls.getChildren().addAll(new Label("Week:"), weekNumberField, loadBtn, takeBtn);

    loadBtn.setOnAction(e -> loadAvailableTests());
    takeBtn.setOnAction(e -> {
      WeeklyTestDto selected = testsTable.getSelectionModel().getSelectedItem();
      if (selected == null) {
        UiUtils.showError("Select test", new IllegalArgumentException("Choose a test from the table first"));
        return;
      }
      loadQuestionsAndOpenTakeTest(selected);
    });

    root.getChildren().addAll(controls, testsTable, statusLabel);
    return root;
  }

  private VBox buildMyResultsTab() {
    VBox root = new VBox(10);
    root.setPadding(new Insets(12));

    Button refresh = new Button("Refresh My Results");
    refresh.setOnAction(e -> loadMyResults());

    root.getChildren().addAll(refresh, resultsTable);
    return root;
  }

  private int currentIsoWeek() {
    WeekFields wf = WeekFields.ISO;
    return LocalDate.now().get(wf.weekOfWeekBasedYear());
  }

  private void loadAvailableTests() {
    int week;
    try {
      week = Integer.parseInt(weekNumberField.getText().trim());
    } catch (Exception ex) {
      UiUtils.showError("Invalid week number", new IllegalArgumentException("Enter a numeric week number"));
      return;
    }

    statusLabel.setText("Loading available tests...");
    Task<List<WeeklyTestDto>> task = new Task<>() {
      @Override
      protected List<WeeklyTestDto> call() throws Exception {
        return apiClient.listAvailableTests(session, week);
      }
    };
    UiUtils.runTask(null, task, tests -> {
      testsTable.getItems().setAll(tests);
      statusLabel.setText("");
    });
  }

  private void loadMyResults() {
    Task<List<ResultDto>> task = new Task<>() {
      @Override
      protected List<ResultDto> call() throws Exception {
        return apiClient.myResults(session);
      }
    };
    UiUtils.runTask(null, task, results -> resultsTable.getItems().setAll(results));
  }

  private void loadQuestionsAndOpenTakeTest(WeeklyTestDto test) {
    statusLabel.setText("Loading test questions...");
    Task<TestQuestionsResponse> task = new Task<>() {
      @Override
      protected TestQuestionsResponse call() throws Exception {
        return apiClient.getTestQuestions(session, test.id());
      }
    };

    UiUtils.runTask(null, task, resp -> {
      statusLabel.setText("");
      TakeTestView takeView = new TakeTestView(
          apiClient,
          session,
          resp,
          () -> {
            // After submission, return to student dashboard and refresh lists.
            setCenter(mainTabs);
            loadAvailableTests();
            loadMyResults();
          }
      );
      setCenter(takeView);
    });
  }
}

