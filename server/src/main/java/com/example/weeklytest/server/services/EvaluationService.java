package com.example.weeklytest.server.services;

import com.example.weeklytest.server.api.ApiException;
import com.example.weeklytest.server.api.dto.*;
import com.example.weeklytest.server.entities.*;
import com.example.weeklytest.server.repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class EvaluationService {
  private final UserRepository userRepository;
  private final WeeklyTestRepository weeklyTestRepository;
  private final WeeklyTestQuestionRepository weeklyTestQuestionRepository;
  private final ResultRepository resultRepository;

  public EvaluationService(
      UserRepository userRepository,
      WeeklyTestRepository weeklyTestRepository,
      WeeklyTestQuestionRepository weeklyTestQuestionRepository,
      ResultRepository resultRepository
  ) {
    this.userRepository = userRepository;
    this.weeklyTestRepository = weeklyTestRepository;
    this.weeklyTestQuestionRepository = weeklyTestQuestionRepository;
    this.resultRepository = resultRepository;
  }

  public SubmitTestResponse submit(Long studentId, Long weeklyTestId, SubmitTestRequest request) {
    // Evaluate submitted MCQs and persist the attempt as Result + ResultAnswer rows.
    // Score is computed as (number of correct answers) * 1 mark per question.
    UserEntity student = userRepository.findById(studentId)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Student not found"));

    if (resultRepository.findByWeeklyTest_IdAndStudent_Id(weeklyTestId, studentId).isPresent()) {
      throw new ApiException(HttpStatus.CONFLICT, "You have already submitted for this test");
    }

    WeeklyTestEntity weeklyTest = weeklyTestRepository.findById(weeklyTestId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Weekly test not found"));

    List<WeeklyTestQuestionEntity> items = weeklyTestQuestionRepository
        .findByWeeklyTest_IdOrderByQuestionOrderAsc(weeklyTestId);
    if (items.isEmpty()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "This weekly test has no questions");
    }

    int totalQuestions = weeklyTest.getNumQuestions();
    var expectedQuestionIds = items.stream().map(it -> it.getQuestion().getId()).collect(Collectors.toSet());

    Map<Long, SubmitAnswersItem> provided = request.answers().stream()
        .collect(Collectors.toMap(SubmitAnswersItem::questionId, a -> a));

    for (Long qid : expectedQuestionIds) {
      if (!provided.containsKey(qid)) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Missing answer for questionId=" + qid);
      }
    }

    int score = 0;
    // Create and store answers for review endpoints.
    ResultEntity result = new ResultEntity(weeklyTest, student, 0, totalQuestions);

    // Maintain questionOrder for UI mapping.
    items.sort(Comparator.comparingInt(WeeklyTestQuestionEntity::getQuestionOrder));
    for (WeeklyTestQuestionEntity wtq : items) {
      QuestionEntity q = wtq.getQuestion();
      SubmitAnswersItem answer = provided.get(q.getId());
      String selected = answer.selectedOption().toUpperCase();
      String correct = q.getCorrectOption().toUpperCase();
      boolean isCorrect = selected.equals(correct);
      if (isCorrect) score += 1;

      result.addAnswer(new ResultAnswerEntity(q, wtq.getQuestionOrder(), selected, isCorrect));
    }

    // Update computed fields.
    // score is computed above; set via reflection isn't possible (fields private without setter).
    // For simplicity in this MVP, re-create result with score and reuse answers list.
    ResultEntity saved = new ResultEntity(weeklyTest, student, score, totalQuestions);
    for (var ans : result.getAnswers()) {
      saved.addAnswer(ans);
    }

    ResultEntity persisted = resultRepository.save(saved);

    List<SubmitTestAnswerView> evaluation = persisted.getAnswers().stream()
        .sorted(Comparator.comparingInt(ResultAnswerEntity::getQuestionOrder))
        .map(a -> new SubmitTestAnswerView(
            a.getQuestion().getId(),
            a.getSelectedOption(),
            a.getQuestion().getCorrectOption(),
            a.isCorrect()
        ))
        .collect(Collectors.toList());

    return new SubmitTestResponse(weeklyTestId, score, totalQuestions, evaluation);
  }
}

