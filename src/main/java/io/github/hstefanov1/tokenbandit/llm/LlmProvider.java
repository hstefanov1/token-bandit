package io.github.hstefanov1.tokenbandit.llm;

import io.smallrye.mutiny.Multi;

import java.util.Map;

public interface LlmProvider {

    LlmProviderType type();

    Multi<String> stream(String prompt, Map<String, String> properties);
}
