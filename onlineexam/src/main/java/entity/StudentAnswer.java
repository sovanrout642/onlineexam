package com.sovan.onlineexam.entity;

import jakarta.persistence.*;

@Entity
public class StudentAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String selectedOption;

    // Link to Student
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id") // foreign key column
    private Student student;

    // Link to Question
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id") // foreign key column
    private Question question;

    public StudentAnswer() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }
}