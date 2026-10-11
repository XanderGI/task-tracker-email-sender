package io.github.xandergi.tasktracker.emailsender.listener;

import io.github.xandergi.tasktracker.emailsender.event.EmailSendingTaskEvent;
import io.github.xandergi.tasktracker.emailsender.exception.InvalidRecipientException;
import io.github.xandergi.tasktracker.emailsender.service.EmailSenderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailParseException;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailSendingTaskListener {
    private final EmailSenderService service;

    @RetryableTopic(
            attempts = "7",
            numPartitions = "2",
            replicationFactor = "1",
            backOff = @BackOff(delay = 1000, multiplier = 2.0, maxDelay = 30_000),
            dltStrategy = DltStrategy.FAIL_ON_ERROR,
            exclude = {MailParseException.class, MailAuthenticationException.class,
                    InvalidRecipientException.class}
    )
    @KafkaListener(topics = "${app.kafka.topics.email-sending-tasks}")
    public void handle(EmailSendingTaskEvent event) {
        service.send(event.recipient(), event.title(), event.text());
    }

    @DltHandler
    public void handleDlt(EmailSendingTaskEvent event,
                          @Header(name = KafkaHeaders.EXCEPTION_CAUSE_FQCN, required = false) String exceptionClass,
                          @Header(name = KafkaHeaders.EXCEPTION_MESSAGE, required = false) String exceptionMessage) {

        boolean badRecipient = InvalidRecipientException.class.getName().equals(exceptionClass);

        if (badRecipient) {
            log.warn("Email not delivered, bad recipient: recipient={}, cause={}",
                    event.recipient(), exceptionMessage);
        } else {
            log.error("Email moved to DLT: recipient={}, cause={}: {}",
                    event.recipient(), exceptionClass, exceptionMessage);
        }
    }
}