package io.github.hstefanov1.tokenbandit.llm;

import io.github.hstefanov1.tokenbandit.rest.ChatEvent;
import io.smallrye.mutiny.Multi;

import java.util.Map;

public interface LlmProvider {

    LlmProviderType type();

    Multi<ChatEvent> stream(String prompt, Map<String, String> properties);
}
