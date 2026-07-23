package steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import models.login.LoginResponse;
import org.junit.jupiter.api.Assertions;
import requests.AuthRequest;
import utilities.EnvironmentConfig;
import utilities.ResponseManager;

public class AuthStepDefinition {
    private final AuthRequest authRequest = new AuthRequest();
    private String username;
    private String password;
    private LoginResponse loginResponse;

    @Given("The user gets the {string} credentials Login request body")
    public void getLoginRequestBody(String credentialsType) {
        switch (credentialsType) {
            case "valid" -> {
                username = EnvironmentConfig.required("DUMMYJSON_USERNAME");
                password = EnvironmentConfig.required("DUMMYJSON_PASSWORD");
            }
            case "invalid" -> {
                username = "invalid-user";
                password = "invalid-password";
            }
            case "empty" -> {
                username = "";
                password = "";
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported credential type: %s".formatted(credentialsType)
            );
        }
    }

    @When("The user calls the Login request")
    public void callLoginRequest() {
        authRequest.login(username, password);
    }

    @And("The user gets the Login response body")
    public void getLoginResponseBody() {
        loginResponse = ResponseManager.getResponseBody(LoginResponse.class);
    }

    @And("The user verifies the Login response schema")
    public void verifyLoginResponseSchema() {
        ResponseManager.doSchemaValidation("src/test/resources/schemas/auth/LoginResponse.json");
    }

    @And("The user verifies that the id is positive")
    public void verifyIdIsPositive() {
        Assertions.assertTrue(loginResponse.id() > 0, "Expected the authenticated user id to be positive");
    }

    @And("The user verifies that the authenticated username matches the request")
    public void verifyAuthenticatedUsername() {
        Assertions.assertEquals(username, loginResponse.username(), "Unexpected authenticated username");
    }

    @And("The user verifies that both access and refresh tokens are valid JWTs")
    public void verifyTokensAreValidJwts() {
        Assertions.assertAll(
                () -> assertJwt("access token", loginResponse.accessToken()),
                () -> assertJwt("refresh token", loginResponse.refreshToken())
        );
    }

    private void assertJwt(String tokenName, String token) {
        Assertions.assertNotNull(token, () -> "Expected %s to be present".formatted(tokenName));
        Assertions.assertFalse(token.isBlank(), () -> "Expected %s not to be blank".formatted(tokenName));
        Assertions.assertEquals(
                3,
                token.split("\\.", -1).length,
                () -> "Expected %s to contain three JWT segments".formatted(tokenName)
        );
    }
}
