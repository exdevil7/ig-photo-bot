package com.deineka.igphotobot.callback.handlers;

import com.deineka.igphotobot.model.Command;
import com.deineka.igphotobot.model.HandlerResult;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class HelpCommandHandler implements CommandHandler {
    @Override
    public HandlerResult handle(Update update) {
        String message = """
                📋 Available Commands:
                🚀 /start - Start and initialize the bot
                📸 /ig_{username} - Get images from IG
                📜 /history - Display your complete search history
                ❓ /help - Display this help message
                """;
        return new HandlerResult(message, 60);
    }

    @Override
    public String getCommandIdentifier() {
        return Command.HELP.getCommand();
    }
}
