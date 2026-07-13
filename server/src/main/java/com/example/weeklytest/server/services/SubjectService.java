package com.example.weeklytest.server.services;

import com.example.weeklytest.server.api.ApiException;
import com.example.weeklytest.server.api.dto.SubjectCreateRequest;
import com.example.weeklytest.server.api.dto.SubjectDto;
import com.example.weeklytest.server.entities.Role;
import com.example.weeklytest.server.entities.SubjectEntity;
import com.example.weeklytest.server.entities.UserEntity;
import com.example.weeklytest.server.repositories.SubjectRepository;
import com.example.weeklytest.server.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SubjectService {
  private final UserRepository userRepository;
  private final SubjectRepository subjectRepository;

  public SubjectService(UserRepository userRepository, SubjectRepository subjectRepository) {
    this.userRepository = userRepository;
    this.subjectRepository = subjectRepository;
  }

  public SubjectDto createSubject(Long facultyId, SubjectCreateRequest request) {
    UserEntity faculty = userRepository.findById(facultyId)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Faculty not found"));
    if (faculty.getRole() != Role.FACULTY) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Only faculty can create subjects");
    }

    SubjectEntity subject = new SubjectEntity(request.name(), faculty);
    subjectRepository.save(subject);

    return new SubjectDto(subject.getId(), subject.getName(), facultyId);
  }

  public List<SubjectDto> getFacultySubjects(Long facultyId) {
    return subjectRepository.findByFaculty_Id(facultyId).stream()
        .map(s -> new SubjectDto(s.getId(), s.getName(), facultyId))
        .collect(Collectors.toList());
  }
}

