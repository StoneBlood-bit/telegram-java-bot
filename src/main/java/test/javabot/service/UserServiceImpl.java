package test.javabot.service;

import test.javabot.model.User;
import test.javabot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public User getOrCreateUser(Long chatId) {
        return userRepository.findByChatId(chatId)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setChatId(chatId);
                    return userRepository.save(newUser);
                });
    }

    @Override
    public void updatePosition(Long chatId, String position) {
        User user = getOrCreateUser(chatId);
        user.setPosition(position);
        userRepository.save(user);
    }

    @Override
    public void updateBranch(Long chatId, String branch) {
        User user = getOrCreateUser(chatId);
        user.setBranch(branch);
        userRepository.save(user);
    }
}
