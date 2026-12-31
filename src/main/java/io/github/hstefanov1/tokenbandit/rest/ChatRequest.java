package io.github.hstefanov1.tokenbandit.rest;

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
        examples = """
            {
                "sessionKey": "sk-ant-sid02-yC-L32HG...",
                "orgId": "43b35a61-3f15-4d94-b189-eec863bfb6a8",
                "chatId": "5bd84f8d-2ada-4b91-ab64-f382ef9f53a0"
            }
            """)
    Map<String, String> properties
) {

    public ChatRequest {
        properties = properties == null ? Map.of() : Map.copyOf(properties); // avoid null checks
    }
}
