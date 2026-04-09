package com.sovan.onlineexam.service;

import com.sovan.onlineexam.entity.StudentAnswer;
import com.sovan.onlineexam.repository.StudentAnswerRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentAnswerService {

    private final StudentAnswerRepository studentAnswerRepository;

    public StudentAnswerService(StudentAnswerRepository studentAnswerRepository) {
        this.studentAnswerRepository = studentAnswerRepository;
    }

    public StudentAnswer saveAnswer(StudentAnswer answer) {
        return studentAnswerRepository.save(answer);
    }
}