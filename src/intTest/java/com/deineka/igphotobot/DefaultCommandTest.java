package com.deineka.igphotobot;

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
class DefaultCommandTest extends AbstractCommandTest {

    @Test
    void testDefaultCommand() throws TelegramApiException {
        String userMessage = "blablabla blablabla";
        Update update = createMockUpdate(userMessage);
        updateConsumer.consume(update);

        when(telegramClient.sendTextMessage(eq(CHAT_ID),
                eq("{unknown command '%s'}".formatted(userMessage)),
                any())).thenReturn(200);
        verify(scheduler).schedule(any(Runnable.class), eq(10L), eq(TimeUnit.SECONDS));
    }
}
