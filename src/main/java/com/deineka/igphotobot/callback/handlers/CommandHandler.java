package com.deineka.igphotobot.callback.handlers;

import com.deineka.igphotobot.model.HandlerResult;
import org.telegram.telegrambots.meta.api.objects.Update;

public interface CommandHandler {
    HandlerResult handle(Update update);

    String getCommandIdentifier();
}