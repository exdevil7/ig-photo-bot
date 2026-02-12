package com.deineka.igphotobot.model;

import org.telegram.telegrambots.meta.api.objects.media.InputMedia;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;

import java.util.ArrayList;
import java.util.List;

public class HandlerResult {

    private String message;
    private ReplyKeyboard replyKeyboard;
    private final List<List<InputMedia>> medias = new ArrayList<>();
    private int ttl;

    public HandlerResult() {
    }

    public HandlerResult(String message) {
        this.message = message;
    }

    public HandlerResult(String message, int ttl) {
        this.message = message;
        this.ttl = ttl;
    }

    public HandlerResult(String message, ReplyKeyboard replyKeyboard) {
        this.message = message;
        this.replyKeyboard = replyKeyboard;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ReplyKeyboard getReplyKeyboard() {
        return replyKeyboard;
    }

    public List<List<InputMedia>> getMedias() {
        return medias;
    }

    public void addMedias(List<InputMedia> medias) {
        this.medias.add(medias);
    }

    public void addMediaBatches(List<List<InputMedia>> batches) {
        this.medias.addAll(batches);
    }

    public boolean isMedia() {
        return !medias.isEmpty() && medias.getFirst() != null && !medias.getFirst().isEmpty();
    }

    public int getTtl() {
        return ttl;
    }

    public void setTtl(int ttl) {
        this.ttl = ttl;
    }
}
