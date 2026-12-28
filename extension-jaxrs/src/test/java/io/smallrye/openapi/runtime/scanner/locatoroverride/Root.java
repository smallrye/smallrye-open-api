package io.smallrye.openapi.runtime.scanner.locatoroverride;

import jakarta.ws.rs.Path;

@Path("")
public class Root {
    @Path("main")
    public ReadWriteMain main() {
        return null;
    }
}
