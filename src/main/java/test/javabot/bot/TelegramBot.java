package test.javabot.bot;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;

@Component
public class TelegramBot implements SpringLongPollingBot {
    private static final Dotenv dotenv = Dotenv.load();

    @Override
    public String getBotToken() {
        return dotenv.get("TELEGRAM_BOT_API_KEY");
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return null;
    }
}
