package com.mytech.employee.controller;

import com.mytech.employee.service.EmailService;
import com.mytech.employee.service.ExcelService;
import jakarta.mail.MessagingException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
public class EmailController {

    private final EmailService emailService;
    private final ExcelService excelService;

    public EmailController(EmailService emailService, ExcelService excelService) {
        this.emailService = emailService;
        this.excelService = excelService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/upload-excel")
    public String uploadExcel(@RequestParam("file") MultipartFile file, Model model) {
        try {
            excelService.importEmails(file);
            model.addAttribute("message", "Emails imported successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error importing emails: " + e.getMessage());
        }
        return "index";
    }

    @PostMapping("/send-emails")
    public String sendEmails(@RequestParam("subject") String subject,
                             @RequestParam("body") String body,
                             @RequestParam(value = "resume", required = false) MultipartFile resume,
                             Model model) {
        try {
            emailService.sendBulkEmails(subject, body, resume);
            model.addAttribute("message", "Emails sent successfully!");
        } catch (IOException | MessagingException e) {
            e.printStackTrace();
            model.addAttribute("error", "Error sending emails: " + e.getMessage());
        }
        return "index";
    }
}
