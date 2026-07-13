package com.example.weeklytest.server.repositories;

import com.example.weeklytest.server.entities.QuestionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<QuestionEntity, Long> {
  List<QuestionEntity> findBySubject_Id(Long subjectId);
}

