package utilities;

import io.restassured.specification.RequestSpecification;

import java.util.Objects;

public class RequestProvider {
    private static final ThreadLocal<RequestSpecification> threadLocal = new ThreadLocal<>();

    public void set(RequestSpecification request) {
        threadLocal.set(Objects.requireNonNull(request, "Request specification cannot be null"));
    }

    public RequestSpecification get() {
        final var request = threadLocal.get();
        if (request == null) {
            throw new IllegalStateException("Request specification is not initialized for the current scenario");
        }
        return request;
    }

    public void remove() {
        threadLocal.remove();
    }
}
