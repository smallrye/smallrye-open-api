package io.smallrye.openapi.runtime.scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.TreeSet;

import org.eclipse.microprofile.openapi.models.OpenAPI;
import org.eclipse.microprofile.openapi.models.PathItem;
import org.junit.jupiter.api.Test;

import io.smallrye.openapi.runtime.scanner.locatoroverride.AnnotatedOverrideMain;
import io.smallrye.openapi.runtime.scanner.locatoroverride.AnnotatedOverrideRoot;
import io.smallrye.openapi.runtime.scanner.locatoroverride.ReadMain;
import io.smallrye.openapi.runtime.scanner.locatoroverride.ReadSub;
import io.smallrye.openapi.runtime.scanner.locatoroverride.ReadWriteMain;
import io.smallrye.openapi.runtime.scanner.locatoroverride.ReadWriteSub;
import io.smallrye.openapi.runtime.scanner.locatoroverride.Root;

/**
 * A sub-resource locator that is overridden with a covariant return type, where the overriding method does not repeat
 * {@code @Path}. See https://github.com/smallrye/smallrye-open-api/issues/2767
 */
class OverriddenSubresourceLocatorTest extends IndexScannerTestBase {

    private static Set<String> operations(Class<?>... classes) {
        OpenAPI openApi = new OpenApiAnnotationScanner(emptyConfig(), indexOf(classes)).scan();
        Set<String> result = new TreeSet<>();
        if (openApi.getPaths() != null) {
            openApi.getPaths().getPathItems().forEach((path, item) -> {
                for (PathItem.HttpMethod method : item.getOperations().keySet()) {
                    result.add(method + " " + path);
                }
            });
        }
        return result;
    }

    @Test
    void testOverriddenLocatorUsesOverridingReturnType() {
        assertEquals(Set.of("GET /main/sub", "PUT /main/sub"),
                operations(Root.class, ReadWriteMain.class, ReadMain.class, ReadWriteSub.class, ReadSub.class));
    }

    @Test
    void testOverridingLocatorWithItsOwnPath() {
        assertEquals(Set.of("GET /main/other", "PUT /main/other"),
                operations(AnnotatedOverrideRoot.class, AnnotatedOverrideMain.class, ReadMain.class,
                        ReadWriteSub.class, ReadSub.class));
    }
}
