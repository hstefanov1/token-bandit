package io.github.hstefanov1.tokenbandit.rest;

public record ChatEvent(
    String chatId,
    EventType eventType,
    String content
) {
    enum EventType {
        START, TOKEN, SUCCESS, ERROR
    }

    public static ChatEvent start(String chatId) {
        return new ChatEvent(chatId, EventType.START, null);
    }

    public static ChatEvent token(String content) {
        return new ChatEvent(null, EventType.TOKEN, content);
    }

    public static ChatEvent success(String chatId) {
        return new ChatEvent(chatId, EventType.SUCCESS, null);
    }

    public static ChatEvent error(String content) {
        return new ChatEvent(null, EventType.ERROR, content);
    }
}
