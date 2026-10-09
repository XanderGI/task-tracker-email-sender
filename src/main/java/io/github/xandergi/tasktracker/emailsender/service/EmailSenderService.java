package io.github.xandergi.tasktracker.emailsender.service;

public interface EmailSenderService {

    void send(String recipient, String title, String text);
}