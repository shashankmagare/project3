package com.example.weeklytest.server.repositories;

import com.example.weeklytest.server.entities.WeeklyTestQuestionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeeklyTestQuestionRepository extends JpaRepository<WeeklyTestQuestionEntity, Long> {
  List<WeeklyTestQuestionEntity> findByWeeklyTest_IdOrderByQuestionOrderAsc(Long weeklyTestId);
}

