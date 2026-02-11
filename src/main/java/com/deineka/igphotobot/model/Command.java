package com.deineka.igphotobot.model;

public enum Command {
    START("/start"),

    INSTAGRAM("/ig"),
    HISTORY("/history"),
    HELP("/help"),
    CLEANUP("/cleanup"),
    DEFAULT("/default");

    private final String commandIdentifier;

    Command(String commandIdentifier) {
        this.commandIdentifier = commandIdentifier;
    }

    public String getCommand() {
        return commandIdentifier;
    }
}