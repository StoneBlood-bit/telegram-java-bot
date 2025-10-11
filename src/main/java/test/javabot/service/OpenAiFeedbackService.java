package test.javabot.service;

import io.github.cdimascio.dotenv.Dotenv;
import test.javabot.Sentiment;
import test.javabot.model.OpenAiResponse;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class OpenAiFeedbackService {
    private static final Dotenv dotenv = Dotenv.load();
    private static final String BASE_URL = "https://api.openai.com/v1/responses";
    private final WebClient webClient;

    public OpenAiFeedbackService() {
        String apiKey = dotenv.get("OPEN_AI_KEY");

        this.webClient = WebClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public OpenAiResponse analyzeFeedback(String feedbackMessage) {
        Map<String, Object> body = Map.of(
                "model", "gpt-4.1-mini",
                "input", """
                    Ти — API, яке повертає лише коректний JSON.
                    Проаналізуй цей відгук працівника і поверни **тільки** JSON-об’єкт такого формату:
                    {
                        "sentiment": "POSITIVE" | "NEGATIVE" | "NEUTRAL",
                        "criticalLevel": <число від 1 до 5>,
                        "solution": "<коротка рекомендація, як покращити ситуацію>"
                    }

                    Врахуй:
                    - sentiment описує загальну емоційну тональність фідбеку;
                    - criticalLevel відображає рівень критичності (1 — незначна, 5 — дуже критична);
                    - solution — коротка практична порада.

                    Відгук: "%s"
                    """.formatted(feedbackMessage)
        );

        String rawResponse = webClient.post()
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        String jsonPart = extractJson(rawResponse);
        return parseResponse(jsonPart);
    }

    private OpenAiResponse parseResponse(String rawResponse) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(rawResponse, OpenAiResponse.class);
        } catch (Exception e) {
            e.printStackTrace();
            OpenAiResponse fallback = new OpenAiResponse();
            fallback.setSentiment(Sentiment.NEUTRAL);
            fallback.setCriticalLevel(1);
            fallback.setSolution("Could not parse response");
            return fallback;
        }
    }

    private String extractJson(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start != -1 && end != -1 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }
}
