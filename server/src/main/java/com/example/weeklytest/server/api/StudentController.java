package com.example.weeklytest.server.api;

import com.example.weeklytest.server.api.dto.*;
import com.example.weeklytest.server.security.AuthUtils;
import com.example.weeklytest.server.services.EvaluationService;
import com.example.weeklytest.server.services.ReportingService;
import com.example.weeklytest.server.services.WeeklyTestService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {
  private final AuthUtils authUtils;
  private final WeeklyTestService weeklyTestService;
  private final EvaluationService evaluationService;
  private final ReportingService reportingService;

  public StudentController(
      AuthUtils authUtils,
      WeeklyTestService weeklyTestService,
      EvaluationService evaluationService,
      ReportingService reportingService
  ) {
    this.authUtils = authUtils;
    this.weeklyTestService = weeklyTestService;
    this.evaluationService = evaluationService;
    this.reportingService = reportingService;
  }

  @GetMapping("/tests")
  public List<WeeklyTestDto> listAvailableTests(@RequestParam int weekNumber) {
    return weeklyTestService.listStudentTestsForWeek(weekNumber);
  }

  @GetMapping("/tests/{weeklyTestId}/questions")
  public TestQuestionsResponse getTestQuestions(@PathVariable Long weeklyTestId) {
    return weeklyTestService.getTestQuestionsForStudent(weeklyTestId);
  }

  @PostMapping("/tests/{weeklyTestId}/submissions")
  public SubmitTestResponse submitTest(
      @PathVariable Long weeklyTestId,
      @RequestBody @Valid SubmitTestRequest request
  ) {
    return evaluationService.submit(authUtils.currentUserId(), weeklyTestId, request);
  }

  @GetMapping("/me/results")
  public List<ResultDto> myResults() {
    return reportingService.studentMyResults(authUtils.currentUserId());
  }
}

