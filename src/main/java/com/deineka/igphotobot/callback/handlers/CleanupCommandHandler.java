package com.deineka.igphotobot.callback.handlers;

import com.deineka.igphotobot.model.Command;
import com.deineka.igphotobot.model.HandlerResult;
import com.deineka.igphotobot.service.HistoryService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class CleanupCommandHandler implements CommandHandler{

    private final HistoryService historyService;

    public CleanupCommandHandler(HistoryService historyService) {
        this.historyService = historyService;
    }

    @Override
    public HandlerResult handle(Update update) {
        historyService.cleanupHistory();
        return new HandlerResult("{done}",2);
    }

    @Override
    public String getCommandIdentifier() {
        return Command.CLEANUP.getCommand();
    }
}
