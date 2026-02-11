package com.deineka.igphotobot.callback.handlers;

import com.deineka.igphotobot.model.Command;
import com.deineka.igphotobot.model.HandlerResult;
import com.deineka.igphotobot.model.HistoryRecord;
import com.deineka.igphotobot.service.HistoryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class HistoryCommandHandler implements CommandHandler {
    private static final String HISTORY_HEADER = "History (last %d records):\n.....\n";
    public static final int MAX_MESSAGE_SIZE = 3960;

    @Value("${telegram.bot.history.limit}")
    private String defaultHistoryLimit;

    private final HistoryService historyService;

    public HistoryCommandHandler(HistoryService historyService) {
        this.historyService = historyService;
    }

    @Override
    public HandlerResult handle(Update update) {
        String username = update.getMessage().getChat().getUserName();
        var historyRecords = historyService.getHistory(username);

        if (historyRecords.isEmpty()) {
            return new HandlerResult("{empty history}");
        }

        String formattedHistory = formatHistory(historyRecords, getLimit(update));
        return new HandlerResult(formattedHistory, 60);
    }

    private String formatHistory(List<HistoryRecord> records, int limit) {
        limit = Math.min(limit, records.size());
        String historyContent = records.stream()
                .skip(Math.max(0, records.size() - limit))
                .map(HistoryRecord::toStringRepresentation)
                .collect(Collectors.collectingAndThen(
                        Collectors.joining("\n", "", "\n"),
                        content -> content.length() > MAX_MESSAGE_SIZE
                                ? content.substring(content.length() - MAX_MESSAGE_SIZE) // trim to max msg size
                                : content
                ));


        return String.format(HISTORY_HEADER, limit) + historyContent;
    }

    private int getLimit(Update update) {
        return extractParam(update)
                .filter(StringUtils::isNumeric)
                .map(Integer::parseInt)
                .orElse(Integer.parseInt(defaultHistoryLimit));
    }


    @Override
    public String getCommandIdentifier() {
        return Command.HISTORY.getCommand();
    }
}
