package io.github.hstefanov1.tokenbandit.llm;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;

import java.util.EnumMap;
import java.util.Map;

@ApplicationScoped
public class LlmProviderFactory {

    private final Map<LlmProviderType, LlmProvider> providers = new EnumMap<>(LlmProviderType.class);

    public LlmProviderFactory(@Any Instance<LlmProvider> instances) {
        for (LlmProvider provider : instances) {
            if (providers.put(provider.type(), provider) != null) {
                throw new IllegalStateException("Duplicate LLM provider: " + provider.type());
            }
        }
    }

    public LlmProvider getProvider(LlmProviderType type) {
        LlmProvider provider = providers.get(type);
        if (provider == null) {
            throw new IllegalArgumentException("LLM provider not implemented: " + type);
        }
        return provider;
    }
}
