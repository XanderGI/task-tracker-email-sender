package io.github.xandergi.tasktracker.emailsender.listener;

import io.github.xandergi.tasktracker.emailsender.event.EmailSendingTaskEvent;
import io.github.xandergi.tasktracker.emailsender.service.EmailSenderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailSendingTaskListener {
    private final EmailSenderService service;

    @KafkaListener(topics = "${app.kafka.topics.email-sending-tasks}")
    public void handle(EmailSendingTaskEvent event) {
        service.send(event.recipient(), event.title(), event.text());
    }
}