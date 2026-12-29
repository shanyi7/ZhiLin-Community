package com.zhilin.community.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    public void sendCaptchaEmail(String toEmail, String code, String title) throws MessagingException {
        if (!StringUtils.hasText(fromEmail) || !StringUtils.hasText(mailPassword) || mailPassword.startsWith("your_")) {
            log.warn("[DEV MAIL FALLBACK] 未配置真实SMTP凭据，跳过邮件发送。收件人: {}, 主题: {}, 验证码: {}", toEmail, title, code);
            return;
        }

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        Context context = new Context();
        context.setVariable("code", code);
        String htmlContent = templateEngine.process("email/verification", context);

        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject(title);
        // Spring MimeMessageHelper 要求先 setText 再 addInline，才能正确解析 cid 内嵌图片
        helper.setText(htmlContent, true);
        ClassPathResource logo = new ClassPathResource("static/logo.jpg");
        if (logo.exists()) {
            helper.addInline("logo", logo);
        }

        mailSender.send(message);
    }
}
