package io.github.hstefanov1.tokenbandit.llm;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import io.vertx.core.http.HttpMethod;
import io.vertx.core.http.RequestOptions;
import io.vertx.mutiny.core.Vertx;
import io.vertx.mutiny.core.http.HttpClient;
import io.vertx.mutiny.core.http.HttpClientResponse;
import io.vertx.mutiny.core.parsetools.RecordParser;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

@ApplicationScoped
public class LlmClient {

    private final HttpClient client;

    public LlmClient(Vertx vertx) {
        this.client = vertx.createHttpClient();
    }

    public Multi<String> post(String url, String body, String cookie) {
        return Multi.createFrom().deferred(() -> {
            AtomicBoolean started = new AtomicBoolean();
            RequestOptions options = buildOptions(url, cookie);
            Multi<String> lines = send(options, body)
                .onItem().transformToMulti(this::readLines)
                .onItem().invoke(line -> started.set(true));
            return withRetry(lines, started);
        });
    }

    private RequestOptions buildOptions(String url, String cookie) {
        return new RequestOptions()
            .setMethod(HttpMethod.POST)
            .setAbsoluteURI(url)
            .putHeader("Content-Type", "application/json")
            .putHeader("Accept", "text/event-stream")
            .putHeader("Cookie", cookie);
    }

    private Uni<HttpClientResponse> send(RequestOptions options, String body) {
        return client.request(options)
            .chain(request -> request.send(body));
    }

    private Multi<String> readLines(HttpClientResponse response) {
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            return Multi.createFrom().failure(new IllegalStateException("HTTP " + status));
        }
        return RecordParser.newDelimited("\n", response)
            .toMulti()
            .map(buffer -> buffer.toString("UTF-8").trim());
    }

    private Multi<String> withRetry(Multi<String> lines, AtomicBoolean started) {
        return lines
            .onFailure(failure -> !started.get())
            .retry()
            .withBackOff(Duration.ofMillis(200), Duration.ofSeconds(2))
            .withJitter(0.5)
            .atMost(3);
    }
}
