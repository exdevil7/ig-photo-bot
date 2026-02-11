package com.deineka.igphotobot;

import com.deineka.igphotobot.model.Command;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class HelpCommandTest extends AbstractCommandTest {

    @Test
    void testHelpCommand() throws TelegramApiException {
        Update update = createMockUpdate(Command.HELP.getCommand());
        updateConsumer.consume(update);

        when(telegramClient.sendTextMessage(eq(CHAT_ID), anyString(), any())).thenReturn(200);
        verify(scheduler).schedule(any(Runnable.class), eq(60L), eq(TimeUnit.SECONDS));
    }
}
