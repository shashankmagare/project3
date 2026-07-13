package com.example.weeklytest.server.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "weekly_test_questions")
public class WeeklyTestQuestionEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "weekly_test_id", nullable = false)
  private WeeklyTestEntity weeklyTest;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "question_id", nullable = false)
  private QuestionEntity question;

  @Column(name = "question_order", nullable = false)
  private int questionOrder;

  public WeeklyTestQuestionEntity() {}

  public WeeklyTestQuestionEntity(QuestionEntity question, int questionOrder) {
    this.question = question;
    this.questionOrder = questionOrder;
  }

  public Long getId() {
    return id;
  }

  public WeeklyTestEntity getWeeklyTest() {
    return weeklyTest;
  }

  public void setWeeklyTest(WeeklyTestEntity weeklyTest) {
    this.weeklyTest = weeklyTest;
  }

  public QuestionEntity getQuestion() {
    return question;
  }

  public int getQuestionOrder() {
    return questionOrder;
  }
}

