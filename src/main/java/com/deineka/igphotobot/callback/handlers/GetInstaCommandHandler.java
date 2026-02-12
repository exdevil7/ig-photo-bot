package com.deineka.igphotobot.callback.handlers;

import com.deineka.igphotobot.model.Command;
import com.deineka.igphotobot.model.HandlerResult;
import com.deineka.igphotobot.service.HistoryService;
import com.deineka.igphotobot.service.ParserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.IntStream;

@Component
public class GetInstaCommandHandler implements CommandHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GetInstaCommandHandler.class);

    private static final String INVALID_CMD_MSG = "Correct signature is '%s_{name}'";
    private static final String PROCESSING_RESULT_MSG = "Processing time for {}: {} ms. Collected ~{} images";
    private static final String USER_NOT_FOUND_MSG = "{user '%s' not found}";
    private static final int MAX_BATCH_SIZE = 10;
    private static final int MIN_BATCH_SIZE = 2;
    private static final int DEFAULT_TTL = 10;

    private final ParserService parserService;
    private final HistoryService historyService;
    private final Executor historyExecutor;

    public GetInstaCommandHandler(ParserService parserService, HistoryService historyService,
            Executor historyExecutor) {
        this.parserService = parserService;
        this.historyService = historyService;
        this.historyExecutor = historyExecutor;
    }

    @Override
    public HandlerResult handle(Update update) {
        var message = update.getMessage();
        var telegramUsername = message.getChat().getUserName();
        var text = message.getText();
        var instaUsername = extractParam(text);

        long startTime = System.currentTimeMillis();

        if (instaUsername.isEmpty()) {
            return new HandlerResult(INVALID_CMD_MSG.formatted(getCommandIdentifier()), DEFAULT_TTL);
        }

        List<ByteArrayInputStream> images = parserService.getInstaImages(instaUsername.get());
        if (images.isEmpty()) {
            return new HandlerResult(USER_NOT_FOUND_MSG.formatted(instaUsername.get()), DEFAULT_TTL);
        }

        LOG.info(PROCESSING_RESULT_MSG, instaUsername.get(), System.currentTimeMillis() - startTime, images.size());

        CompletableFuture.runAsync(() -> historyService.save(telegramUsername, text), historyExecutor);
        return prepareMediaResult(images);
    }

    private HandlerResult prepareMediaResult(List<ByteArrayInputStream> images) {
        var result = new HandlerResult();

        List<InputMedia> photos = IntStream.range(0, images.size())
                .mapToObj(i -> (InputMedia) InputMediaPhoto.builder()
                        .media(images.get(i), "%d.jpg".formatted(i))
                        .hasSpoiler(false)
                        .build())
                .toList();

        for (int i = 0; i < photos.size(); i += MAX_BATCH_SIZE) {
            int end = Math.min(i + MAX_BATCH_SIZE, photos.size());
            List<InputMedia> batch = photos.subList(i, end);

            // Telegram media groups must have at least 2 items.
            if (batch.size() >= MIN_BATCH_SIZE) {
                result.addMedias(new ArrayList<>(batch));
            }
        }

        return result;
    }

    private Optional<String> extractParam(String text) {
        int underscoreIndex = text.indexOf("_");

        if (underscoreIndex == -1) {
            return Optional.empty();
        }

        String param = text.substring(underscoreIndex + 1).trim();
        return (param.isEmpty() || param.contains(StringUtils.SPACE)) ? Optional.empty() : Optional.of(param);
    }

    @Override
    public String getCommandIdentifier() {
        return Command.INSTAGRAM.getCommand();
    }
}
