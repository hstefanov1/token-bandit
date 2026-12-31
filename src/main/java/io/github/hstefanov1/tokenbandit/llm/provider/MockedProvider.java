package io.github.hstefanov1.tokenbandit.llm.provider;

import io.github.hstefanov1.tokenbandit.llm.LlmProvider;
import io.github.hstefanov1.tokenbandit.llm.LlmProviderType;
import io.github.hstefanov1.tokenbandit.rest.ChatEvent;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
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
    public Multi<ChatEvent> stream(String prompt, Map<String, String> properties) {
        List<String> tokens = List.of(
            "Hello ",
            "from ",
            "Token ",
            "Bandit! 🤠 ",
            "You said: ",
            prompt
        );

        return Multi.createBy().concatenating().streams(
            Multi.createFrom().item(ChatEvent.start(null)),
            Multi.createFrom().iterable(tokens)
                .onItem()
                .transformToUniAndConcatenate(token ->
                    Uni.createFrom()
                        .item(ChatEvent.token(token))
                        .onItem()
                        .delayIt()
                        .by(Duration.ofMillis(300))
                )
                .onCompletion()
                .continueWith(ChatEvent.success(null))
        );
    }
}
