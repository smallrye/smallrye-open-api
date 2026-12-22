package io.smallrye.openapi.runtime.scanner.locatoroverride;

public interface ReadWriteMain extends ReadMain {
    @Override
    ReadWriteSub sub();
}
