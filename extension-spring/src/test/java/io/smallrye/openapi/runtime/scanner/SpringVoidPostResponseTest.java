package io.smallrye.openapi.runtime.scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Set;

import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.models.OpenAPI;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Void POST handling is framework specific. Spring scanning must not adopt the
 * Jakarta REST rule (204) and must keep its existing generated responses.
 */
class SpringVoidPostResponseTest extends IndexScannerTestBase {

    @RestController
    @RequestMapping("/s")
    static class Resource {
        @PostMapping("plain")
        public void plain() {
        }

        @PostMapping("explicit201")
        @APIResponse(responseCode = "201")
        public void explicit201() {
        }
    }

    @Test
    void testVoidPostDefaultStatusUnchanged() {
        OpenAPI result = scan(Resource.class);
        assertEquals(Set.of("201"), result.getPaths().getPathItem("/s/plain").getPOST().getResponses()
                .getAPIResponses().keySet());
        assertEquals("Created", result.getPaths().getPathItem("/s/plain").getPOST().getResponses()
                .getAPIResponse("201").getDescription());
    }

    @Test
    void testVoidPostExplicit201KeepsGeneratedDescription() {
        OpenAPI result = scan(Resource.class);
        var responses = result.getPaths().getPathItem("/s/explicit201").getPOST().getResponses();
        assertEquals(Set.of("201"), responses.getAPIResponses().keySet());
        assertEquals("Created", responses.getAPIResponse("201").getDescription());
        assertNull(responses.getAPIResponse("204"));
    }
}
