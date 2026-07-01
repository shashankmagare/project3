package com.example.weeklytest.client.ui;

import com.example.weeklytest.client.dto.*;
import com.example.weeklytest.client.net.ApiClient;
import com.example.weeklytest.client.session.AppSession;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ObservableValue;

import java.util.List;

public class FacultyView extends BorderPane {
  private final ApiClient apiClient;
  private final AppSession session;
  private final Runnable onLogout;

  private final TableView<SubjectDto> subjectsTable = new TableView<>();
  private final TableView<QuestionDto> questionsTable = new TableView<>();
  private final TableView<FacultyResultDto> resultsTable = new TableView<>();

  private final ComboBox<SubjectDto> subjectCombo = new ComboBox<>();
  private final ComboBox<WeeklyTestDto> weeklyTestCombo = new ComboBox<>();

  private final TextField newSubjectName = new TextField();

  // Question form
  private final TextField qText = new TextField();
  private final TextField optionA = new TextField();
  private final TextField optionB = new TextField();
  private final TextField optionC = new TextField();
  private final TextField optionD = new TextField();
  private final ComboBox<String> correctOptionCombo = new ComboBox<>();
  private final ComboBox<Difficulty> difficultyCombo = new ComboBox<>();

  // Generate form
  private final TextField weekNumberField = new TextField();
  private final TextField numQuestionsField = new TextField();
  private final CheckBox useDistribution = new CheckBox("Use difficulty distribution");
  private final TextField easyCountField = new TextField("0");
  private final TextField mediumCountField = new TextField("0");
  private final TextField hardCountField = new TextField("0");

  // Results stats
  private final Label avgLabel = new Label("-");
  private final Label maxLabel = new Label("-");
  private final Label minLabel = new Label("-");

  public FacultyView(ApiClient apiClient, AppSession session, Runnable onLogout) {
    this.apiClient = apiClient;
    this.session = session;
    this.onLogout = onLogout;

    setPadding(new Insets(10));

    HBox top = new HBox(10);
    Label who = new Label("Logged in as faculty: " + session.getEmail());
    Button logout = new Button("Logout");
    logout.setOnAction(e -> onLogout.run());
    top.getChildren().addAll(who, logout);
    setTop(top);

    TabPane tabs = new TabPane();
    tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
    tabs.getTabs().add(new Tab("Subjects", buildSubjectsTab()));
    tabs.getTabs().add(new Tab("Questions", buildQuestionsTab()));
    tabs.getTabs().add(new Tab("Generate", buildGenerateTab()));
    tabs.getTabs().add(new Tab("Results", buildResultsTab()));
    setCenter(tabs);

    setupTables();
    loadSubjects();
  }

