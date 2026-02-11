package com.deineka.igphotobot.callback.handlers;

import com.deineka.igphotobot.model.Command;
import com.deineka.igphotobot.model.HandlerResult;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class StartCommandHandler implements CommandHandler {


    @Override
    public HandlerResult handle(Update update) {
        var result  = new HandlerResult("/end");
        result.setTtl(2);
        return result;
    }

    @Override
    public String getCommandIdentifier() {
        return Command.START.getCommand();
    }
}
