package io.smallrye.openapi.runtime.scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Set;

import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.models.OpenAPI;
import org.junit.jupiter.api.Test;

import io.quarkus.vertx.web.Route;
import io.quarkus.vertx.web.Route.HttpMethod;
import io.quarkus.vertx.web.RouteBase;

/**
 * Void POST handling is framework specific. Vert.x scanning must not adopt the
 * Jakarta REST rule (204) and must keep its existing generated responses.
 */
class VertxVoidPostResponseTest extends IndexScannerTestBase {

    @RouteBase(path = "/v")
    static class Resource {
        @Route(path = "plain", methods = HttpMethod.POST)
        public void plain() {
        }

        @Route(path = "explicit201", methods = HttpMethod.POST)
        @APIResponse(responseCode = "201")
        public void explicit201() {
        }
    }

    @Test
    void testVoidPostDefaultStatusUnchanged() {
        OpenAPI result = scan(Resource.class);
        var responses = result.getPaths().getPathItem("/v/plain").getPOST().getResponses();
        assertEquals(Set.of("201"), responses.getAPIResponses().keySet());
        assertEquals("Created", responses.getAPIResponse("201").getDescription());
    }

    @Test
    void testVoidPostExplicit201KeepsGeneratedDescription() {
        OpenAPI result = scan(Resource.class);
        var responses = result.getPaths().getPathItem("/v/explicit201").getPOST().getResponses();
        assertEquals(Set.of("201"), responses.getAPIResponses().keySet());
        assertEquals("Created", responses.getAPIResponse("201").getDescription());
        assertNull(responses.getAPIResponse("204"));
    }
}
