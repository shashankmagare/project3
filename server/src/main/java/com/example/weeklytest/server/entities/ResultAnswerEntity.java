package com.example.weeklytest.server.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "result_answers")
public class ResultAnswerEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "result_id", nullable = false)
  private ResultEntity result;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "question_id", nullable = false)
  private QuestionEntity question;

  @Column(name = "selected_option", nullable = false, length = 1)
  private String selectedOption;

  @Column(name = "is_correct", nullable = false)
  private boolean correct;

  @Column(name = "question_order", nullable = false)
  private int questionOrder;

  public ResultAnswerEntity() {}

  public ResultAnswerEntity(QuestionEntity question, int questionOrder, String selectedOption, boolean correct) {
    this.question = question;
    this.questionOrder = questionOrder;
    this.selectedOption = selectedOption;
    this.correct = correct;
  }

  public Long getId() {
    return id;
  }

  public ResultEntity getResult() {
    return result;
  }

  public void setResult(ResultEntity result) {
    this.result = result;
  }

  public QuestionEntity getQuestion() {
    return question;
  }

  public String getSelectedOption() {
    return selectedOption;
  }

  public boolean isCorrect() {
    return correct;
  }

  public int getQuestionOrder() {
    return questionOrder;
  }
}

