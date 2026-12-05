package io.smallrye.openapi.runtime.scanner;

import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;

import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponseSchema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import io.smallrye.openapi.api.SmallRyeOASConfig;

/**
 * @author Michael Edgar {@literal <michael@xlate.io>} and Scott Curtis {@literal <Scott.Curtis@ibm.com>}
 */
class ApiResponseTests extends IndexScannerTestBase {

    @Test
    void testJavaxResponseGenerationSuppressedByApiResourcesAnnotation() throws IOException, JSONException {
        assertJsonEquals("responses.generation-suppressed-by-api-responses-annotation.json",
                test.io.smallrye.openapi.runtime.scanner.javax.ResponseGenerationSuppressedByApiResourcesAnnotationTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.javax.Pet.class, javax.json.JsonString.class);
    }

    @Test
    void testJakartaResponseGenerationSuppressedByApiResourcesAnnotation() throws IOException, JSONException {
        assertJsonEquals("responses.generation-suppressed-by-api-responses-annotation.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.ResponseGenerationSuppressedByApiResourcesAnnotationTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.jakarta.Pet.class, jakarta.json.JsonString.class);
    }

    @Test
    void testJavaxResponseGenerationSuppressedBySuppliedDefaultApiResource() throws IOException, JSONException {
        assertJsonEquals("responses.generation-suppressed-by-supplied-default-api-response.json",
                test.io.smallrye.openapi.runtime.scanner.javax.ResponseGenerationSuppressedBySuppliedDefaultApiResourceTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.javax.Pet.class, javax.json.JsonString.class);
    }

    @Test
    void testJakartaResponseGenerationSuppressedBySuppliedDefaultApiResource() throws IOException, JSONException {
        assertJsonEquals("responses.generation-suppressed-by-supplied-default-api-response.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.ResponseGenerationSuppressedBySuppliedDefaultApiResourceTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.jakarta.Pet.class, jakarta.json.JsonString.class);
    }

    @Test
    void testJavaxResponseGenerationSuppressedByStatusOmission() throws IOException, JSONException {
        assertJsonEquals("responses.generation-suppressed-by-status-omission.json",
                test.io.smallrye.openapi.runtime.scanner.javax.ResponseGenerationSuppressedByStatusOmissionTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.javax.Pet.class, javax.json.JsonString.class);
    }

    @Test
    void testJakartaResponseGenerationSuppressedByStatusOmission() throws IOException, JSONException {
        assertJsonEquals("responses.generation-suppressed-by-status-omission.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.ResponseGenerationSuppressedByStatusOmissionTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.jakarta.Pet.class, jakarta.json.JsonString.class);
    }

    @Test
    void testJavaxResponseGenerationEnabledByIncompleteApiResponse() throws IOException, JSONException {
        assertJsonEquals("responses.generation-enabled-by-incomplete-api-response.json",
                test.io.smallrye.openapi.runtime.scanner.javax.ResponseGenerationEnabledByIncompleteApiResponseTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.javax.Pet.class, javax.json.JsonString.class);
    }

    @Test
    void testJakartaResponseGenerationEnabledByIncompleteApiResponse() throws IOException, JSONException {
        assertJsonEquals("responses.generation-enabled-by-incomplete-api-response.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.ResponseGenerationEnabledByIncompleteApiResponseTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.jakarta.Pet.class, jakarta.json.JsonString.class);
    }

    @Test
    void testJakartaResponseGenerationJsonExampleApiResourceTestResource() throws IOException, JSONException {
        assertJsonEquals("responses.generation-json-example-api-response.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.ResponseGenerationJsonExampleApiResourceTestResource.class);
    }

    @Test
    void testJavaxResponseMultipartGeneration() throws IOException, JSONException {
        assertJsonEquals("responses.multipart-generation.json",
                test.io.smallrye.openapi.runtime.scanner.javax.ResponseMultipartGenerationTestResource.class);
    }

    @Test
    void testJakartaResponseMultipartGeneration() throws IOException, JSONException {
        assertJsonEquals("responses.multipart-generation.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.ResponseMultipartGenerationTestResource.class);
    }

    @Test
    void testJavaxVoidPostResponseGeneration() throws IOException, JSONException {
        assertJsonEquals("responses.void-post-response-generation.json",
                test.io.smallrye.openapi.runtime.scanner.javax.VoidPostResponseGenerationTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.javax.Pet.class, javax.json.JsonString.class);
    }

    @Test
    void testJakartaVoidPostResponseGeneration() throws IOException, JSONException {
        assertJsonEquals("responses.void-post-response-generation.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.VoidPostResponseGenerationTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.jakarta.Pet.class, jakarta.json.JsonString.class);
    }

    @Test
    void testJakartaUnannotatedVoidPostResponse() throws IOException, JSONException {
        @jakarta.ws.rs.Path("/hello")
        class Resource {

            @jakarta.ws.rs.POST
            public void withoutBody() {
            }
        }

        assertJsonEquals("responses.unannotated-void-post.json",
                Resource.class);
    }

    @Test
    void testJavaxUnannotatedVoidPostResponse() throws IOException, JSONException {
        @javax.ws.rs.Path("/hello")
        class Resource {

            @javax.ws.rs.POST
            public void withoutBody() {
            }
        }

        assertJsonEquals("responses.unannotated-void-post.json",
                Resource.class);
    }

    @Test
    void testUniVoidPostResponse() throws IOException, JSONException {
        @jakarta.ws.rs.Path("/hello")
        class Resource {

            @jakarta.ws.rs.POST
            public io.smallrye.mutiny.Uni<Void> withoutBody() {
                return null;
            }
        }

        assertJsonEquals("responses.unannotated-void-post.json",
                Resource.class);
    }

    @Test
    void testCompletionStageVoidPostResponse() throws IOException, JSONException {
        @jakarta.ws.rs.Path("/hello")
        class Resource {

            @jakarta.ws.rs.POST
            public java.util.concurrent.CompletionStage<Void> withoutBody() {
                return null;
            }
        }

        assertJsonEquals("responses.unannotated-void-post.json",
                Resource.class);
    }

    @Test
    void testVoidPostResponseSchemaDefault() throws IOException, JSONException {
        @jakarta.ws.rs.Path("/hello")
        class Resource {

            @jakarta.ws.rs.POST
            @APIResponseSchema(value = void.class)
            public void withoutBody() {
            }
        }

        assertJsonEquals("responses.void-post-schema-default.json",
                Resource.class);
    }

    @Test
    void testJavaxVoidNonPostResponseGeneration() throws IOException, JSONException {
        assertJsonEquals("responses.void-nonpost-response-generation.json",
                test.io.smallrye.openapi.runtime.scanner.javax.VoidNonPostResponseGenerationTestResource.class);
    }

    @Test
    void testJakartaVoidNonPostResponseGeneration() throws IOException, JSONException {
        assertJsonEquals("responses.void-nonpost-response-generation.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.VoidNonPostResponseGenerationTestResource.class);
    }

    @Test
    void testJavaxVoidAsyncResponseGeneration() throws IOException, JSONException {
        assertJsonEquals("responses.void-async-response-generation.json",
                test.io.smallrye.openapi.runtime.scanner.javax.VoidAsyncResponseGenerationTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.ServerError.class);
    }

    @Test
    void testJakartaVoidAsyncResponseGeneration() throws IOException, JSONException {
        assertJsonEquals("responses.void-async-response-generation.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.VoidAsyncResponseGenerationTestResource.class,
                test.io.smallrye.openapi.runtime.scanner.ServerError.class);
    }

    @Test
    void testJavaxReferenceResponse() throws IOException, JSONException {
        assertJsonEquals("responses.component-status-reuse.json",
                test.io.smallrye.openapi.runtime.scanner.javax.ReferenceResponseTestApp.class,
                test.io.smallrye.openapi.runtime.scanner.javax.ReferenceResponseTestResource.class,
                javax.json.JsonObject.class);
    }

    @Test
    void testJakartaReferenceResponse() throws IOException, JSONException {
        assertJsonEquals("responses.component-status-reuse.json",
                test.io.smallrye.openapi.runtime.scanner.jakarta.ReferenceResponseTestApp.class,
                test.io.smallrye.openapi.runtime.scanner.jakarta.ReferenceResponseTestResource.class,
                jakarta.json.JsonObject.class);
    }

    @Test
    void testJavaxGenericTypeVariableResponses() throws IOException, JSONException {
        assertJsonEquals("responses.generic-type-variables.json",
                test.io.smallrye.openapi.runtime.scanner.Apple.class,
                test.io.smallrye.openapi.runtime.scanner.javax.BaseResource2.class,
                test.io.smallrye.openapi.runtime.scanner.javax.TestResource3.class);
    }

    @Test
    void testJakartaGenericTypeVariableResponses() throws IOException, JSONException {
        assertJsonEquals("responses.generic-type-variables.json",
                test.io.smallrye.openapi.runtime.scanner.Apple.class,
                test.io.smallrye.openapi.runtime.scanner.jakarta.BaseResource2.class,
                test.io.smallrye.openapi.runtime.scanner.jakarta.TestResource3.class);
    }

    @Test
    void testJavaxMultivaluedCustomMapTypeResponse() throws IOException, JSONException {
        @javax.ws.rs.Path("map")
        @SuppressWarnings("unused")
        class Resource {
            class CustomRequest {
                public String requestName;
            }

            class CustomResponse {
                public String responseName;
            }

            @javax.ws.rs.POST
            @javax.ws.rs.Consumes(javax.ws.rs.core.MediaType.APPLICATION_JSON)
            @javax.ws.rs.Produces(javax.ws.rs.core.MediaType.APPLICATION_JSON)
            public javax.ws.rs.core.MultivaluedMap<String, Map<String, CustomResponse>> getMapOfListsOfMaps(
                    javax.ws.rs.core.MultivaluedMap<String, Map<String, CustomRequest>> request) {
                return null;
            }
        }

        assertJsonEquals("responses.nested-parameterized-collection-types.json",
                Resource.class,
                Resource.CustomRequest.class,
                Resource.CustomResponse.class,
                javax.ws.rs.core.MultivaluedMap.class,
                Collection.class,
                List.class,
                Map.class,
                NavigableMap.class,
                HashMap.class);
    }

    @Test
    void testJakartaMultivaluedCustomMapTypeResponse() throws IOException, JSONException {
        @jakarta.ws.rs.Path("map")
        @SuppressWarnings("unused")
        class Resource {
            class CustomRequest {
                public String requestName;
            }

            class CustomResponse {
                public String responseName;
            }

            @jakarta.ws.rs.POST
            @jakarta.ws.rs.Consumes(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
            @jakarta.ws.rs.Produces(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
            public jakarta.ws.rs.core.MultivaluedMap<String, Map<String, CustomResponse>> getMapOfListsOfMaps(
                    jakarta.ws.rs.core.MultivaluedMap<String, Map<String, CustomRequest>> request) {
                return null;
            }
        }

        assertJsonEquals("responses.nested-parameterized-collection-types.json",
                Resource.class,
                Resource.CustomRequest.class,
                Resource.CustomResponse.class,
                jakarta.ws.rs.core.MultivaluedMap.class,
                Collection.class,
                List.class,
                Map.class,
                NavigableMap.class,
                HashMap.class);
    }

    @Test
    void testKotlinContinuationStringResponse() throws IOException, JSONException {
        @jakarta.ws.rs.Path("/hello")
        @jakarta.ws.rs.Consumes({ "text/plain" })
        class Resource {

            /**
             * Java equivalent of Kotlin function
             * <code>
             * suspend fun hello(): String {
             *     return "Hello RESTEasy Reactive"
             * }
             * </code>
             *
             * @param completion maps to Kotlin string return type when using `suspend`
             * @return nothing
             */
            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Path("/async")
            @jakarta.ws.rs.Produces({ "text/plain" })
            public Object hello1(kotlin.coroutines.Continuation<? super String> completion) {
                return null;
            }

            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Path("/sync")
            @jakarta.ws.rs.Produces({ "text/plain" })
            public String hello2() {
                return "Hello";
            }
        }

        assertJsonEquals("responses.kotlin-continuation.json",
                Resource.class,
                kotlin.coroutines.Continuation.class,
                kotlin.coroutines.CoroutineContext.class);
    }

    @Test
    void testStandinGenericTypeArgumentResolution() throws IOException, JSONException {
        abstract class Either<L, R> implements Iterable<R> {
            @Override
            public Iterator<R> iterator() {
                return null;
            }
        }

        @jakarta.ws.rs.Path("/")
        class Test {
            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Path("/either")
            @jakarta.ws.rs.Produces({ "text/plain" })
            public Either<Integer, String> getEither() {
                return null;
            }
        }

        assertJsonEquals("responses.standin-generic-type-resolved.json", Test.class, Either.class);
    }

    @Test
    void testKotlinContinuationOpaqueResponse() throws IOException, JSONException {
        @jakarta.ws.rs.Path("/")
        class Resource {
            @jakarta.ws.rs.POST
            @jakarta.ws.rs.Produces({ "text/plain" })
            @jakarta.ws.rs.Consumes({ "application/json" })
            @jakarta.ws.rs.Path("1")
            public Object wrongRequestBody(kotlin.Pair<String, String> var1,
                    kotlin.coroutines.Continuation<? super jakarta.ws.rs.core.Response> $completion) {
                return null;
            }

            @jakarta.ws.rs.POST
            @jakarta.ws.rs.Produces({ "text/plain" })
            @jakarta.ws.rs.Consumes({ "application/json" })
            @jakarta.ws.rs.Path("2")
            public jakarta.ws.rs.core.Response alsoWrong(kotlin.Pair<String, String> aPair) {
                return null;
            }
        }

        assertJsonEquals("responses.kotlin-continuation-opaque.json", Resource.class, kotlin.Pair.class);
    }

    @Test
    void testMutinyUniTypes() throws IOException, JSONException {
        @jakarta.ws.rs.Path("/item")
        class TestResource {
            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Produces({ "text/plain" })
            public io.smallrye.mutiny.Uni<String> getItem() {
                return null;
            }

            @jakarta.ws.rs.DELETE
            public io.smallrye.mutiny.Uni<Void> deleteItem() {
                return null;
            }
        }

        assertJsonEquals("responses.mutiny-uni.json", TestResource.class);
    }

    @Test
    /*
     * Test case for Smallrye OpenAPI issue #1026.
     *
     * https://github.com/smallrye/smallrye-open-api/issues/1026
     */
    void testAPIResponseSchema() throws IOException, JSONException {
        @jakarta.ws.rs.Path("/item/{id}")
        class TestResource {
            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Produces({ "text/plain", "application/yaml" })
            @APIResponseSchema(responseCode = "200", value = String.class, responseDescription = "Multiple types of string response content")
            public java.util.concurrent.CompletionStage<jakarta.ws.rs.core.Response> getItem() {
                return null;
            }

            @jakarta.ws.rs.PUT
            @jakarta.ws.rs.Produces({ "text/plain", "application/yaml" })
            @APIResponse(responseCode = "202", description = "No response content w/@Produces (content not specified + is not default '200' status)")
            @APIResponseSchema(responseCode = "204", value = void.class, responseDescription = "No response content w/@Produces (schema is void + is not default '200' status)")
            public java.util.concurrent.CompletionStage<jakarta.ws.rs.core.Response> updateItem(String item) {
                return null;
            }

            @jakarta.ws.rs.DELETE
            @APIResponseSchema(responseCode = "202", value = void.class, responseDescription = "No response content w/o @Produces")
            @APIResponse(responseCode = "204", description = "No response content w/o @Produces (content not specified + is not default '200' status)")
            public java.util.concurrent.CompletionStage<jakarta.ws.rs.core.Response> deleteItem() {
                return null;
            }
        }

        assertJsonEquals("responses.api-response-schema-variations.json", TestResource.class);
    }

    @Test
    /*
     * Test case for Smallrye OpenAPI issue #1234.
     *
     * https://github.com/smallrye/smallrye-open-api/issues/1234
     */
    void testNonJaxRsMethodsSkipped() throws IOException, JSONException {
        @Schema(name = "Reference")
        abstract class Reference {
            abstract String getName();
        }
        @Schema(name = "ReferencesResponse")
        abstract class ReferencesResponse {
            abstract List<Reference> getReferences();
        }
        abstract class TreeApi {
            abstract ReferencesResponse getAllReferences();

            @APIResponseSchema(value = ReferencesResponse.class, responseDescription = "Will not be scanned")
            abstract Reference getDefaultBranch();
        }
        @jakarta.ws.rs.Path("trees")
        class HttpTreeApi extends TreeApi {

            @Override
            @jakarta.ws.rs.GET
            public ReferencesResponse getAllReferences() {
                return null;
            }

            @Override
            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Path("tree")
            public Reference getDefaultBranch() {
                return null;
            }
        }

        assertJsonEquals("responses.nonjaxrs-methods-skipped.json", TreeApi.class,
                HttpTreeApi.class,
                Reference.class,
                ReferencesResponse.class);
    }

    /*
     * Test case for Smallrye OpenAPI issue #2315.
     *
     * https://github.com/smallrye/smallrye-open-api/issues/2315
     */
    @ParameterizedTest
    @CsvSource({
            "true,  responses.multivariant-internal-with-default.json",
            "false, responses.multivariant-internal-with-code.json"
    })
    void testMultiVariantDefaultResponseType(Boolean defaultResponse, String expectedResource)
            throws IOException, JSONException {
        @jakarta.ws.rs.Path("data")
        class DataApi {
            @jakarta.ws.rs.GET
            @jakarta.ws.rs.PUT
            @jakarta.ws.rs.POST
            @jakarta.ws.rs.DELETE
            @jakarta.ws.rs.Path("endpoint")
            @jakarta.ws.rs.Produces({
                    jakarta.ws.rs.core.MediaType.APPLICATION_OCTET_STREAM,
                    jakarta.ws.rs.core.MediaType.APPLICATION_JSON,
                    jakarta.ws.rs.core.MediaType.APPLICATION_XML,
            })
            public jakarta.ws.rs.core.Response handle() {
                return null;
            }
        }

        assertJsonEquals(expectedResource, scan(
                config(SmallRyeOASConfig.SMALLRYE_GENERIC_RESPONSE_USE_DEFAULT, defaultResponse),
                (java.io.InputStream) null,
                DataApi.class));
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @APIResponses({ // NOSONAR - both @APIResponses + @APIResponse wanted directly
            @APIResponse(responseCode = "400", description = "Really Bad Request"),
            @APIResponse(responseCode = "406", description = "Not Acceptable")
    })
    @APIResponse(responseCode = "404", description = "Not found")
    @interface WithClientErrors {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @APIResponse(responseCode = "500", description = "Internal server error")
    @APIResponses({ // NOSONAR - both @APIResponses + @APIResponse wanted directly
            @APIResponse(responseCode = "502", description = "Bad Gateway"),
            @APIResponse(responseCode = "504", description = "Gateway Timeout")
    })
    @interface WithServerErrors {
    }

    @Test
    void testAnnotationComposition() throws IOException, JSONException {

        @jakarta.ws.rs.Path("hello")
        class HelloApi {

            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Produces(jakarta.ws.rs.core.MediaType.TEXT_PLAIN)
            @APIResponses({ // NOSONAR - both @APIResponses + @APIResponse wanted directly on method
                    @APIResponse(responseCode = "200", description = "OK"),
                    @APIResponse(responseCode = "301", description = "See Other")
            })
            @WithClientErrors
            @WithServerErrors
            @APIResponse(responseCode = "403", description = "Not Authorized")
            public String sayHello() {
                return "Goodbye";
            }
        }

        assertJsonEquals("responses.multi-location-composition.json", HelloApi.class, WithClientErrors.class,
                WithServerErrors.class);
    }

    @Test
    /*
     * Test case for Smallrye OpenAPI issue #2474.
     *
     * https://github.com/smallrye/smallrye-open-api/issues/2474
     */
    void testStreamReturnType() throws IOException, JSONException {
        @Schema(name = "Bean")
        class Bean {
        }

        @jakarta.ws.rs.Path("stream")
        class StreamAPI {
            @jakarta.ws.rs.GET
            public java.util.stream.Stream<Bean> get() {
                return null;
            }
        }

        assertJsonEquals("responses.stream-return-type.json", Bean.class, StreamAPI.class);
    }

    @Test
    /*
     * Test case for Smallrye OpenAPI issue 2535 and Quarkus issue 51109.
     *
     * https://github.com/smallrye/smallrye-open-api/issues/2535
     * https://github.com/quarkusio/quarkus/issues/51109
     */
    void testServerSentEvents() throws IOException, JSONException {
        @jakarta.ws.rs.Path("streams")
        class ServerSentEventAPI {
            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Path("sse-flow")
            @jakarta.ws.rs.Produces(jakarta.ws.rs.core.MediaType.SERVER_SENT_EVENTS)
            public kotlinx.coroutines.flow.Flow<String> getSseFlow() {
                return null;
            }

            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Path("json-flow")
            @jakarta.ws.rs.Produces(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
            public kotlinx.coroutines.flow.Flow<String> getJsonFlow() {
                return null;
            }

            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Path("sse-multi")
            @jakarta.ws.rs.Produces(jakarta.ws.rs.core.MediaType.SERVER_SENT_EVENTS)
            public io.smallrye.mutiny.Multi<String> getSseMulti() {
                return null;
            }

            @jakarta.ws.rs.GET
            @jakarta.ws.rs.Path("json-multi")
            @jakarta.ws.rs.Produces(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
            public io.smallrye.mutiny.Multi<String> getJsonMulti() {
                return null;
            }
        }

        assertJsonEquals("responses.server-sent-events.json", ServerSentEventAPI.class);
    }
}
