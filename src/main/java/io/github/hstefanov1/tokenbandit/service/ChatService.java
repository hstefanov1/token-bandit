package io.github.hstefanov1.tokenbandit.service;

import io.github.hstefanov1.tokenbandit.api.ChatEvent;
import io.github.hstefanov1.tokenbandit.api.ChatRequest;
import io.github.hstefanov1.tokenbandit.llm.LlmProviderFactory;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class ChatService {

    private static final Logger LOG = LoggerFactory.getLogger(ChatService.class);

    private final LlmProviderFactory factory;

    public ChatService(LlmProviderFactory factory) {
        this.factory = factory;
    }

    public Multi<ChatEvent> stream(ChatRequest request) {
        return factory.getProvider(request.provider())
            .stream(request.prompt(), request.properties())
            .onItem()
            .transform(ChatEvent::token)
            .onCompletion()
            .continueWith(ChatEvent.done())
            .onFailure()
            .invoke(failure -> LOG.error("LLM stream failed", failure))
            .onFailure()
            .recoverWithItem(failure -> ChatEvent.error(failure.getMessage()));
    }
}
