package com.deineka.igphotobot;

import com.deineka.igphotobot.bot.UpdateConsumer;
import com.deineka.igphotobot.client.TelegramClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.api.objects.message.Message;

import java.util.concurrent.ScheduledExecutorService;

@TestPropertySource(properties = {
        "TELEGRAM_BOT_HISTORY_FILE=src/intTest/resources/test_history.json"
})
abstract class AbstractCommandTest {

    protected static final String TEST_USERNAME = "test_username";
    protected static final String CHAT_ID = "12345";

    @Autowired
    protected UpdateConsumer updateConsumer;

    @MockitoBean
    protected TelegramClient telegramClient;

    @MockitoBean
    protected ScheduledExecutorService scheduler;

    protected Update createMockUpdate(String text) {
        Update update = new Update();
        Message message = new Message();
        message.setText(text);
        message.setChat(
                Chat.builder().
                        id(Long.parseLong(CHAT_ID)).
                        type("private").
                        userName(TEST_USERNAME).
                        build());
        message.setMessageId(100);
        update.setMessage(message);
        return update;
    }
}
