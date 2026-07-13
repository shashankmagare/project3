package com.example.weeklytest.server.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "weekly_tests",
       uniqueConstraints = @UniqueConstraint(name = "uk_subject_week", columnNames = {"subject_id", "week_number"}))
public class WeeklyTestEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "subject_id", nullable = false)
  private SubjectEntity subject;

  @Column(name = "week_number", nullable = false)
  private int weekNumber;

  @Column(name = "num_questions", nullable = false)
  private int numQuestions;

  @Column(name = "easy_count")
  private Integer easyCount;

  @Column(name = "medium_count")
  private Integer mediumCount;

  @Column(name = "hard_count")
  private Integer hardCount;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  @OneToMany(mappedBy = "weeklyTest", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<WeeklyTestQuestionEntity> weeklyTestQuestions = new ArrayList<>();

  public WeeklyTestEntity() {}

  public WeeklyTestEntity(SubjectEntity subject, int weekNumber, int numQuestions,
                            Integer easyCount, Integer mediumCount, Integer hardCount) {
    this.subject = subject;
    this.weekNumber = weekNumber;
    this.numQuestions = numQuestions;
    this.easyCount = easyCount;
    this.mediumCount = mediumCount;
    this.hardCount = hardCount;
  }

  public Long getId() {
    return id;
  }

  public SubjectEntity getSubject() {
    return subject;
  }

  public int getWeekNumber() {
    return weekNumber;
  }

  public int getNumQuestions() {
    return numQuestions;
  }

  public Integer getEasyCount() {
    return easyCount;
  }

  public Integer getMediumCount() {
    return mediumCount;
  }

  public Integer getHardCount() {
    return hardCount;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public List<WeeklyTestQuestionEntity> getWeeklyTestQuestions() {
    return weeklyTestQuestions;
  }

  public void addWeeklyTestQuestion(WeeklyTestQuestionEntity entity) {
    weeklyTestQuestions.add(entity);
    entity.setWeeklyTest(this);
  }
}

