package test.javabot.model;

import test.javabot.Sentiment;
import lombok.Data;

@Data
public class OpenAiResponse {
    private Sentiment sentiment;
    private int criticalLevel;
    private String solution;
}
