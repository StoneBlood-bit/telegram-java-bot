package test.javabot.service;

import test.javabot.model.Feedback;

public interface FeedbackService {
    Feedback create(Long chatId, String message);
}
