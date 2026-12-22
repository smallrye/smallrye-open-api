package io.smallrye.openapi.runtime.scanner.locatoroverride;

import jakarta.ws.rs.GET;

public interface ReadSub {
    @GET
    String get();
}
