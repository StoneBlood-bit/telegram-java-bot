package test.javabot.controller;

import test.javabot.model.FeedbackRequest;
import test.javabot.model.OpenAiResponse;
import test.javabot.service.OpenAiFeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor
public class FeedbackController {
    private final OpenAiFeedbackService openAiFeedbackService;

    @PostMapping("/analyze")
    public OpenAiResponse analyze(@RequestBody FeedbackRequest request) {
        return openAiFeedbackService.analyzeFeedback(request.getFeedback());
    }
}
