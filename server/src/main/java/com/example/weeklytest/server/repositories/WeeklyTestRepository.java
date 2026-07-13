package com.example.weeklytest.server.repositories;

import com.example.weeklytest.server.entities.WeeklyTestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeeklyTestRepository extends JpaRepository<WeeklyTestEntity, Long> {
  List<WeeklyTestEntity> findBySubject_Id(Long subjectId);

  List<WeeklyTestEntity> findByWeekNumber(int weekNumber);

  List<WeeklyTestEntity> findBySubject_Faculty_Id(Long facultyId);

  List<WeeklyTestEntity> findBySubject_Faculty_IdAndWeekNumber(Long facultyId, int weekNumber);

  java.util.Optional<WeeklyTestEntity> findBySubject_IdAndWeekNumber(Long subjectId, int weekNumber);
}

