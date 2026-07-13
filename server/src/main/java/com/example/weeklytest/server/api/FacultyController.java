package com.example.weeklytest.server.api;

import com.example.weeklytest.server.api.dto.*;
import com.example.weeklytest.server.security.AuthUtils;
import com.example.weeklytest.server.services.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
@PreAuthorize("hasRole('FACULTY')")
public class FacultyController {
  private final AuthUtils authUtils;
  private final SubjectService subjectService;
  private final QuestionService questionService;
  private final WeeklyTestService weeklyTestService;
  private final ReportingService reportingService;

  public FacultyController(
      AuthUtils authUtils,
      SubjectService subjectService,
      QuestionService questionService,
      WeeklyTestService weeklyTestService,
      ReportingService reportingService
  ) {
    this.authUtils = authUtils;
    this.subjectService = subjectService;
    this.questionService = questionService;
    this.weeklyTestService = weeklyTestService;
    this.reportingService = reportingService;
  }

  @GetMapping("/subjects")
  public List<SubjectDto> getMySubjects() {
    return subjectService.getFacultySubjects(authUtils.currentUserId());
  }

  @PostMapping("/subjects")
  @ResponseStatus(HttpStatus.CREATED)
  public SubjectDto createSubject(@RequestBody @Valid SubjectCreateRequest request) {
    return subjectService.createSubject(authUtils.currentUserId(), request);
  }

  @PostMapping("/subjects/{subjectId}/questions")
  @ResponseStatus(HttpStatus.CREATED)
  public QuestionDto addQuestion(
      @PathVariable Long subjectId,
      @RequestBody @Valid QuestionCreateRequest request
  ) {
    return questionService.addQuestion(authUtils.currentUserId(), subjectId, request);
  }

  @GetMapping("/subjects/{subjectId}/questions")
  public List<QuestionDto> listQuestions(@PathVariable Long subjectId) {
    return questionService.listQuestions(authUtils.currentUserId(), subjectId);
  }

  @PostMapping("/subjects/{subjectId}/weekly-tests")
  @ResponseStatus(HttpStatus.CREATED)
  public WeeklyTestDto generateWeeklyTest(
      @PathVariable Long subjectId,
      @RequestBody @Valid GenerateWeeklyTestRequest request
  ) {
    return weeklyTestService.generateWeeklyTest(authUtils.currentUserId(), subjectId, request);
  }

  @GetMapping("/weekly-tests")
  public List<WeeklyTestDto> listMyWeeklyTests() {
    return weeklyTestService.listFacultyTests(authUtils.currentUserId());
  }

  @GetMapping("/weekly-tests/{testId}/results")
  // Faculty can open a generated weekly test to see each student's score + basic stats.
  public ReportingService.FacultyResultsPage weeklyTestResults(@PathVariable Long testId) {
    return reportingService.facultyResults(authUtils.currentUserId(), testId);
  }
}

