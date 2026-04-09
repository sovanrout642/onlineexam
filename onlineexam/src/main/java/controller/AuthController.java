package com.sovan.onlineexam.controller;

import com.sovan.onlineexam.entity.Admin;
import com.sovan.onlineexam.entity.Student;
import com.sovan.onlineexam.service.AdminService;
import com.sovan.onlineexam.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final AdminService adminService;
    private final StudentService studentService;

    public AuthController(AdminService adminService, StudentService studentService) {
        this.adminService = adminService;
        this.studentService = studentService;
    }

    // Login page
    @GetMapping("/")
    public String loginPage() {
        return "login";
    }

    // Handle login
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam String role,
                        HttpSession session,
                        Model model) {

        if ("ADMIN".equals(role)) {
            Admin admin = adminService.getAdminByUsername(username);
            if (admin != null && admin.getPassword().equals(password)) {
                session.setAttribute("adminId", admin.getId());
                return "redirect:/admin/dashboard";
            } else {
                model.addAttribute("error", "Invalid admin credentials");
                return "login";
            }
        } else if ("STUDENT".equals(role)) {
            Student student = studentService.getStudentByEmail(username);
            if (student != null && student.getPassword().equals(password)) {
                session.setAttribute("studentId", student.getId());
                return "redirect:/student/dashboard";
            } else {
                model.addAttribute("error", "Invalid student credentials");
                return "login";
            }
        }

        model.addAttribute("error", "Please select a valid role");
        return "login";
    }

    // Registration page
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // ✅ FIXED REGISTRATION
    @PostMapping("/register")
    public String register(@RequestParam String name,   //  added
                           @RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String role,
                           Model model) {

        if ("ADMIN".equals(role)) {
            Admin admin = new Admin();
            admin.setUsername(username);
            admin.setPassword(password);
            adminService.saveAdmin(admin);

        } else if ("STUDENT".equals(role)) {
            Student student = new Student();
            student.setName(name);  // ✅ IMPORTANT FIX
            student.setEmail(username);
            student.setPassword(password);
            studentService.registerStudent(student);

        } else {
            model.addAttribute("error", "Please select a valid role");
            return "register";
        }

        return "redirect:/";
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}