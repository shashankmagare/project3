package com.example.weeklytest.client.ui;

import com.example.weeklytest.client.dto.*;
import com.example.weeklytest.client.net.ApiClient;
import com.example.weeklytest.client.session.AppSession;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TakeTestView extends BorderPane {
  private final ApiClient apiClient;
  private final AppSession session;
  private final TestQuestionsResponse test;
  private final Runnable onDone;

  private final List<TestQuestionForStudentDto> questions;
  private int index = 0;
  private final Map<Long, String> selectedByQuestionId = new HashMap<>();

  private final Label header = new Label();
  private final Label questionCounter = new Label();
  private final Label questionText = new Label();

  private final RadioButton ra = new RadioButton();
  private final RadioButton rb = new RadioButton();
  private final RadioButton rc = new RadioButton();
  private final RadioButton rd = new RadioButton();
  private final ToggleGroup group = new ToggleGroup();

  private final Button prevBtn = new Button("Previous");
  private final Button nextBtn = new Button("Next");
  private final Button submitBtn = new Button("Submit");

  private final VBox evaluationBox = new VBox(10);
  private final Label scoreLabel = new Label();
  private final TextArea evaluationArea = new TextArea();

  public TakeTestView(ApiClient apiClient, AppSession session, TestQuestionsResponse test, Runnable onDone) {
    this.apiClient = apiClient;
    this.session = session;
    this.test = test;
    this.onDone = onDone;
    this.questions = test.questions();

    setPadding(new Insets(12));

    header.setText(test.subjectName() + " | Week " + test.weekNumber());
    header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
    questionText.setWrapText(true);
    evaluationArea.setEditable(false);

    setupRadioButtons();

    // Top controls
    VBox top = new VBox(8);
    top.getChildren().addAll(header, questionCounter, questionText);
    setTop(top);

    // Center (options)
    VBox center = new VBox(8);
    ra.setToggleGroup(group);
    rb.setToggleGroup(group);
    rc.setToggleGroup(group);
    rd.setToggleGroup(group);
    center.setPadding(new Insets(8, 0, 8, 0));
    center.getChildren().addAll(ra, rb, rc, rd);

    HBox nav = new HBox(10);
    nav.setPadding(new Insets(8, 0, 8, 0));

    prevBtn.setOnAction(e -> {
      saveCurrentSelection();
      if (index > 0) {
        index--;
        renderQuestion();
      }
    });

    nextBtn.setOnAction(e -> {
      saveCurrentSelection();
      if (index < questions.size() - 1) {
        index++;
        renderQuestion();
      }
    });

    submitBtn.setOnAction(e -> submit());
    nav.getChildren().addAll(prevBtn, nextBtn, submitBtn);

    VBox bottom = new VBox(12);
    bottom.getChildren().addAll(nav, evaluationBox);
    setCenter(center);
    setBottom(bottom);

    renderQuestion();
  }

  private void setupRadioButtons() {
    ra.setUserData("A");
    rb.setUserData("B");
    rc.setUserData("C");
    rd.setUserData("D");
  }

  private void saveCurrentSelection() {
    Object selected = group.getSelectedToggle() == null ? null : group.getSelectedToggle().getUserData();
    if (selected == null) return;
    String value = selected.toString();
    long qid = questions.get(index).questionId();
    selectedByQuestionId.put(qid, value);
  }

  private void renderQuestion() {
    TestQuestionForStudentDto q = questions.get(index);
    questionCounter.setText("Question " + q.questionOrder() + " of " + test.totalQuestions());
    questionText.setText(q.text());

    ra.setText("A) " + q.optionA());
    rb.setText("B) " + q.optionB());
    rc.setText("C) " + q.optionC());
    rd.setText("D) " + q.optionD());

    group.selectToggle(null);
    String selected = selectedByQuestionId.get(q.questionId());
    if (selected != null) {
      switch (selected) {
        case "A" -> group.selectToggle(ra);
        case "B" -> group.selectToggle(rb);
        case "C" -> group.selectToggle(rc);
        case "D" -> group.selectToggle(rd);
      }
    }

    prevBtn.setDisable(index == 0);
    nextBtn.setDisable(index == questions.size() - 1);

    // Hide evaluation box until submission.
    evaluationBox.getChildren().clear();
    scoreLabel.setText("");
    evaluationArea.clear();
    evaluationBox.getChildren().addAll(scoreLabel, evaluationArea);
    submitBtn.setDisable(false);
  }

  private void submit() {
    // Keep current selection up-to-date.
    saveCurrentSelection();

    // Validate all answers.
    List<Long> missing = questions.stream()
        .map(TestQuestionForStudentDto::questionId)
        .filter(qid -> !selectedByQuestionId.containsKey(qid))
        .collect(Collectors.toList());
    if (!missing.isEmpty()) {
      UiUtils.showError("Incomplete submission", new IllegalArgumentException("Please answer all questions before submitting."));
      return;
    }

    List<SubmitAnswersItem> answers = questions.stream()
        .map(q -> new SubmitAnswersItem(q.questionId(), selectedByQuestionId.get(q.questionId())))
        .collect(Collectors.toList());

    SubmitTestRequest req = new SubmitTestRequest(answers);

    submitBtn.setDisable(true);
    prevBtn.setDisable(true);
    nextBtn.setDisable(true);
    evaluationArea.setText("Submitting and evaluating...");

    Task<SubmitTestResponse> task = new Task<>() {
      @Override
      protected SubmitTestResponse call() throws Exception {
        return apiClient.submitTest(session, test.weeklyTestId(), req);
      }
    };

    UiUtils.runTask(null, task, resp -> {
      scoreLabel.setText("Score: " + resp.score() + " / " + resp.totalQuestions());
      StringBuilder sb = new StringBuilder();
      for (SubmitTestAnswerView a : resp.evaluation()) {
        sb.append("Q").append(a.questionId())
            .append(": selected=").append(a.selectedOption())
            .append(", correct=").append(a.correctOption())
            .append(a.correct() ? " (Correct)\n" : " (Wrong)\n");
      }
      evaluationArea.setText(sb.toString());

      Button backBtn = new Button("Back to dashboard");
      backBtn.setOnAction(ev -> onDone.run());
      evaluationBox.getChildren().add(backBtn);
    });
  }
}

