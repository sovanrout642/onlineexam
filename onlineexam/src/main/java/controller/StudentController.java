package com.sovan.onlineexam.controller;

import com.sovan.onlineexam.entity.Exam;
import com.sovan.onlineexam.entity.Question;
import com.sovan.onlineexam.entity.Result;
import com.sovan.onlineexam.entity.Student;
import com.sovan.onlineexam.service.ExamService;
import com.sovan.onlineexam.service.QuestionService;
import com.sovan.onlineexam.service.ResultService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final ExamService examService;
    private final QuestionService questionService;
    private final ResultService resultService;

    public StudentController(ExamService examService,
                             QuestionService questionService,
                             ResultService resultService) {
        this.examService = examService;
        this.questionService = questionService;
        this.resultService = resultService;
    }

    // ---------------- DASHBOARD ----------------
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("exams", examService.getAllExams());
        return "student_dashboard";
    }

    // ---------------- JOIN EXAM PAGE ----------------
    @GetMapping("/join-exam")
    public String joinExamPage() {
        return "take_exam"; // page where student enters examId
    }

    // ---------------- START EXAM ----------------
    // POST version (form submit)
    @PostMapping("/take-exam")
    public String startExamPost(@RequestParam Long examId, Model model) {
        Exam exam = examService.getExamById(examId);
        List<Question> questions = questionService.getQuestionsByExam(examId);

        model.addAttribute("exam", exam);
        model.addAttribute("questions", questions);
        return "exam_page";
    }

    // GET version (safe link from dashboard)
    @GetMapping("/take-exam")
    public String startExamGet(@RequestParam Long examId, Model model) {
        return startExamPost(examId, model);
    }

    // ---------------- SUBMIT EXAM ----------------
    @PostMapping("/submit-exam")
    public String submitExam(@RequestParam Long examId,
                             @RequestParam Map<String, String> allParams,
                             Model model,
                             HttpSession session) {

        List<Question> questions = questionService.getQuestionsByExam(examId);
        int score = 0;
        List<Map<String, Object>> answers = new ArrayList<>();

        for (Question q : questions) {
            String selected = allParams.getOrDefault(String.valueOf(q.getId()), "");
            String selectedText = switch (selected) {
                case "A" -> q.getOptionA();
                case "B" -> q.getOptionB();
                case "C" -> q.getOptionC();
                case "D" -> q.getOptionD();
                default -> "";
            };
            String correct = Optional.ofNullable(q.getCorrectOption()).orElse("");
            boolean isCorrect = correct.trim().equalsIgnoreCase(selectedText.trim());
            if (isCorrect) score++;

            Map<String,Object> map = new HashMap<>();
            map.put("id", q.getId());
            map.put("question", q.getQuestionText());
            map.put("optionA", q.getOptionA());
            map.put("optionB", q.getOptionB());
            map.put("optionC", q.getOptionC());
            map.put("optionD", q.getOptionD());
            map.put("selectedAnswer", selectedText);
            map.put("correctAnswer", correct);
            map.put("correct", isCorrect);
            map.put("original", selected);
            answers.add(map);
        }

        Result result = new Result();
        result.setScore(score);
        result.setExam(examService.getExamById(examId));

        Student student = (Student) session.getAttribute("loggedInStudent");
        if (student == null) {
            student = new Student();
            student.setId(1L); // fallback
        }
        result.setStudent(student);
        resultService.saveResult(result);

        session.setAttribute("lastAnswers", answers);
        session.setAttribute("lastExamId", examId);
        session.setAttribute("lastScore", score);
        session.setAttribute("lastTotal", questions.size());

        model.addAttribute("score", score);
        model.addAttribute("total", questions.size());
        model.addAttribute("examId", examId);

        return "score";
    }

    // ---------------- VIEW LAST DETAILED RESULT ----------------
    @GetMapping("/view-details")
    public String viewResultDetails(HttpSession session, Model model) {

        List<Map<String,Object>> answers = (List<Map<String,Object>>) session.getAttribute("lastAnswers");
        Long examId = (Long) session.getAttribute("lastExamId");
        Integer score = (Integer) session.getAttribute("lastScore");
        Integer total = (Integer) session.getAttribute("lastTotal");

        if (answers == null || examId == null) {
            return "redirect:/student/dashboard";
        }

        model.addAttribute("answers", answers);
        model.addAttribute("score", score);
        model.addAttribute("total", total);
        model.addAttribute("examId", examId);

        return "result_details";
    }

    // ---------------- VIEW ALL RESULTS ----------------
    @GetMapping("/results")
    public String allResults(HttpSession session, Model model) {
        Student student = (Student) session.getAttribute("loggedInStudent");
        if (student == null) return "redirect:/login";

        List<Result> results = resultService.getResultsByStudent(student.getId());
        model.addAttribute("results", results);
        return "all_results";
    }


}