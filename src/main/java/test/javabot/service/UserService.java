package test.javabot.service;

import test.javabot.model.User;

public interface UserService {
    User getOrCreateUser(Long chatId);

    void updatePosition(Long chatId, String position);

    void updateBranch(Long chatId, String branch);
}
