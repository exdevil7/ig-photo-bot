package com.deineka.igphotobot.bot;

import com.deineka.igphotobot.callback.CallbackService;
import com.deineka.igphotobot.client.TelegramClient;
import com.deineka.igphotobot.model.HandlerResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateConsumerTest {

    private static final String CHAT_ID = "12345";
    private static final long TEST_CHAT_ID = Long.parseLong(CHAT_ID);
    private static final String DEFAULT_MESSAGE = "Test Message";
    private static final int DEFAULT_MESSAGE_ID = 10;
    private static final String MAX_TTL_VALUE = "300";

    @Mock
    private TelegramClient client;

    @Mock
    private CallbackService callbackService;

    @Mock
    private ScheduledExecutorService scheduler;

    private UpdateConsumer updateConsumer;

    @BeforeEach
    void setUp() {
        updateConsumer = new UpdateConsumer(client, callbackService, scheduler, MAX_TTL_VALUE);
    }

    @Test
    void testConsumeWithCallbackQueryUpdate() throws TelegramApiException {
        Update update = createUpdateWithCallbackQuery();
        HandlerResult handlerResult = createHandlerResult(0);

        when(callbackService.handle(update)).thenReturn(handlerResult);
        when(client.sendTextMessage(CHAT_ID, DEFAULT_MESSAGE, null)).thenReturn(11);

        updateConsumer.consume(update);

        verify(callbackService).handle(update);
        verify(client).sendTextMessage(CHAT_ID, DEFAULT_MESSAGE, null);
        verify(scheduler).schedule(any(Runnable.class), eq(Long.parseLong(MAX_TTL_VALUE)), eq(TimeUnit.SECONDS));
    }

    @Test
    void testConsumeWithMessageUpdate() throws TelegramApiException {
        Update update = createUpdateWithMessage();
        HandlerResult handlerResult = createHandlerResult(10);

        when(callbackService.handle(update)).thenReturn(handlerResult);
        when(client.sendTextMessage(CHAT_ID, DEFAULT_MESSAGE, null)).thenReturn(21);

        updateConsumer.consume(update);

        verify(callbackService).handle(update);
        verify(client).sendTextMessage(CHAT_ID, DEFAULT_MESSAGE, null);
        verify(scheduler).schedule(any(Runnable.class), eq(10L), eq(TimeUnit.SECONDS));
    }

    @Test
    void testConsumeWithMedia() throws TelegramApiException {
        Update update = createUpdateWithCallbackQuery();
        HandlerResult handlerResult = createHandlerResult(0);
        handlerResult.addMedias(List.of(mock(InputMedia.class)));

        when(callbackService.handle(update)).thenReturn(handlerResult);
        when(client.sendTextMessage(CHAT_ID, DEFAULT_MESSAGE, null)).thenReturn(31);
        when(client.sendMediaBatch(anyString(), any())).thenReturn(Collections.singletonList(32));

        updateConsumer.consume(update);

        verify(callbackService).handle(update);
        verify(client).sendTextMessage(CHAT_ID, DEFAULT_MESSAGE, null);
        verify(client).sendMediaBatch(anyString(), any());
        verify(client).sendTextMessage(CHAT_ID, "{end}", null);
        verify(scheduler).schedule(any(Runnable.class), eq(Long.parseLong(MAX_TTL_VALUE)), eq(TimeUnit.SECONDS));
    }

    @Test
    void testConsumeInvalidTTL() throws TelegramApiException {
        Update update = createUpdateWithMessage();
        HandlerResult handlerResult = createHandlerResult(-1);

        when(callbackService.handle(update)).thenReturn(handlerResult);
        when(client.sendTextMessage(CHAT_ID, DEFAULT_MESSAGE, null)).thenReturn(51);

        updateConsumer.consume(update);

        verify(callbackService).handle(update);
        verify(client).sendTextMessage(CHAT_ID, DEFAULT_MESSAGE, null);
        verify(scheduler, times(0)).schedule(any(Runnable.class), anyLong(), eq(TimeUnit.SECONDS));
    }

    private Update createUpdateWithMessage() {
        Update update = new Update();
        Message message = new Message();
        message.setChat(Chat.builder().id(UpdateConsumerTest.TEST_CHAT_ID).type("").build());
        message.setMessageId(UpdateConsumerTest.DEFAULT_MESSAGE_ID);
        update.setMessage(message);
        return update;
    }

    private Update createUpdateWithCallbackQuery() {
        Update update = new Update();
        CallbackQuery callbackQuery = new CallbackQuery();
        Message message = new Message();
        message.setChat(Chat.builder().id(UpdateConsumerTest.TEST_CHAT_ID).type("").build());
        message.setMessageId(UpdateConsumerTest.DEFAULT_MESSAGE_ID);
        callbackQuery.setMessage(message);
        update.setCallbackQuery(callbackQuery);
        return update;
    }

    private HandlerResult createHandlerResult(int ttl) {
        HandlerResult result = new HandlerResult();
        result.setMessage(UpdateConsumerTest.DEFAULT_MESSAGE);
        result.setTtl(ttl);
        return result;
    }
}