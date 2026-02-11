package com.deineka.igphotobot.callback.handlers;

import com.deineka.igphotobot.model.HandlerResult;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Optional;

public interface CommandHandler {
    Logger LOG = LoggerFactory.getLogger(CommandHandler.class);

    HandlerResult handle(Update update);

    String getCommandIdentifier();

    default Optional<String> extractParam(Update update) {
        if (!update.hasMessage()) {
            return Optional.empty();
        }
        String text = update.getMessage().getText();
        int underscoreIndex = text.indexOf("_");

        if (underscoreIndex == -1) {
            return Optional.empty();
        }

        String param = text.substring(underscoreIndex + 1).trim();
        return (param.isEmpty() || param.contains(StringUtils.SPACE)) ? Optional.empty() : Optional.of(param);
    }
}