  private void setupTables() {
    TableColumn<SubjectDto, String> subjectNameCol = new TableColumn<>("Subject");
    subjectNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().name()));
    TableColumn<SubjectDto, Number> subjectIdCol = new TableColumn<>("ID");
    subjectIdCol.setCellValueFactory(d -> new SimpleLongProperty(d.getValue().id()));
    subjectsTable.getColumns().addAll(subjectNameCol, subjectIdCol);
    subjectsTable.setPlaceholder(new Label("No subjects yet"));
    subjectsTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
      if (n != null) {
        subjectCombo.getSelectionModel().select(n);
        loadQuestions();
      }
    });

    TableColumn<QuestionDto, String> qTextCol = new TableColumn<>("Question");
    qTextCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().text()));
    TableColumn<QuestionDto, String> diffCol = new TableColumn<>("Difficulty");
    diffCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().difficulty().name()));
    questionsTable.getColumns().addAll(qTextCol, diffCol);
    questionsTable.setPlaceholder(new Label("Add questions for the selected subject"));

    TableColumn<FacultyResultDto, String> studentNameCol = new TableColumn<>("Student");
    studentNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().studentName()));
    TableColumn<FacultyResultDto, Number> scoreCol = new TableColumn<>("Score");
    scoreCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().score()));
    resultsTable.getColumns().addAll(studentNameCol, scoreCol);
    resultsTable.setPlaceholder(new Label("No results yet"));
  }

  private void loadSubjects() {
    Task<List<SubjectDto>> task = new Task<>() {
      @Override
      protected List<SubjectDto> call() throws Exception {
        return apiClient.getFacultySubjects(session);
      }
    };
    UiUtils.runTask(null, task, subjects -> {
      subjectsTable.getItems().setAll(subjects);
      subjectCombo.getItems().setAll(subjects);
      if (!subjects.isEmpty()) {
        subjectCombo.getSelectionModel().select(0);
        loadQuestions();
      }
      loadWeeklyTestsIntoCombo();
    });
  }

  private void loadQuestions() {
    SubjectDto subject = subjectCombo.getValue();
    if (subject == null) return;
    Task<List<QuestionDto>> task = new Task<>() {
      @Override
      protected List<QuestionDto> call() throws Exception {
        return apiClient.listQuestions(session, subject.id());
      }
    };
    UiUtils.runTask(null, task, qs -> questionsTable.getItems().setAll(qs));
  }

  private VBox buildSubjectsTab() {
    VBox root = new VBox(10);
    root.setPadding(new Insets(12));
    root.getChildren().add(subjectsTable);

    GridPane form = new GridPane();
    form.setHgap(10);
    form.setVgap(8);

    Button createBtn = new Button("Create Subject");
    createBtn.setOnAction(e -> {
      String nm = newSubjectName.getText();
      if (nm == null || nm.isBlank()) {
        UiUtils.showError("Missing fields", new IllegalArgumentException("Enter a subject name"));
        return;
      }
      SubjectCreateRequest req = new SubjectCreateRequest(nm.trim());
      Task<SubjectDto> task = new Task<>() {
        @Override
        protected SubjectDto call() throws Exception {
          return apiClient.createSubject(session, req);
        }
      };
      UiUtils.runTask(null, task, created -> {
        newSubjectName.clear();
        loadSubjects();
      });
    });

    form.add(new Label("New subject:"), 0, 0);
    form.add(newSubjectName, 1, 0);
    form.add(createBtn, 2, 0);
    root.getChildren().add(form);
    return root;
  }

  private VBox buildQuestionsTab() {
    VBox root = new VBox(12);
    root.setPadding(new Insets(12));

    HBox top = new HBox(10);
    top.getChildren().addAll(new Label("Subject:"), subjectCombo);
    Button refreshBtn = new Button("Refresh Questions");
    refreshBtn.setOnAction(e -> loadQuestions());
    top.getChildren().add(refreshBtn);
    root.getChildren().add(top);

    subjectCombo.setOnAction(e -> loadQuestions());

    GridPane form = new GridPane();
    form.setHgap(10);
    form.setVgap(8);

    qText.setPromptText("Question text");
    optionA.setPromptText("Option A");
    optionB.setPromptText("Option B");
    optionC.setPromptText("Option C");
    optionD.setPromptText("Option D");

    correctOptionCombo.getItems().addAll("A", "B", "C", "D");
    correctOptionCombo.getSelectionModel().select("A");
    difficultyCombo.getItems().addAll(Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD);
    difficultyCombo.getSelectionModel().select(Difficulty.MEDIUM);

    Button addBtn = new Button("Add Question");
    addBtn.setOnAction(e -> {
      SubjectDto subject = subjectCombo.getValue();
      if (subject == null) {
        UiUtils.showError("Choose subject", new IllegalArgumentException("Select a subject first"));
        return;
      }
      QuestionCreateRequest req = new QuestionCreateRequest(
          qText.getText(),
          optionA.getText(),
          optionB.getText(),
          optionC.getText(),
          optionD.getText(),
          correctOptionCombo.getValue(),
          difficultyCombo.getValue()
      );

      Task<QuestionDto> task = new Task<>() {
        @Override
        protected QuestionDto call() throws Exception {
          return apiClient.addQuestion(session, subject.id(), req);
        }
      };

      UiUtils.runTask(null, task, created -> {
        qText.clear();
        optionA.clear();
        optionB.clear();
        optionC.clear();
        optionD.clear();
        loadQuestions();
      });
    });

    form.add(new Label("Question:"), 0, 0);
    form.add(qText, 1, 0, 2, 1);
    form.add(new Label("Option A:"), 0, 1);
    form.add(optionA, 1, 1);
    form.add(new Label("Option B:"), 0, 2);
    form.add(optionB, 1, 2);
    form.add(new Label("Option C:"), 0, 3);
    form.add(optionC, 1, 3);
    form.add(new Label("Option D:"), 0, 4);
    form.add(optionD, 1, 4);
    form.add(new Label("Correct Option:"), 0, 5);
    form.add(correctOptionCombo, 1, 5);
    form.add(new Label("Difficulty:"), 0, 6);
    form.add(difficultyCombo, 1, 6);
    form.add(addBtn, 2, 6);

    root.getChildren().addAll(form, questionsTable);
    return root;
  }

  private VBox buildGenerateTab() {
    VBox root = new VBox(12);
    root.setPadding(new Insets(12));

    GridPane form = new GridPane();
    form.setHgap(10);
    form.setVgap(8);

    SubjectDto subject = subjectCombo.getValue();

    form.add(new Label("Subject:"), 0, 0);
    form.add(subjectCombo, 1, 0);
    form.add(new Label("Week number:"), 0, 1);
    form.add(weekNumberField, 1, 1);
    weekNumberField.setPromptText("e.g., 12");
    form.add(new Label("Num questions:"), 0, 2);
    form.add(numQuestionsField, 1, 2);
    numQuestionsField.setPromptText("e.g., 10");

    useDistribution.setSelected(false);
    easyCountField.setDisable(true);
    mediumCountField.setDisable(true);
    hardCountField.setDisable(true);

    useDistribution.setOnAction(e -> {
      boolean on = useDistribution.isSelected();
      easyCountField.setDisable(!on);
      mediumCountField.setDisable(!on);
      hardCountField.setDisable(!on);
    });

    form.add(useDistribution, 0, 3, 2, 1);
    form.add(new Label("EASY:"), 0, 4);
    form.add(easyCountField, 1, 4);
    form.add(new Label("MEDIUM:"), 0, 5);
    form.add(mediumCountField, 1, 5);
    form.add(new Label("HARD:"), 0, 6);
    form.add(hardCountField, 1, 6);

    Button generateBtn = new Button("Generate Weekly Test");
    form.add(generateBtn, 1, 7);

    generateBtn.setOnAction(e -> {
      SubjectDto selectedSubject = subjectCombo.getValue();
      if (selectedSubject == null) {
        UiUtils.showError("Choose subject", new IllegalArgumentException("Select a subject first"));
        return;
      }

      int week;
      int num;
      try {
        week = Integer.parseInt(weekNumberField.getText().trim());
        num = Integer.parseInt(numQuestionsField.getText().trim());
      } catch (Exception ex) {
        UiUtils.showError("Invalid inputs", new IllegalArgumentException("weekNumber/numQuestions must be integers"));
        return;
      }

      Integer easy = null;
      Integer medium = null;
      Integer hard = null;
      if (useDistribution.isSelected()) {
        try {
          easy = Integer.parseInt(easyCountField.getText().trim());
          medium = Integer.parseInt(mediumCountField.getText().trim());
          hard = Integer.parseInt(hardCountField.getText().trim());
        } catch (Exception ex) {
          UiUtils.showError("Invalid distribution", new IllegalArgumentException("Counts must be integers"));
          return;
        }
      }

      GenerateWeeklyTestRequest req = new GenerateWeeklyTestRequest(week, num, easy, medium, hard);
      Task<WeeklyTestDto> task = new Task<>() {
        @Override
        protected WeeklyTestDto call() throws Exception {
          return apiClient.generateWeeklyTest(session, selectedSubject.id(), req);
        }
      };

      UiUtils.runTask(null, task, created -> {
        UiUtils.showInfo("Generated", "Weekly test created for week " + created.weekNumber());
        loadWeeklyTestsIntoCombo();
      });
    });

    VBox right = new VBox(10);
    right.getChildren().addAll(new Label("My weekly tests:"), weeklyTestCombo);
    Button refreshBtn = new Button("Refresh weekly tests list");
    refreshBtn.setOnAction(e -> loadWeeklyTestsIntoCombo());
    right.getChildren().add(refreshBtn);

    HBox layout = new HBox(20, form, right);
    root.getChildren().add(layout);
    return root;
  }

  private VBox buildResultsTab() {
    VBox root = new VBox(10);
    root.setPadding(new Insets(12));

    HBox top = new HBox(10);
    top.getChildren().addAll(new Label("Weekly test:"), weeklyTestCombo);
    Button loadBtn = new Button("Load results");
    top.getChildren().add(loadBtn);
    root.getChildren().add(top);

    HBox stats = new HBox(16);
    stats.getChildren().addAll(new Label("Average:"), avgLabel, new Label("Max:"), maxLabel, new Label("Min:"), minLabel);
    root.getChildren().add(stats);

    loadBtn.setOnAction(e -> {
      WeeklyTestDto test = weeklyTestCombo.getValue();
      if (test == null) {
        UiUtils.showError("Select test", new IllegalArgumentException("Choose a weekly test first"));
        return;
      }

      Task<FacultyResultsPage> task = new Task<>() {
        @Override
        protected FacultyResultsPage call() throws Exception {
          return apiClient.getWeeklyTestResults(session, test.id());
        }
      };

      UiUtils.runTask(null, task, page -> {
        avgLabel.setText(String.format("%.2f", page.stats().averageScore()));
        maxLabel.setText(page.stats().highestScore() == null ? "-" : page.stats().highestScore().toString());
        minLabel.setText(page.stats().lowestScore() == null ? "-" : page.stats().lowestScore().toString());
        resultsTable.getItems().setAll(page.results());
      });
    });

    root.getChildren().add(resultsTable);
    return root;
  }

  private void loadWeeklyTestsIntoCombo() {
    Task<List<WeeklyTestDto>> task = new Task<>() {
      @Override
      protected List<WeeklyTestDto> call() throws Exception {
        return apiClient.listMyWeeklyTests(session);
      }
    };
    UiUtils.runTask(null, task, tests -> {
      weeklyTestCombo.getItems().setAll(tests);
      if (!tests.isEmpty()) weeklyTestCombo.getSelectionModel().select(0);
    });
  }
}

