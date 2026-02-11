package com.deineka.igphotobot.callback;

import com.deineka.igphotobot.callback.handlers.CommandHandler;
import com.deineka.igphotobot.model.Command;
import com.deineka.igphotobot.model.HandlerResult;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CallbackService {
    public static final Logger LOG = LoggerFactory.getLogger(CallbackService.class);
    private final Map<String, CommandHandler> handlers;

    @Autowired
    public CallbackService(List<CommandHandler> commandHandlers) {
        this.handlers = commandHandlers.stream()
                .collect(Collectors.toMap(CommandHandler::getCommandIdentifier, h -> h));
    }

    public HandlerResult handle(Update update) {
        String command = extractCommand(update);
        LOG.info("Command: {}", command);
        CommandHandler handler = handlers.getOrDefault(command, handlers.get(Command.DEFAULT.getCommand()));
        return handler.handle(update);
    }

    private String extractCommand(Update update) {
        var command = StringUtils.EMPTY;
        if (update.hasMessage() && update.getMessage().hasText()) {
            command = update.getMessage().getText();
            if (StringUtils.isNotBlank(command) && command.startsWith("/") && command.contains("_")) {
                command = command.substring(0, command.indexOf("_"));
            }
        } else if (update.hasCallbackQuery()) {
            command = update.getCallbackQuery().getData();
        }
        return command;
    }
}
