package io.github.hstefanov1.tokenbandit.api;

import io.github.hstefanov1.tokenbandit.llm.LlmProviderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Map;

public record ChatRequest(
    @NotBlank
    @Size(max = 10_000)
    @Schema(description = "Prompt sent to the model", examples = "Explain reactive Java")
    String prompt,

    @NotNull
    @Schema(description = "LLM provider to use", examples = "ANTHROPIC")
    LlmProviderType provider,

    @Schema(description = "Optional provider-specific settings",
        examples = "{\"model\": \"claude-sonnet-5-6\", \"maxTokens\": \"1024\"}")
    Map<String, String> properties
) {

    public ChatRequest {
        properties = properties == null ? Map.of() : Map.copyOf(properties); // avoid null checks
    }
}
