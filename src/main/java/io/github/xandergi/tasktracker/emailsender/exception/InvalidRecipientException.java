package io.github.xandergi.tasktracker.emailsender.exception;

public class InvalidRecipientException extends RuntimeException {
    public InvalidRecipientException(String recipient, Throwable cause) {
        super("Recipient rejected: %s".formatted(recipient), cause);
    }
}