package com.example.weeklytest.server.entities;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "subjects")
public class SubjectEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "faculty_id")
  private UserEntity faculty;

  @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<QuestionEntity> questions = new ArrayList<>();

  @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<WeeklyTestEntity> weeklyTests = new ArrayList<>();

  public SubjectEntity() {}

  public SubjectEntity(String name, UserEntity faculty) {
    this.name = name;
    this.faculty = faculty;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public UserEntity getFaculty() {
    return faculty;
  }

  public List<QuestionEntity> getQuestions() {
    return questions;
  }

  public List<WeeklyTestEntity> getWeeklyTests() {
    return weeklyTests;
  }

  public void setName(String name) {
    this.name = name;
  }
}

