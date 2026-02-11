package com.deineka.igphotobot.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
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

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class TelegramClient {
    private static final Logger LOG = LoggerFactory.getLogger(TelegramClient.class);
    private static final String TOO_MANY_REQUESTS_ERROR = "429";
    private static final long DEFAULT_RETRY_DELAY_MS = 1000L;
    private static final Pattern RETRY_AFTER_PATTERN = Pattern.compile("retry after (\\d+)");
    private static final int MS_IN_SECOND = 1000;

    private final OkHttpTelegramClient client;

    public TelegramClient(OkHttpTelegramClient client) {
        this.client = client;
    }

    public Integer sendTextMessage(String chatId, String message, ReplyKeyboard replyKeyboard) throws TelegramApiException {
        SendMessage sendMessage = new SendMessage(chatId, message);
        if (replyKeyboard != null) {
            sendMessage.setReplyMarkup(replyKeyboard);
        }
        return client.execute(sendMessage).getMessageId();
    }

    public List<Integer> sendMediaBatch(String chatId, List<InputMedia> mediaBatch) throws TelegramApiException {
        SendMediaGroup group = SendMediaGroup.builder()
                .chatId(chatId)
                .medias(mediaBatch)
                .build();
        return executeWithRetry(group);
    }

    private List<Integer> executeWithRetry(SendMediaGroup group) throws TelegramApiException {
        try {
            return client.execute(group).stream().map(Message::getMessageId).toList();
        } catch (TelegramApiException e) {
            String errorMessage = e.getMessage();
            if (errorMessage != null && errorMessage.contains(TOO_MANY_REQUESTS_ERROR)) {
                return handleRetry(group, errorMessage);
            } else {
                LOG.warn(e.getMessage());
            }
        }
        return new java.util.ArrayList<>();
    }

    public User getMe() throws TelegramApiException {
        return client.execute(new GetMe());
    }

    private List<Integer> handleRetry(SendMediaGroup group, String message) throws TelegramApiException {
        try {
            long retryDelay = extractRetryDelay(message);
            LOG.warn("Too many requests, retrying in {} ms", retryDelay);
            Thread.sleep(retryDelay);
            return client.execute(group).stream().map(Message::getMessageId).toList();
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Thread interrupted during media retry delay", ie);
        } catch (TelegramApiException e) {
            LOG.warn(e.getMessage());
        }
        return new java.util.ArrayList<>();
    }

    private long extractRetryDelay(String errorMessage) {
        Matcher matcher = RETRY_AFTER_PATTERN.matcher(errorMessage.toLowerCase());
        if (matcher.find()) {
            var waitSec = Long.parseLong(matcher.group(1));
            return Math.min(waitSec, 15) * MS_IN_SECOND + 500;
        }
        return DEFAULT_RETRY_DELAY_MS;
    }

    public void deleteMessage(String chatId, int messageId) {
        try {
            client.execute(new DeleteMessage(chatId, messageId));
        } catch (TelegramApiException e) {
            LOG.warn(e.getMessage());
        }
    }
}
