package com.example.weeklytest.server.services;

import com.example.weeklytest.server.api.ApiException;
import com.example.weeklytest.server.api.dto.QuestionCreateRequest;
import com.example.weeklytest.server.api.dto.QuestionDto;
import com.example.weeklytest.server.entities.Difficulty;
import com.example.weeklytest.server.entities.QuestionEntity;
import com.example.weeklytest.server.entities.Role;
import com.example.weeklytest.server.entities.SubjectEntity;
import com.example.weeklytest.server.entities.UserEntity;
import com.example.weeklytest.server.repositories.QuestionRepository;
import com.example.weeklytest.server.repositories.SubjectRepository;
import com.example.weeklytest.server.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuestionService {
  private final UserRepository userRepository;
  private final SubjectRepository subjectRepository;
  private final QuestionRepository questionRepository;

  public QuestionService(UserRepository userRepository, SubjectRepository subjectRepository, QuestionRepository questionRepository) {
    this.userRepository = userRepository;
    this.subjectRepository = subjectRepository;
    this.questionRepository = questionRepository;
  }

  public QuestionDto addQuestion(Long facultyId, Long subjectId, QuestionCreateRequest request) {
    UserEntity faculty = userRepository.findById(facultyId)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Faculty not found"));
    if (faculty.getRole() != Role.FACULTY) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Only faculty can add questions");
    }

    SubjectEntity subject = subjectRepository.findById(subjectId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subject not found"));
    if (subject.getFaculty().getId() == null || !subject.getFaculty().getId().equals(facultyId)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed for this subject");
    }

    Difficulty difficulty = request.difficulty() == null ? Difficulty.MEDIUM : request.difficulty();
    String correctOption = request.correctOption().toUpperCase();

    QuestionEntity entity = new QuestionEntity(
        subject,
        request.text(),
        request.optionA(),
        request.optionB(),
        request.optionC(),
        request.optionD(),
        correctOption,
        difficulty
    );
    questionRepository.save(entity);

    return new QuestionDto(
        entity.getId(),
        entity.getText(),
        entity.getOptionA(),
        entity.getOptionB(),
        entity.getOptionC(),
        entity.getOptionD(),
        entity.getCorrectOption(),
        entity.getDifficulty()
    );
  }

  public List<QuestionDto> listQuestions(Long facultyId, Long subjectId) {
    // Ensure access.
    SubjectEntity subject = subjectRepository.findById(subjectId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subject not found"));
    if (subject.getFaculty().getId() == null || !subject.getFaculty().getId().equals(facultyId)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed for this subject");
    }

    return questionRepository.findBySubject_Id(subjectId).stream()
        .map(q -> new QuestionDto(
            q.getId(), q.getText(),
            q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(),
            q.getCorrectOption(), q.getDifficulty()
        ))
        .collect(Collectors.toList());
  }
}

