package com.example.weeklytest.server.services;

import com.example.weeklytest.server.api.ApiException;
import com.example.weeklytest.server.api.dto.*;
import com.example.weeklytest.server.entities.Role;
import com.example.weeklytest.server.entities.ResultEntity;
import com.example.weeklytest.server.entities.WeeklyTestEntity;
import com.example.weeklytest.server.repositories.ResultRepository;
import com.example.weeklytest.server.repositories.WeeklyTestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportingService {
  private final ResultRepository resultRepository;
  private final WeeklyTestRepository weeklyTestRepository;

  public ReportingService(ResultRepository resultRepository, WeeklyTestRepository weeklyTestRepository) {
    this.resultRepository = resultRepository;
    this.weeklyTestRepository = weeklyTestRepository;
  }

  public record FacultyResultsPage(ResultStatsDto stats, List<FacultyResultDto> results) {}

  public FacultyResultsPage facultyResults(Long facultyId, Long weeklyTestId) {
    WeeklyTestEntity test = weeklyTestRepository.findById(weeklyTestId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Weekly test not found"));

    if (!test.getSubject().getFaculty().getId().equals(facultyId)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed for this subject");
    }

    List<ResultEntity> results = resultRepository.findByWeeklyTest_IdOrderByTakenAtDesc(weeklyTestId);

    var scores = results.stream().map(ResultEntity::getScore).collect(Collectors.toList());
    double avg = scores.isEmpty() ? 0.0 : scores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
    Integer max = scores.isEmpty() ? null : scores.stream().max(Integer::compareTo).orElse(null);
    Integer min = scores.isEmpty() ? null : scores.stream().min(Integer::compareTo).orElse(null);

    ResultStatsDto stats = new ResultStatsDto(avg, max, min);
    List<FacultyResultDto> dtos = results.stream()
        .map(r -> new FacultyResultDto(
            r.getId(),
            r.getStudent().getId(),
            r.getStudent().getName(),
            r.getScore(),
            r.getTotalQuestions(),
            r.getTakenAt()
        ))
        .sorted(Comparator.comparing(FacultyResultDto::studentName))
        .collect(Collectors.toList());

    return new FacultyResultsPage(stats, dtos);
  }

  public List<ResultDto> studentMyResults(Long studentId) {
    return resultRepository.findByStudent_IdOrderByTakenAtDesc(studentId).stream()
        .map(r -> new ResultDto(
            r.getId(),
            r.getWeeklyTest().getId(),
            r.getWeeklyTest().getSubject().getName(),
            r.getWeeklyTest().getWeekNumber(),
            r.getScore(),
            r.getTotalQuestions(),
            r.getTakenAt()
        ))
        .collect(Collectors.toList());
  }
}

