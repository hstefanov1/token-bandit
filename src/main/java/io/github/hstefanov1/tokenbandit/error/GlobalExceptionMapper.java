package io.github.hstefanov1.tokenbandit.error;

import io.github.hstefanov1.tokenbandit.llm.LlmProviderException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("unused")
public class GlobalExceptionMapper {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionMapper.class);

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> handleProvider(LlmProviderException e) {
        return build(Response.Status.BAD_GATEWAY, "The LLM provider failed to process the request", e.getMessage());
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> handleWeb(WebApplicationException e) {
        var status = Response.Status.fromStatusCode(e.getResponse().getStatus());
        return build(status, status.getReasonPhrase());
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> handleAny(Throwable e) {
        LOG.error("Unexpected error", e);
        return build(Response.Status.INTERNAL_SERVER_ERROR, "Oops, something went wrong!", e.getMessage());
    }

    private RestResponse<ErrorResponse> build(Response.Status status, String message) {
        return RestResponse.ResponseBuilder
            .create(status, new ErrorResponse(status.getStatusCode(), message, null))
            .type(MediaType.APPLICATION_JSON)
            .build();
    }

    private RestResponse<ErrorResponse> build(Response.Status status, String message, String detail) {
        return RestResponse.ResponseBuilder
            .create(status, new ErrorResponse(status.getStatusCode(), message, detail))
            .type(MediaType.APPLICATION_JSON)
            .build();
    }
}
