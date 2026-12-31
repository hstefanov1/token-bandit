package io.github.hstefanov1.tokenbandit.llm.provider;

import io.github.hstefanov1.tokenbandit.llm.LlmClient;
import io.github.hstefanov1.tokenbandit.llm.LlmProvider;
import io.github.hstefanov1.tokenbandit.llm.LlmProviderException;
import io.github.hstefanov1.tokenbandit.llm.LlmProviderType;
import io.github.hstefanov1.tokenbandit.rest.ChatEvent;
import io.smallrye.mutiny.Multi;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

@ApplicationScoped
public class AnthropicProvider implements LlmProvider {

    private static final Logger LOG = LoggerFactory.getLogger(AnthropicProvider.class);

    // available properties
    private static final String PROP_CHAT_ID = "chatId";          // keep history
    private static final String PROP_MODEL = "model";
    private static final String PROP_EFFORT = "effort";
    private static final String PROP_TEMPORARY = "temporary";
    private static final String PROP_ORG_ID = "orgId";            // required
    private static final String PROP_SESSION_KEY = "sessionKey";  // required

    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;

    public AnthropicProvider(LlmClient llmClient) {
        this.llmClient = llmClient;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public LlmProviderType type() {
        return LlmProviderType.ANTHROPIC;
    }

    @Override
    public Multi<ChatEvent> stream(String prompt, Map<String, String> properties) {
        // required
        String orgId = properties.getOrDefault(PROP_ORG_ID, "");
        String sessionKey = properties.getOrDefault(PROP_SESSION_KEY, "");

        // get or default
        String randomUuid = UUID.randomUUID().toString();
        String timezone = TimeZone.getDefault().getDisplayName();
        String locale = Locale.getDefault().getDisplayName();
        String chatId = properties.getOrDefault(PROP_CHAT_ID, UUID.randomUUID().toString());
        String model = properties.getOrDefault(PROP_MODEL, "claude-sonnet-5-6");
        String effort = properties.getOrDefault(PROP_EFFORT, "medium");
        String temporary = properties.getOrDefault(PROP_TEMPORARY, "true");

        // validate
        throwIfEmpty(PROP_ORG_ID, orgId);
        throwIfEmpty(PROP_SESSION_KEY, sessionKey);
        throwIfNotSupported(PROP_EFFORT, effort, "low,medium,high,extra,max");
        throwIfNotSupported(PROP_TEMPORARY, temporary, "true,false");

        ObjectNode root = objectMapper.createObjectNode()
            .put("prompt", prompt)
            .put("timezone", timezone) // Europe/Lisbon
            .put("locale", locale) // en-US
            .put("model", model)
            .put("effort", effort)
            .put("thinking_mode", "auto")
            .put("rendering_mode", "messages")
            .put("completion_request_id", randomUuid);

        root.putObject("turn_message_uuids")
            .put("human_message_uuid", randomUuid)
            .put("assistant_message_uuid", randomUuid);

        root.putObject("create_conversation_params")
            .put("name", "")
            .put("model", model)
            .put("is_temporary", temporary);

        String body = objectMapper.writeValueAsString(root);
        String url = "https://claude.ai/api/organizations/%s/chat_conversations/%s/completion".formatted(orgId, chatId);
        String cookie = "sessionKey=" + sessionKey;

        Multi<ChatEvent> events = tokens(url, body, cookie)
            .onCompletion().continueWith(ChatEvent.success(chatId))
            .onFailure().invoke(failure -> LOG.error("LLM request failed", failure))
            .onFailure().recoverWithItem(ChatEvent.error("LLM request failed"));

        return Multi.createBy().concatenating().streams(
            Multi.createFrom().item(ChatEvent.start(chatId)),
            events);
    }

    private void throwIfEmpty(String name, String value) {
        if (value == null || value.isBlank()) {
            throw new LlmProviderException("Required property is missing: " + name);
        }
    }

    private void throwIfNotSupported(String name, String value, String supported) {
        if (value == null || !supported.contains(value)) {
            String msg = "Unsupported value '%s' for property '%s' (supported: %s)";
            throw new LlmProviderException(msg.formatted(value, name, supported));
        }
    }

    private Multi<ChatEvent> tokens(String url, String body, String cookie) {
        return llmClient.post(url, body, cookie)
            .filter(this::isData)
            .map(this::parse)
            .filter(this::isDelta)
            .map(this::extractText)
            .filter(text -> !text.isEmpty())
            .map(ChatEvent::token);
    }

    private boolean isData(String line) {
        return line.startsWith("data:");
    }

    private JsonNode parse(String line) {
        return objectMapper.readTree(line.substring("data:".length()));
    }

    private boolean isDelta(JsonNode node) {
        return "content_block_delta".equals(node.path("type").asString(""));
    }

    private String extractText(JsonNode node) {
        return node.at("/delta/text").asString("");
    }
}
