package com.deineka.igphotobot.callback.handlers;

import com.deineka.igphotobot.model.Command;
import com.deineka.igphotobot.model.HandlerResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class DefaultCommandHandler implements CommandHandler {
    private static final String UNKNOWN_MSG = "{unknown command '%s'}";

    @Override
    public HandlerResult handle(Update update) {
        return new HandlerResult(UNKNOWN_MSG.formatted(getMessage(update)),10);
    }

    private String getMessage(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            return update.getMessage().getText();
        } else if (update.hasCallbackQuery()) {
            return update.getCallbackQuery().getData();
        }
        return StringUtils.EMPTY;
    }


    @Override
    public String getCommandIdentifier() {
        return Command.DEFAULT.getCommand();
    }
}