package com.deineka.igphotobot.bot;

import com.deineka.igphotobot.callback.CallbackService;
import com.deineka.igphotobot.client.TelegramClient;
import com.deineka.igphotobot.model.HandlerResult;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class UpdateConsumer implements LongPollingSingleThreadUpdateConsumer {
    private static final Logger LOG = LoggerFactory.getLogger(UpdateConsumer.class);

    private final TelegramClient client;
    private final CallbackService callbackService;
    private final ScheduledExecutorService scheduler;


    private final String maxTtl;

    @Autowired
    public UpdateConsumer(TelegramClient client, CallbackService callbackService,
                          ScheduledExecutorService scheduler, @Value("${telegram.bot.message.max-ttl}") String maxTtl) {
        this.client = client;
        this.callbackService = callbackService;
        this.scheduler = scheduler;
        this.maxTtl = maxTtl;
    }

    @Override
    public void consume(Update update) {
        if (update == null) {
            return;
        }
        try {
            String chatId = extractChatId(update);
            List<Integer> sentMessageIds = new ArrayList<>();
            sentMessageIds.add(extractMessageId(update));

            HandlerResult result = callbackService.handle(update);
            if (StringUtils.isNotBlank(result.getMessage())) {
                sentMessageIds.add(sendTextMessage(chatId, result));
            }
            if (result.isMedia()) {
                sentMessageIds.addAll(sendMedia(chatId, result));
            }
            if (result.getTtl() >= 0) {
                scheduleMessagesDeletion(chatId, sentMessageIds, result.getTtl());
            }


        } catch (Exception e) {
            throw new RuntimeException("Error processing update:" + e.getMessage(), e);
        }
    }

    @NotNull
    private String extractChatId(Update update) {
        return update.hasMessage()
                ? update.getMessage().getChatId().toString()
                : update.getCallbackQuery().getMessage().getChatId().toString();
    }

    @NotNull
    private Integer extractMessageId(Update update) {
        return Integer.parseInt(update.hasMessage()
                ? update.getMessage().getMessageId().toString()
                : update.getCallbackQuery().getMessage().getMessageId().toString());
    }

    private Integer sendTextMessage(String chatId, HandlerResult result) throws TelegramApiException {
        return client.sendTextMessage(chatId, result.getMessage(), result.getReplyKeyboard());
    }

    private List<Integer> sendMedia(String chatId, HandlerResult result) throws TelegramApiException {
        List<Integer> sentMessageIds = new ArrayList<>();
        for (var mediaBatch : result.getMedias()) {
            sentMessageIds.addAll(client.sendMediaBatch(chatId, mediaBatch));
        }
        sentMessageIds.add(client.sendTextMessage(chatId, "{end}", null));

        return sentMessageIds;
    }

    private void scheduleMessagesDeletion(String chatId, List<Integer> messageIds, long ttl) {
        long delaySeconds = ttl == 0 ? Long.parseLong(maxTtl) : ttl;
        scheduler.schedule(() -> {
            try {
                for (var messageId : messageIds) {
                    Thread.sleep(100);
                    client.deleteMessage(chatId, messageId);
                }
            } catch (InterruptedException _) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                LOG.warn("Failed to delete messageIds: {}", e.getMessage());
            }
        }, delaySeconds, TimeUnit.SECONDS);
    }
}

