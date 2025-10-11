package test.javabot.bot;

import io.github.cdimascio.dotenv.Dotenv;
import test.javabot.UserState;
import test.javabot.model.Feedback;
import test.javabot.repository.UserRepository;
import test.javabot.service.FeedbackService;
import test.javabot.service.GoogleDocsService;
import test.javabot.service.UserService;
import test.javabot.service.UserStateService;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
@RequiredArgsConstructor
public class UpdateConsumer implements LongPollingSingleThreadUpdateConsumer {
    private static final Dotenv dotenv = Dotenv.load();
    private final TelegramClient telegramClient = new OkHttpTelegramClient(dotenv.get("TELEGRAM_BOT_API_KEY"));
    private final UserStateService userStateService;
    private final UserService userService;
    private final FeedbackService feedbackService;
    private final GoogleDocsService docsService;
    private final UserRepository userRepository;


    @Override
    public void consume(Update update) {
        if (update.hasMessage()) {
            try {
                handleMessage(update);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else if (update.hasCallbackQuery()) {
            handleCallback(update);
        }
    }

    private void handleMessage(Update update) throws IOException {
        String messageText = update.getMessage().getText();
        Long chatId = update.getMessage().getChatId();

        boolean existsUser = userRepository.existsByChatId(chatId);

        UserState state = userStateService.getUserState(chatId);

        if (existsUser && state == UserState.DEFAULT) {
            userStateService.setUserState(chatId, UserState.AWAITING_FEEDBACK);
            sendMessage(chatId, "Привіт! Введіть, будь ласка, свій відгук");
            return;
        }

        switch (state) {
            case DEFAULT -> {
                if ("/start".equalsIgnoreCase(messageText)) {
                    sendListOfPositions(chatId);
                } else {
                    sendMessage(chatId, "Натисніть /start, щоб почати");
                }
            }
            case AWAITING_BRANCH -> {
                sendMessage(chatId, "Дякуємо! Тепер напишіть ваш відгук");
                userService.updateBranch(chatId, messageText);
                userStateService.setUserState(chatId, UserState.AWAITING_FEEDBACK);
            }
            case AWAITING_FEEDBACK -> {
                Feedback feedback = feedbackService.create(chatId, messageText);
                docsService.createFeedbackDoc(feedback);
                sendMessage(chatId, "Дякуємо за відгук!\n" +
                        "Сентимент: " + feedback.getSentiment() +
                        "\nКритичність: " + feedback.getCriticalLevel() +
                        "\nРекомендація: " + feedback.getSolution());
                userStateService.resetUserState(chatId);
            }
        }
    }

    private void handleCallback(Update update) {
        String callbackData = update.getCallbackQuery().getData();
        Long chatId = update.getCallbackQuery().getMessage().getChatId();

        if (callbackData.startsWith("position_")) {
            String position = callbackData.replace("position_", "");
            userService.updatePosition(chatId, position);
            sendMessage(chatId, "Ви обрали позицію: " + position
                    + "\nБудь ласка, введіть назву вашого відділення");
            userStateService.setUserState(chatId, UserState.AWAITING_BRANCH);
        }
    }

    private void sendListOfPositions(Long chatId) {
        SendMessage message = SendMessage.builder()
                .text("Привіт, оберіть свою позицію :))")
                .chatId(chatId)
                .build();

        InlineKeyboardButton mechanicButton = InlineKeyboardButton.builder()
                .text("Механік")
                .callbackData("position_mechanic")
                .build();
        InlineKeyboardButton electricianButton = InlineKeyboardButton.builder()
                .text("Електрик")
                .callbackData("position_electrician")
                .build();
        InlineKeyboardButton managerButton = InlineKeyboardButton.builder()
                .text("Менеджер")
                .callbackData("position_manager")
                .build();

        List<InlineKeyboardRow> keyboardRows = List.of(
                new InlineKeyboardRow(mechanicButton),
                new InlineKeyboardRow(electricianButton),
                new InlineKeyboardRow(managerButton)
        );

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(keyboardRows);
        message.setReplyMarkup(markup);

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
}
