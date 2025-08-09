package com.mytech.employee.service;

import com.mytech.employee.model.Receiptent;
import com.mytech.employee.repository.ReceiptentRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final ReceiptentRepository receiptentRepository;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine, ReceiptentRepository receiptentRepository) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.receiptentRepository = receiptentRepository;
    }

    public void sendBulkEmails(String subject, String messageBody, MultipartFile resumeFile) throws IOException, MessagingException {
        List<Receiptent> recipients = receiptentRepository.findAll();

        for (Receiptent recipient : recipients) {
            sendEmailWithAttachment(recipient.getEmail(), subject, messageBody, resumeFile);
            recipient.setSent(true);
            receiptentRepository.save(recipient);
        }
    }

    public void sendEmailWithAttachment(String to, String subject, String messageBody, MultipartFile resumeFile)
            throws MessagingException, IOException {

        MimeMessage mimeMessage = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject(subject);

        // Prepare HTML content from Thymeleaf template
        Context context = new Context();
        context.setVariable("messageBody", messageBody);
        String htmlContent = templateEngine.process("email/email-template", context);
        helper.setText(htmlContent, true);

        // Attach resume file if provided
        if (resumeFile != null && !resumeFile.isEmpty()) {
            InputStreamSource attachment = new ByteArrayResource(resumeFile.getBytes());
            helper.addAttachment(resumeFile.getOriginalFilename(), attachment);
        }

        mailSender.send(mimeMessage);
    }
}
