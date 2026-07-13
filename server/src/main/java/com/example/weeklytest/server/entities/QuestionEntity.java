package com.example.weeklytest.server.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "questions")
public class QuestionEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "subject_id", nullable = false)
  private SubjectEntity subject;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String text;

  @Column(name = "option_a", nullable = false)
  private String optionA;

  @Column(name = "option_b", nullable = false)
  private String optionB;

  @Column(name = "option_c", nullable = false)
  private String optionC;

  @Column(name = "option_d", nullable = false)
  private String optionD;

  /**
   * Expected values: "A" | "B" | "C" | "D".
   */
  @Column(name = "correct_option", nullable = false, length = 1)
  private String correctOption;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Difficulty difficulty;

  public QuestionEntity() {}

  public QuestionEntity(SubjectEntity subject, String text, String optionA, String optionB, String optionC, String optionD,
                          String correctOption, Difficulty difficulty) {
    this.subject = subject;
    this.text = text;
    this.optionA = optionA;
    this.optionB = optionB;
    this.optionC = optionC;
    this.optionD = optionD;
    this.correctOption = correctOption;
    this.difficulty = difficulty;
  }

  public Long getId() {
    return id;
  }

  public SubjectEntity getSubject() {
    return subject;
  }

  public String getText() {
    return text;
  }

  public String getOptionA() {
    return optionA;
  }

  public String getOptionB() {
    return optionB;
  }

  public String getOptionC() {
    return optionC;
  }

  public String getOptionD() {
    return optionD;
  }

  public String getCorrectOption() {
    return correctOption;
  }

  public Difficulty getDifficulty() {
    return difficulty;
  }

  public void setText(String text) {
    this.text = text;
  }

  public void setOptionA(String optionA) {
    this.optionA = optionA;
  }

  public void setOptionB(String optionB) {
    this.optionB = optionB;
  }

  public void setOptionC(String optionC) {
    this.optionC = optionC;
  }

  public void setOptionD(String optionD) {
    this.optionD = optionD;
  }

  public void setCorrectOption(String correctOption) {
    this.correctOption = correctOption;
  }

  public void setDifficulty(Difficulty difficulty) {
    this.difficulty = difficulty;
  }
}

