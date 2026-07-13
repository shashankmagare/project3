package com.example.weeklytest.server.repositories;

import com.example.weeklytest.server.entities.ResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResultRepository extends JpaRepository<ResultEntity, Long> {
  Optional<ResultEntity> findByWeeklyTest_IdAndStudent_Id(Long weeklyTestId, Long studentId);

  List<ResultEntity> findByStudent_IdOrderByTakenAtDesc(Long studentId);

  List<ResultEntity> findByWeeklyTest_IdOrderByTakenAtDesc(Long weeklyTestId);
}

