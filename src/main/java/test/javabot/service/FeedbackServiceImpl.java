package test.javabot.service;

import test.javabot.controller.FeedbackController;
import test.javabot.model.Feedback;
import test.javabot.model.FeedbackRequest;
import test.javabot.model.OpenAiResponse;
import test.javabot.model.User;
import test.javabot.repository.FeedbackRepository;
import test.javabot.repository.UserRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {
    private final FeedbackRepository feedbackRepository;
    private final UserService userService;
    private final UserRepository userRepository;
    private final FeedbackController feedbackController;

    @Override
    public Feedback create(Long chatId, String message) {
        User user = userService.getOrCreateUser(chatId);

        FeedbackRequest request = new FeedbackRequest();
        request.setFeedback(message);

        OpenAiResponse analysis = feedbackController.analyze(request);


        Feedback feedback = new Feedback();
        feedback.setUser(userRepository.findByChatId(chatId).orElseThrow(
                () -> new RuntimeException("User not found :(")
        ));
        feedback.setMessage(message);
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setSentiment(analysis.getSentiment());
        feedback.setSolution(analysis.getSolution());
        feedback.setCriticalLevel(analysis.getCriticalLevel());

        return feedbackRepository.save(feedback);
    }
}
