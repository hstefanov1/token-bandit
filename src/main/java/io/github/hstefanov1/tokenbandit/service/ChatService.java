package io.github.hstefanov1.tokenbandit.service;

import io.github.hstefanov1.tokenbandit.llm.LlmProviderFactory;
import io.github.hstefanov1.tokenbandit.llm.LlmProviderType;
import io.github.hstefanov1.tokenbandit.rest.ChatEvent;
import io.github.hstefanov1.tokenbandit.rest.ChatRequest;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

@ApplicationScoped
public class ChatService {

    private static final Logger LOG = LoggerFactory.getLogger(ChatService.class);

    private final LlmProviderFactory factory;

    public ChatService(LlmProviderFactory factory) {
        this.factory = factory;
    }

    public Multi<ChatEvent> stream(ChatRequest request) {
        String prompt = request.prompt();
        LlmProviderType provider = request.provider();
        Map<String, String> properties = request.properties();

        return Multi.createFrom()
            .deferred(() -> factory.getProvider(provider).stream(prompt, properties))
            .onFailure()
            .invoke(failure -> LOG.error("LLM stream failed", failure))
            .onFailure()
            .recoverWithItem(failure -> ChatEvent.error("Oops, something went wrong."));
    }
}
