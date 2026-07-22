package utilities;

public final class EnvironmentConfig {
    private static final String DEFAULT_API_BASE_URL = "https://dummyjson.com/auth";

    private EnvironmentConfig() {
    }

    public static String apiBaseUrl() {
        return System.getenv().getOrDefault("API_BASE_URL", DEFAULT_API_BASE_URL);
    }

    public static String required(String variableName) {
        final var value = System.getenv(variableName);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable '%s' is not configured".formatted(variableName)
            );
        }
        return value;
    }
}
