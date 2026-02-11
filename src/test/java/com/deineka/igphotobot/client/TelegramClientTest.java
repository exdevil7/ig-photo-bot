package com.deineka.igphotobot.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.GetMe;
import org.telegram.telegrambots.meta.api.methods.send.SendMediaGroup;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class TelegramClientTest {

    private static final String CHAT_ID = "123456789";
    private static final String MESSAGE_TEXT = "Test Message";
    private static final String TOO_MANY_REQUESTS_ERROR_MSG = "429: Too Many Requests: retry after 1";

    @Mock
    private OkHttpTelegramClient mockClient;

    @InjectMocks
    private TelegramClient telegramClient;


    @Test
    void shouldReturnMessageIdWhenSendTextMessageSucceeds() throws TelegramApiException {
        ReplyKeyboard mockReplyKeyboard = Mockito.mock(ReplyKeyboard.class);
        Message mockMessage = new Message();
        mockMessage.setMessageId(42);

        Mockito.when(mockClient.execute(any(SendMessage.class))).thenReturn(mockMessage);

        Integer result = telegramClient.sendTextMessage(CHAT_ID, MESSAGE_TEXT, mockReplyKeyboard);

        assertEquals(42, result);
        Mockito.verify(mockClient).execute(any(SendMessage.class));
    }

    @Test
    void shouldHandleNullReplyKeyboardWhenSendingTextMessage() throws TelegramApiException {
        Message mockMessage = new Message();
        mockMessage.setMessageId(100);

        Mockito.when(mockClient.execute(any(SendMessage.class))).thenReturn(mockMessage);

        Integer result = telegramClient.sendTextMessage(CHAT_ID, MESSAGE_TEXT, null);

        assertEquals(100, result);
    }

    @Test
    void shouldThrowExceptionWhenTelegramApiFailsOnSendMessage() throws TelegramApiException {
        Mockito.when(mockClient.execute(any(SendMessage.class)))
                .thenThrow(new TelegramApiException("Api error"));

        TelegramApiException exception = assertThrows(TelegramApiException.class,
                () -> telegramClient.sendTextMessage(CHAT_ID, MESSAGE_TEXT, null));

        assertEquals("Api error", exception.getMessage());
    }

    @Test
    void shouldReturnIdListWhenExecuteWithRetrySucceeds() throws TelegramApiException {
        InputMedia inputMedia = Mockito.mock(InputMedia.class);
        List<InputMedia> mediaBatch = Collections.singletonList(inputMedia);
        Message mockMessage = new Message();
        mockMessage.setMessageId(123);

        Mockito.when(mockClient.execute(any(SendMediaGroup.class)))
                .thenThrow(new TelegramApiException(TOO_MANY_REQUESTS_ERROR_MSG))
                .thenReturn(Collections.singletonList(mockMessage));

        List<Integer> result = telegramClient.sendMediaBatch(CHAT_ID, mediaBatch);

        assertEquals(List.of(123), result);
        Mockito.verify(mockClient, Mockito.times(2)).execute(any(SendMediaGroup.class));

    }

    @Test
    void shouldReturnEmptyListWhenExecuteWithRetryFailsAfterException() throws TelegramApiException {
        InputMedia inputMedia = Mockito.mock(InputMedia.class);
        List<InputMedia> mediaBatch = Collections.singletonList(inputMedia);
        Mockito.when(mockClient.execute(any(SendMediaGroup.class)))
                .thenThrow(new TelegramApiException(TOO_MANY_REQUESTS_ERROR_MSG))
                .thenThrow(new TelegramApiException("Another error")); // Second attempt fails

        List<Integer> result = telegramClient.sendMediaBatch(CHAT_ID, mediaBatch);

        assertEquals(Collections.emptyList(), result);
        Mockito.verify(mockClient, Mockito.times(2)).execute(any(SendMediaGroup.class));
    }

    @Test
    void shouldReturnBotUserWhenGetMeSucceeds() throws TelegramApiException {
        User mockUser = new User(1L, "user", false);
        Mockito.when(mockClient.execute(any(GetMe.class))).thenReturn(mockUser);

        User result = telegramClient.getMe();

        assertEquals("user", result.getFirstName());
    }

    @Test
    void shouldCallExecuteWhenDeletingMessage() throws TelegramApiException {
        int messageId = 789;

        telegramClient.deleteMessage(CHAT_ID, messageId);

        Mockito.verify(mockClient).execute(any(DeleteMessage.class));
    }
}