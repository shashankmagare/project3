package com.example.weeklytest.server.repositories;

import com.example.weeklytest.server.entities.SubjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectRepository extends JpaRepository<SubjectEntity, Long> {
  List<SubjectEntity> findByFaculty_Id(Long facultyId);
}

