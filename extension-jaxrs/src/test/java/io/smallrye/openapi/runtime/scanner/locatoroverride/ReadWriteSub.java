package io.smallrye.openapi.runtime.scanner.locatoroverride;

import jakarta.ws.rs.PUT;

public interface ReadWriteSub extends ReadSub {
    @PUT
    void put(String val);
}
