package utilities;

import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;

import java.io.File;
import java.util.Objects;

public class ResponseManager {
    private static final ThreadLocal<Response> response = new ThreadLocal<>();

    public static void verifyStatusCode(int expectedStatusCode) {
        Assertions.assertEquals(
                expectedStatusCode,
                getCurrentResponse().getStatusCode(),
                "Unexpected HTTP status code"
        );
    }

    public static void verifyResponseTime(int expectedResponseTime) {
        final var responseTime = getCurrentResponse().getTime();
        Assertions.assertTrue(
                responseTime < expectedResponseTime,
                () -> "Expected response time below %d ms, but was %d ms"
                        .formatted(expectedResponseTime, responseTime)
        );
    }

    public static void doSchemaValidation(String schemaFilePath) {
        getCurrentResponse()
                .then()
                .body(JsonSchemaValidator.matchesJsonSchema(new File(schemaFilePath)));
    }

    public static <T> T getResponseBody(Class<T> clazz) {
        return getCurrentResponse().body().as(clazz);
    }

    public static String getPathAsString(String path) {
        final var value = getRequiredPath(path);
        return value.toString();
    }

    public static <T> T getCurrentResponsePath(String path, Class<T> clazz) {
        return clazz.cast(getRequiredPath(path));
    }

    private static Object getRequiredPath(String path) {
        final var value = getCurrentResponse().path(path);
        if (value == null) {
            throw new IllegalStateException("Response path '%s' was not found".formatted(path));
        }
        return value;
    }

    public static void setResponse(Response response) {
        ResponseManager.response.set(Objects.requireNonNull(response, "Response cannot be null"));
    }

    public static void clear() {
        response.remove();
    }

    private static Response getCurrentResponse() {
        final var currentResponse = response.get();
        if (currentResponse == null) {
            throw new IllegalStateException("Response is not initialized for the current scenario");
        }
        return currentResponse;
    }
}
