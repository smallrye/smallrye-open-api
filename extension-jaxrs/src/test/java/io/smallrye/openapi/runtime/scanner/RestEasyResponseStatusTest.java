package io.smallrye.openapi.runtime.scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Set;

import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponseSchema;
import org.eclipse.microprofile.openapi.models.OpenAPI;
import org.eclipse.microprofile.openapi.models.responses.APIResponses;
import org.jboss.resteasy.reactive.ResponseStatus;
import org.jboss.resteasy.reactive.RestResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.smallrye.mutiny.Uni;

class RestEasyResponseStatusTest extends IndexScannerTestBase {

    @jakarta.ws.rs.Path("/status")
    static class JakartaResource {

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("created")
        @ResponseStatus(201)
        public void created() {
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("accepted")
        @ResponseStatus(202)
        public void accepted() {
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("entity")
        @jakarta.ws.rs.Produces("text/plain")
        @ResponseStatus(201)
        public String entity() {
            return null;
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("explicit")
        @ResponseStatus(201)
        @APIResponse(responseCode = "201", description = "Explicit description")
        public void explicit() {
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("plain")
        public void plain() {
        }
    }

    @javax.ws.rs.Path("/status")
    static class JavaxResource {

        @javax.ws.rs.POST
        @javax.ws.rs.Path("created")
        @ResponseStatus(201)
        public void created() {
        }

        @javax.ws.rs.POST
        @javax.ws.rs.Path("accepted")
        @ResponseStatus(202)
        public void accepted() {
        }

        @javax.ws.rs.POST
        @javax.ws.rs.Path("entity")
        @javax.ws.rs.Produces("text/plain")
        @ResponseStatus(201)
        public String entity() {
            return null;
        }

        @javax.ws.rs.POST
        @javax.ws.rs.Path("explicit")
        @ResponseStatus(201)
        @APIResponse(responseCode = "201", description = "Explicit description")
        public void explicit() {
        }

        @javax.ws.rs.POST
        @javax.ws.rs.Path("plain")
        public void plain() {
        }
    }

    @jakarta.ws.rs.Path("/status")
    static class AdditionalResource {

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("schema")
        @ResponseStatus(201)
        @APIResponseSchema(responseCode = "202", value = String.class, responseDescription = "Explicit schema")
        public String schema() {
            return null;
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("explicit-responses")
        @ResponseStatus(201)
        @org.eclipse.microprofile.openapi.annotations.responses.APIResponses({
                @APIResponse(responseCode = "202", description = "Explicit accepted"),
                @APIResponse(responseCode = "400", description = "Bad request")
        })
        public void explicitResponses() {
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("empty")
        @ResponseStatus(201)
        @org.eclipse.microprofile.openapi.annotations.responses.APIResponses({})
        public void empty() {
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("nonstandard")
        @ResponseStatus(299)
        public void nonstandard() {
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("response")
        @ResponseStatus(202)
        public jakarta.ws.rs.core.Response response() {
            return null;
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("rest-response")
        @ResponseStatus(202)
        public RestResponse<Void> restResponse() {
            return null;
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("uni-rest-response")
        @ResponseStatus(202)
        public Uni<RestResponse<Void>> uniRestResponse() {
            return null;
        }

        @jakarta.ws.rs.POST
        @jakarta.ws.rs.Path("uni")
        @ResponseStatus(202)
        public Uni<Void> uni() {
            return null;
        }
    }

    @ParameterizedTest
    @ValueSource(classes = { JakartaResource.class, JavaxResource.class })
    void testResponseStatus(Class<?> resource) {
        OpenAPI result = scan(resource);
        assertResponse(result, "created", "201", "Created");
        assertResponse(result, "accepted", "202", "Accepted");
        assertResponse(result, "entity", "201", "Created");
        assertNotNull(responses(result, "entity").getAPIResponse("201").getContent()
                .getMediaType("text/plain").getSchema());
        assertResponse(result, "explicit", "201", "Explicit description");
        assertResponse(result, "plain", "204", "No Content");
    }

    @Test
    void testAdditionalResponseStatusCases() {
        OpenAPI result = scan(AdditionalResource.class);
        assertResponse(result, "schema", "202", "Explicit schema");
        assertEquals(Set.of("202", "400"), responses(result, "explicit-responses").getAPIResponses().keySet());
        assertEquals("Explicit accepted", responses(result, "explicit-responses").getAPIResponse("202").getDescription());
        assertNull(result.getPaths().getPathItem("/status/empty").getPOST().getResponses());
        assertResponse(result, "nonstandard", "299", "Unknown");
        assertResponse(result, "rest-response", "204", "No Content");
        assertResponse(result, "uni-rest-response", "204", "No Content");
        assertResponse(result, "uni", "202", "Accepted");
        // A JAX-RS Response supplies its own status; keep the existing inference.
        assertNull(responses(result, "response").getAPIResponse("202"));
    }

    private static APIResponses responses(OpenAPI result, String path) {
        return result.getPaths().getPathItem("/status/" + path).getPOST().getResponses();
    }

    private static void assertResponse(OpenAPI result, String path, String status, String description) {
        APIResponses responses = responses(result, path);
        assertEquals(Set.of(status), responses.getAPIResponses().keySet(), path);
        assertEquals(description, responses.getAPIResponse(status).getDescription(), path);
    }
}
