package com.example.weeklytest.server.services;

import com.example.weeklytest.server.api.ApiException;
import com.example.weeklytest.server.api.dto.GenerateWeeklyTestRequest;
import com.example.weeklytest.server.api.dto.TestQuestionForStudentDto;
import com.example.weeklytest.server.api.dto.TestQuestionsResponse;
import com.example.weeklytest.server.api.dto.WeeklyTestDto;
import com.example.weeklytest.server.entities.*;
import com.example.weeklytest.server.repositories.QuestionRepository;
import com.example.weeklytest.server.repositories.SubjectRepository;
import com.example.weeklytest.server.repositories.WeeklyTestQuestionRepository;
import com.example.weeklytest.server.repositories.WeeklyTestRepository;
import com.example.weeklytest.server.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class WeeklyTestService {
  private final UserRepository userRepository;
  private final SubjectRepository subjectRepository;
  private final QuestionRepository questionRepository;
  private final WeeklyTestRepository weeklyTestRepository;
  private final WeeklyTestQuestionRepository weeklyTestQuestionRepository;

  public WeeklyTestService(
      UserRepository userRepository,
      SubjectRepository subjectRepository,
      QuestionRepository questionRepository,
      WeeklyTestRepository weeklyTestRepository,
      WeeklyTestQuestionRepository weeklyTestQuestionRepository
  ) {
    this.userRepository = userRepository;
    this.subjectRepository = subjectRepository;
    this.questionRepository = questionRepository;
    this.weeklyTestRepository = weeklyTestRepository;
    this.weeklyTestQuestionRepository = weeklyTestQuestionRepository;
  }

  public List<WeeklyTestDto> listFacultyTests(Long facultyId) {
    return weeklyTestRepository.findBySubject_Faculty_Id(facultyId).stream()
        .map(wt -> new WeeklyTestDto(wt.getId(), wt.getSubject().getId(), wt.getSubject().getName(), wt.getWeekNumber(), wt.getNumQuestions()))
        .collect(Collectors.toList());
  }

  public List<WeeklyTestDto> listStudentTestsForWeek(int weekNumber) {
    return weeklyTestRepository.findByWeekNumber(weekNumber).stream()
        .map(wt -> new WeeklyTestDto(wt.getId(), wt.getSubject().getId(), wt.getSubject().getName(), wt.getWeekNumber(), wt.getNumQuestions()))
        .collect(Collectors.toList());
  }

  /**
   * Faculty generates one weekly test for a specific subject + week.
   * The generator randomly selects MCQs from the subject's question bank (optionally by difficulty)
   * and persists the resulting test definition (WeeklyTest + WeeklyTestQuestion rows).
   */
  public WeeklyTestDto generateWeeklyTest(Long facultyId, Long subjectId, GenerateWeeklyTestRequest request) {
    var faculty = userRepository.findById(facultyId)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Faculty not found"));
    if (faculty.getRole() != Role.FACULTY) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Only faculty can generate tests");
    }

    SubjectEntity subject = subjectRepository.findById(subjectId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subject not found"));
    if (!subject.getFaculty().getId().equals(facultyId)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed for this subject");
    }

    // Ensure uniqueness: subject + weekNumber.
    if (weeklyTestRepository.findBySubject_IdAndWeekNumber(subjectId, request.weekNumber()).isPresent()) {
      throw new ApiException(HttpStatus.CONFLICT, "Weekly test already generated for this subject and week");
    }

    List<QuestionEntity> allQuestions = questionRepository.findBySubject_Id(subjectId);
    if (allQuestions.size() < request.numQuestions()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Not enough questions in bank to generate this test");
    }

    // Random selection is done here; UI later only fetches the persisted test questions.
    List<QuestionEntity> selected = selectQuestions(allQuestions, request);

    WeeklyTestEntity weeklyTest = new WeeklyTestEntity(
        subject,
        request.weekNumber(),
        request.numQuestions(),
        request.easyCount(),
        request.mediumCount(),
        request.hardCount()
    );
    for (int i = 0; i < selected.size(); i++) {
      // questionOrder is 1-based for easier UI.
      weeklyTest.addWeeklyTestQuestion(new WeeklyTestQuestionEntity(selected.get(i), i + 1));
    }

    WeeklyTestEntity saved = weeklyTestRepository.save(weeklyTest);
    return new WeeklyTestDto(
        saved.getId(),
        subject.getId(),
        subject.getName(),
        saved.getWeekNumber(),
        saved.getNumQuestions()
    );
  }

  private List<QuestionEntity> selectQuestions(List<QuestionEntity> allQuestions, GenerateWeeklyTestRequest request) {
    int num = request.numQuestions();
    boolean hasDistribution = request.easyCount() != null || request.mediumCount() != null || request.hardCount() != null;
    SecureRandom random = new SecureRandom();

    if (!hasDistribution) {
      List<QuestionEntity> copy = new ArrayList<>(allQuestions);
      java.util.Collections.shuffle(copy, random);
      return copy.subList(0, num);
    }

    int easy = request.easyCount() == null ? 0 : Math.max(0, request.easyCount());
    int medium = request.mediumCount() == null ? 0 : Math.max(0, request.mediumCount());
    int hard = request.hardCount() == null ? 0 : Math.max(0, request.hardCount());

    // Shuffle by difficulty first.
    List<QuestionEntity> easyQs = allQuestions.stream().filter(q -> q.getDifficulty() == Difficulty.EASY).collect(Collectors.toList());
    List<QuestionEntity> medQs = allQuestions.stream().filter(q -> q.getDifficulty() == Difficulty.MEDIUM).collect(Collectors.toList());
    List<QuestionEntity> hardQs = allQuestions.stream().filter(q -> q.getDifficulty() == Difficulty.HARD).collect(Collectors.toList());
    java.util.Collections.shuffle(easyQs, random);
    java.util.Collections.shuffle(medQs, random);
    java.util.Collections.shuffle(hardQs, random);

    List<QuestionEntity> selected = new ArrayList<>();
    selected.addAll(easyQs.subList(0, Math.min(easyQs.size(), easy)));
    selected.addAll(medQs.subList(0, Math.min(medQs.size(), medium)));
    selected.addAll(hardQs.subList(0, Math.min(hardQs.size(), hard)));

    // Fill remainder from remaining questions of any difficulty.
    if (selected.size() < num) {
      var selectedIds = selected.stream().map(QuestionEntity::getId).collect(java.util.stream.Collectors.toSet());
      List<QuestionEntity> remaining = allQuestions.stream()
          .filter(q -> !selectedIds.contains(q.getId()))
          .collect(Collectors.toList());
      java.util.Collections.shuffle(remaining, random);
      int needed = num - selected.size();
      selected.addAll(remaining.subList(0, Math.min(remaining.size(), needed)));
    }

    // If the distribution asked for more than numQuestions, trim to the required size.
    if (selected.size() > num) {
      java.util.Collections.shuffle(selected, random);
      selected.subList(num, selected.size()).clear();
    }

    if (selected.size() < num) {
      // If bank doesn't have enough questions for the requested distribution.
      throw new ApiException(HttpStatus.BAD_REQUEST, "Not enough questions to satisfy requested difficulty distribution");
    }

    // Stable UI order isn't essential, but keep random selection. Higher-level sorting not needed.
    return selected;
  }

  public TestQuestionsResponse getTestQuestionsForStudent(Long weeklyTestId) {
    WeeklyTestEntity test = weeklyTestRepository.findById(weeklyTestId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Weekly test not found"));

    var items = weeklyTestQuestionRepository.findByWeeklyTest_IdOrderByQuestionOrderAsc(weeklyTestId);
    List<TestQuestionForStudentDto> questions = items.stream()
        .sorted(Comparator.comparingInt(WeeklyTestQuestionEntity::getQuestionOrder))
        .map(wtq -> {
          var q = wtq.getQuestion();
          return new TestQuestionForStudentDto(
              q.getId(),
              wtq.getQuestionOrder(),
              q.getText(),
              q.getOptionA(),
              q.getOptionB(),
              q.getOptionC(),
              q.getOptionD(),
              q.getDifficulty()
          );
        })
        .collect(Collectors.toList());

    return new TestQuestionsResponse(
        test.getId(),
        test.getSubject().getId(),
        test.getSubject().getName(),
        test.getWeekNumber(),
        test.getNumQuestions(),
        questions
    );
  }
}

