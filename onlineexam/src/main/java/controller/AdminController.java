package com.sovan.onlineexam.controller;

import com.sovan.onlineexam.entity.Exam;
import com.sovan.onlineexam.entity.Question;
import com.sovan.onlineexam.entity.Result;
import com.sovan.onlineexam.service.ExamService;
import com.sovan.onlineexam.service.QuestionService;
import com.sovan.onlineexam.service.ResultService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ExamService examService;
    private final QuestionService questionService;
    private final ResultService resultService;

    public AdminController(ExamService examService, QuestionService questionService, ResultService resultService) {
        this.examService = examService;
        this.questionService = questionService;
        this.resultService = resultService;
    }

    // ---------------- Dashboard ----------------
    @GetMapping("/dashboard")
    public String dashboard() {
        return "admin_dashboard";
    }

    // ---------------- Create Exam ----------------
    @GetMapping("/create-exam")
    public String createExamPage(Model model) {
        model.addAttribute("exam", new Exam());
        return "create_exam";
    }

    @PostMapping("/create-exam")
    public String saveExam(@ModelAttribute Exam exam) {
        exam.setTotalQuestions(exam.getNumQuestions()); // totalQuestions = numQuestions
        Exam savedExam = examService.createExam(exam);
        return "redirect:/admin/add-question/" + savedExam.getId();
    }

    // ---------------- Exam List ----------------
    @GetMapping("/exam-list")
    public String examList(Model model) {
        model.addAttribute("exams", examService.getAllExams());
        return "exam_list";
    }

    // ---------------- Add Question ----------------
    @GetMapping("/add-question/{examId}")
    public String addQuestionPage(@PathVariable Long examId, Model model) {
        Exam exam = examService.getExamById(examId);
        long currentCount = questionService.countQuestionsByExam(examId);

        model.addAttribute("examId", examId);
        model.addAttribute("question", new Question());
        model.addAttribute("currentCount", currentCount);
        model.addAttribute("totalQuestions", exam.getTotalQuestions());

        return "add_questions";
    }

    @PostMapping("/add-question")
    public String saveQuestion(@RequestParam Long examId,
                               @ModelAttribute Question question,
                               Model model) {

        questionService.saveQuestion(examId, question);

        long currentCount = questionService.countQuestionsByExam(examId);
        Exam exam = examService.getExamById(examId);

        if (currentCount >= exam.getTotalQuestions()) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("examId", examId);
        model.addAttribute("question", new Question());
        model.addAttribute("currentCount", currentCount);
        model.addAttribute("totalQuestions", exam.getTotalQuestions());

        return "add_questions";
    }

    // ---------------- View Exam Results ----------------
    @GetMapping("/exam-results/{examId}")
    public String examResults(@PathVariable Long examId, Model model) {
        List<Result> results = resultService.getResultsByExam(examId);
        model.addAttribute("results", results);
        return "exam_results";
    }
}