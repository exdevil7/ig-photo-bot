package com.deineka.igphotobot;

import com.deineka.igphotobot.model.Command;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class StartCommandTest extends AbstractCommandTest {

    @Test
    void testStartCommand() throws TelegramApiException {
        Update update = createMockUpdate(Command.START.getCommand());
        updateConsumer.consume(update);

        when(telegramClient.sendTextMessage(eq(CHAT_ID), eq("/end"), any())).thenReturn(200);
        verify(scheduler).schedule(any(Runnable.class), eq(2L), eq(TimeUnit.SECONDS));
    }
}
