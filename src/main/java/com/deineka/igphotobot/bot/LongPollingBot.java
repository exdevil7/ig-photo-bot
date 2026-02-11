package com.deineka.igphotobot.bot;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;

@Component
//@Profile("local")
public class LongPollingBot implements SpringLongPollingBot {

    private final UpdateConsumer updateConsumer;
    private final String botToken;

    @Autowired
    public LongPollingBot(UpdateConsumer updateConsumer, @Value("${telegram.bot.token}") String botToken) {
        this.updateConsumer = updateConsumer;
        this.botToken = botToken;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return updateConsumer;
    }
}
