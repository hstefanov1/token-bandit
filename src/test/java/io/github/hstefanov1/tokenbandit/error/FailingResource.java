package io.github.hstefanov1.tokenbandit.error;

import io.github.hstefanov1.tokenbandit.llm.LlmProviderException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

@Path("/test/errors")
class FailingResource {

    @GET
    @Path("/provider")
    public String provider() {
        throw new LlmProviderException("Provider unavailable");
    }

    @GET
    @Path("/unexpected")
    public String unexpected() {
        throw new IllegalStateException("Internal error");
    }
}
