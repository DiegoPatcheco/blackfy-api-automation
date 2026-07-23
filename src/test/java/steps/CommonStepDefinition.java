package steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.junit.jupiter.api.Assertions;
import utilities.RequestManager;
import utilities.ResponseManager;

public class CommonStepDefinition {
    private final RequestManager requestManager = new RequestManager();

    @Then("The user verifies that the status code matches {int}")
    public void verifyStatusCode(int statusCode) {
        ResponseManager.verifyStatusCode(statusCode);
    }

    @Given("The user gets authenticated with the server")
    public void initAuth() {
        requestManager.initAuth();
    }

    @And("The user verifies that the {string} collection is not empty")
    public void verifyCollectionIsNotEmpty(String collectionPath) {
        final var items = ResponseManager.getList(collectionPath);
        Assertions.assertFalse(items.isEmpty(), () -> "Expected '%s' to contain results".formatted(collectionPath));
    }

    @And("The user verifies that the resource was deleted")
    public void verifyResourceWasDeleted() {
        Assertions.assertAll(
                () -> Assertions.assertTrue(
                        ResponseManager.getCurrentResponsePath("isDeleted", Boolean.class),
                        "Expected isDeleted to be true"
                ),
                () -> Assertions.assertFalse(
                        ResponseManager.getPathAsString("deletedOn").isBlank(),
                        "Expected deletedOn to be present"
                )
        );
    }

    @And("The user verifies that the error message contains {string}")
    public void verifyErrorMessageContains(String expectedText) {
        final var message = ResponseManager.getPathAsString("message");
        Assertions.assertTrue(
                message.toLowerCase().contains(expectedText.toLowerCase()),
                () -> "Expected error message to contain '%s', but was '%s'".formatted(expectedText, message)
        );
    }

    @And("The user verifies the error response schema")
    public void verifyErrorResponseSchema() {
        ResponseManager.doSchemaValidation("src/test/resources/schemas/error/ErrorResponse.json");
    }
}
