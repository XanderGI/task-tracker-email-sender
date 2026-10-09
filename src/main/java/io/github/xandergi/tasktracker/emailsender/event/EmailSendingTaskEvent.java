package io.github.xandergi.tasktracker.emailsender.event;

public record EmailSendingTaskEvent(
        String recipient,
        String title,
        String text
) {
}