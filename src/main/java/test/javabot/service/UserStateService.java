package test.javabot.service;

import test.javabot.UserState;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class UserStateService {
    private final Map<Long, UserState> userStates = new ConcurrentHashMap<>();

    public void setUserState(Long chatId, UserState state) {
        userStates.put(chatId, state);
    }

    public UserState getUserState(Long chatId) {
        return userStates.getOrDefault(chatId, UserState.DEFAULT);
    }

    public void resetUserState(Long chatId) {
        userStates.put(chatId, UserState.DEFAULT);
    }
}
