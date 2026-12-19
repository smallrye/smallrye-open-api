package io.smallrye.openapi.runtime.scanner.locatoroverride;

import jakarta.ws.rs.Path;

public interface ReadMain {
    @Path("sub")
    ReadSub sub();
}
