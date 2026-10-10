package io.github.xandergi.tasktracker.emailsender.service.impl;

import io.github.xandergi.tasktracker.emailsender.exception.InvalidRecipientException;
import io.github.xandergi.tasktracker.emailsender.service.EmailSenderService;
import jakarta.mail.SendFailedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class EmailSenderServiceImpl implements EmailSenderService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from}")
    private String from;

    @Override
    public void send(String recipient, String title, String text) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(recipient);
        message.setSubject(title);
        message.setText(text);

        log.info("Receive event: email={}, title={}, text={}",
                recipient, title, text);

        try {
            mailSender.send(message);
        } catch (MailSendException e) {
            if (isRecipientRejected(e)) {
                throw new InvalidRecipientException(recipient, e);
            }

            throw e;
        }
    }

    private boolean isRecipientRejected(MailSendException e) {
        for (Exception ex : e.getMessageExceptions()) {
            if (ex instanceof SendFailedException sfe
                    && sfe.getInvalidAddresses() != null
                    && sfe.getInvalidAddresses().length > 0) {
                return true;
            }
        }
        return false;
    }
}