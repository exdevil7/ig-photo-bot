package com.deineka.igphotobot.model;

import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record HistoryRecord(LocalDateTime timestamp, String username, String message) {

    @NotNull
    public String toStringRepresentation() {
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " " + username + ": " + message;
    }
}
