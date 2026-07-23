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

    @And("The user verifies that the {string} page has skip {int} and limit {int}")
    public void verifyPagination(String collectionPath, int expectedSkip, int expectedLimit) {
        Assertions.assertAll(
                () -> Assertions.assertEquals(
                        expectedSkip,
                        ResponseManager.getCurrentResponsePath("skip", Integer.class),
                        "Unexpected pagination skip"
                ),
                () -> Assertions.assertEquals(
                        expectedLimit,
                        ResponseManager.getCurrentResponsePath("limit", Integer.class),
                        "Unexpected pagination limit"
                ),
                () -> Assertions.assertEquals(
                        expectedLimit,
                        ResponseManager.getList(collectionPath).size(),
                        () -> "Expected '%s' to contain %d items".formatted(collectionPath, expectedLimit)
                )
        );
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

    @And("The user verifies the Delete response schema")
    public void verifyDeleteResponseSchema() {
        ResponseManager.doSchemaValidation("src/test/resources/schemas/error/DeleteResponse.json");
    }

    @And("The user verifies the {word} mutation response schema")
    public void verifyMutationResponseSchema(String resource) {
        ResponseManager.doSchemaValidation(schemaPath(resource, "Mutation"));
    }

    @And("The user verifies the partial {word} response schema")
    public void verifyPartialMutationResponseSchema(String resource) {
        ResponseManager.doSchemaValidation(schemaPath(resource, "Partial"));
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

    private String schemaPath(String resource, String operation) {
        return switch (resource) {
            case "Post" -> "src/test/resources/schemas/post/%sPost.json".formatted(operation);
            case "Product" -> "src/test/resources/schemas/product/%sProduct.json".formatted(operation);
            case "User" -> "src/test/resources/schemas/user/%sUser.json".formatted(operation);
            default -> throw new IllegalArgumentException("Unsupported schema resource: " + resource);
        };
    }
}
