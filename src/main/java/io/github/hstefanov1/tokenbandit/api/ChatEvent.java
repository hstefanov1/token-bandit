package io.github.hstefanov1.tokenbandit.api;

public record ChatEvent(
    EventType type,
    String content
) {
    enum EventType {
        TOKEN,
        DONE,
        ERROR
    }

    public static ChatEvent token(String content) {
        return new ChatEvent(EventType.TOKEN, content);
    }

    public static ChatEvent error(String error) {
        return new ChatEvent(EventType.ERROR, error);
    }

    public static ChatEvent done() {
        return new ChatEvent(ChatEvent.EventType.DONE, null);
    }
}
