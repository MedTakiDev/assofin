package com.association.assofin.shared.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
@RequiredArgsConstructor
public class MailService {
    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final MailProperties mailProperties;

    // TODO(BUG-06): unused since self-registration was removed. Rework it (name, template, subject,
    // async sending) when an invitation or password-reset email is added.
    @Async
    public void sendAccountActivationEmail(
            String to, String username, EmailTemplateName emailTemplateName, String confirmationURL, String subject) {
        String templateName;
        if (emailTemplateName == null) {
            templateName = EmailTemplateName.CONFIRM_EMAIL.name();
        } else {
            templateName = emailTemplateName.getName();
        }
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = null;
        try {
            helper = new MimeMessageHelper(
                    mimeMessage, MimeMessageHelper.MULTIPART_MODE_MIXED, StandardCharsets.UTF_8.name());
            Map<String, Object> props = new HashMap<>();
            props.put("username", username);
            props.put("confirmation_url", confirmationURL);
            Context context = new Context();
            context.setVariables(props);
            helper.setFrom(mailProperties.from());
            helper.setTo(to);
            helper.setSubject(subject);

            String template = templateEngine.process(templateName, context);
            helper.setText(template, true);
            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            // Spring's own mail exception type: GlobalExceptionHandler maps it to 503 and logs the cause.
            throw new MailPreparationException("Could not build the email", e);
        }
    }
}
