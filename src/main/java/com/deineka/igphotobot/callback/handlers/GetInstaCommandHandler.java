package com.deineka.igphotobot.callback.handlers;

import com.deineka.igphotobot.model.Command;
import com.deineka.igphotobot.model.HandlerResult;
import com.deineka.igphotobot.service.HistoryService;
import com.deineka.igphotobot.service.ParserService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.media.InputMediaPhoto;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.IntStream;

@Component
public class GetInstaCommandHandler implements CommandHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GetInstaCommandHandler.class);

    private static final String INVALID_CMD_MSG = "Correct signature is '%s_{name}'";
    private static final String PROCESSING_RESULT_MSG = "Processing time for {}: {} ms. Collected ~{} images";
    private static final int MAX_BATCH_SIZE = 10;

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
        var username = extractParam(update);
        if (username.isEmpty()) {
            return new HandlerResult(INVALID_CMD_MSG.formatted(getCommandIdentifier()), 10);
        }

        long startTime = System.currentTimeMillis();
        HandlerResult result = collectImages(username.get());

        if (!result.isMedia()) {
            return new HandlerResult("{user '%s' not found}".formatted(username.get()), 10);
        }
        LOG.info(PROCESSING_RESULT_MSG, username.get(), System.currentTimeMillis() - startTime,
                result.getMedias().size() * 9);
        CompletableFuture.runAsync(() -> updateHistory(update), historyExecutor);

        return result;
    }

    private HandlerResult collectImages(String username) {
        var result = new HandlerResult();

        List<ByteArrayInputStream> images = parserService.getInstaImages(username);

        List<InputMedia> photos = IntStream.range(0, images.size())
                .mapToObj(i -> (InputMedia) InputMediaPhoto.builder()
                        .media(images.get(i), "%d.jpg".formatted(i))
                        .hasSpoiler(false)
                        .build())
                .toList();

        List<InputMedia> currentBatch = new ArrayList<>();
        for (InputMedia photo : photos) {
            currentBatch.add(photo);
            if (currentBatch.size() == MAX_BATCH_SIZE) {
                result.addMedias(new ArrayList<>(currentBatch));
                currentBatch.clear();
            }
        }

        if (currentBatch.size() > 1) {
            result.addMedias(currentBatch);
        }

        return result;
    }

    private void updateHistory(Update update) {
        var message = update.getMessage();
        historyService.save(message.getChat().getUserName(), message.getText());
    }

    @Override
    public String getCommandIdentifier() {
        return Command.INSTAGRAM.getCommand();
    }
}
