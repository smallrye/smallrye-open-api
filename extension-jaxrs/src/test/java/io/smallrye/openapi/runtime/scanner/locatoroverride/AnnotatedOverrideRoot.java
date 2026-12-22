package io.smallrye.openapi.runtime.scanner.locatoroverride;

import jakarta.ws.rs.Path;

@Path("")
public class AnnotatedOverrideRoot {
    @Path("main")
    public AnnotatedOverrideMain main() {
        return null;
    }
}
