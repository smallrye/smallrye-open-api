package io.smallrye.openapi.runtime.scanner.locatoroverride;

import jakarta.ws.rs.Path;

public interface AnnotatedOverrideMain extends ReadMain {
    @Override
    @Path("other")
    ReadWriteSub sub();
}
