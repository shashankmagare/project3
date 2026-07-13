package com.example.weeklytest.server.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "results",
       uniqueConstraints = @UniqueConstraint(name = "uk_student_weekly_test", columnNames = {"weekly_test_id", "student_id"}))
public class ResultEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "weekly_test_id", nullable = false)
  private WeeklyTestEntity weeklyTest;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "student_id", nullable = false)
  private UserEntity student;

  @Column(nullable = false)
  private int score;

  @Column(name = "total_questions", nullable = false)
  private int totalQuestions;

  @Column(name = "taken_at", nullable = false)
  private Instant takenAt = Instant.now();

  @OneToMany(mappedBy = "result", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<ResultAnswerEntity> answers = new ArrayList<>();

  public ResultEntity() {}

  public ResultEntity(WeeklyTestEntity weeklyTest, UserEntity student, int score, int totalQuestions) {
    this.weeklyTest = weeklyTest;
    this.student = student;
    this.score = score;
    this.totalQuestions = totalQuestions;
  }

  public Long getId() {
    return id;
  }

  public WeeklyTestEntity getWeeklyTest() {
    return weeklyTest;
  }

  public UserEntity getStudent() {
    return student;
  }

  public int getScore() {
    return score;
  }

  public int getTotalQuestions() {
    return totalQuestions;
  }

  public Instant getTakenAt() {
    return takenAt;
  }

  public List<ResultAnswerEntity> getAnswers() {
    return answers;
  }

  public void addAnswer(ResultAnswerEntity answer) {
    answers.add(answer);
    answer.setResult(this);
  }
}

