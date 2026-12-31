package io.github.hstefanov1.tokenbandit.llm.provider;

import io.github.hstefanov1.tokenbandit.llm.LlmProvider;
import io.github.hstefanov1.tokenbandit.llm.LlmProviderType;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class MockedProvider implements LlmProvider {

    @Override
    public LlmProviderType type() {
        return LlmProviderType.MOCKED;
    }

    @Override
    public Multi<String> stream(String prompt, Map<String, String> properties) {
        List<String> tokens = List.of(
            "Hello ",
            "from ",
            "Token ",
            "Bandit! 🤠 ",
            "You said: ",
            prompt
        );

        return Multi.createFrom()
            .iterable(tokens)
            .onItem()
            .transformToUniAndConcatenate(token ->
                io.smallrye.mutiny.Uni.createFrom()
                    .item(token)
                    .onItem()
                    .delayIt()
                    .by(Duration.ofMillis(300))
            );
    }
}
