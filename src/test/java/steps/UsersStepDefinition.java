package steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import models.user.PartialUser;
import models.user.User;
import models.user.UserResponse;
import org.junit.jupiter.api.Assertions;
import requests.UserRequest;
import utilities.ResponseManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;

public class UsersStepDefinition {
    private final UserRequest userRequest = new UserRequest();
    private Map<String, String> queryParamMap;
    private Map<String, Integer> paginationParamMap;
    private User user;
    private PartialUser partialUser;

    @When("The user calls the Get All Users request")
    public void callGetAllUsersRequest() {
        userRequest.getAllUsers();
    }

    @And("The user verifies the Users collection schema response body")
    public void verifyUsersCollectionSchemaResponseBody() {
        ResponseManager.doSchemaValidation("src/test/resources/schemas/user/GetAllUsers.json");
    }

    @Given("The user paginates Users with skip {int} and limit {int}")
    public void paginateUsers(int skip, int limit) {
        paginationParamMap = Map.of("skip", skip, "limit", limit);
    }

    @When("The user calls the Paginated Users request")
    public void callPaginatedUsersRequest() {
        userRequest.getAllUsers(paginationParamMap);
    }

    @When("The user calls the Get Single User request with {int} id")
    public void callGetSingleUserRequest(int id) {
        userRequest.getSingleUser(id);
    }

    @And("The user verifies the User schema response body")
    public void verifyUserSchemaResponseBody() {
        ResponseManager.doSchemaValidation("src/test/resources/schemas/user/GetSingleUser.json");
    }

    @When("The user calls the Delete Single User request with {int} id")
    public void callDeleteSingleUserRequest(int id) {
        userRequest.deleteSingleUser(id);
    }

    @Given("The user sorts the Users by {string} value and {string} order")
    public void sortUsersByValueAndOrder(String key, String value) {
        queryParamMap = Map.of(
                "sortBy", key,
                "order", value
        );
    }

    @When("The user calls the Sort Users request")
    public void callSortUsersRequest() {
        userRequest.sortUsers(queryParamMap);
    }

    @Given("The user filters the User by {string} value and {string} city")
    public void searchUserContaining(String key, String value) {
        queryParamMap = Map.of(
                "key", key,
                "value", value
        );
    }

    @When("The user calls the Search Single User request")
    public void callSearchSingleUserRequest() {
        userRequest.filterUsers(queryParamMap);
    }

    @Given("The user generates a User request body")
    public void generateUserRequestBody() {
        user = User.generateRandomUser();
    }

    @When("The user calls the Create Single User")
    public void callCreateSingleUser() {
        userRequest.createUser(user);
    }

    @When("The user calls the Update Single User request with {int} id")
    public void callUpdateSingleUserRequest(int id) {
        userRequest.updateUser(id, user);
    }

    @Given("The user generates a Partial User request body")
    public void generatePartialUserRequestBody() {
        partialUser = PartialUser.generateRandomPartialUser();
    }

    @When("The user calls the Partial Update Single User request with {int} id")
    public void callPartialUpdateSingleUserRequest(int id) {
        userRequest.partialUpdateUser(id, partialUser);
    }

    @And("The user verifies the User response matches the generated request body")
    public void verifyUserResponseMatchesRequestBody() {
        final var userResponse = ResponseManager.getResponseBody(UserResponse.class);

        Assertions.assertAll(
                () -> Assertions.assertTrue(userResponse.id() > 0, "Expected a positive User id"),
                () -> Assertions.assertEquals(user.firstName(), userResponse.firstName(), "Unexpected User firstName"),
                () -> Assertions.assertEquals(user.lastName(), userResponse.lastName(), "Unexpected User lastName"),
                () -> Assertions.assertEquals(user.age(), userResponse.age(), "Unexpected User age"),
                () -> Assertions.assertEquals(user.gender(), userResponse.gender(), "Unexpected User gender"),
                () -> Assertions.assertEquals(user.email(), userResponse.email(), "Unexpected User email"),
                () -> Assertions.assertEquals(user.phone(), userResponse.phone(), "Unexpected User phone"),
                () -> Assertions.assertEquals(user.role(), userResponse.role(), "Unexpected User role"),
                () -> Assertions.assertEquals(user.address(), userResponse.address(), "Unexpected User address"),
                () -> Assertions.assertEquals(user.company(), userResponse.company(), "Unexpected User company")
        );
    }

    @And("The user verifies the partial User response matches the generated request body")
    public void verifyPartialUserResponseMatchesRequestBody() {
        Assertions.assertAll(
                () -> Assertions.assertEquals(
                        partialUser.firstName(),
                        ResponseManager.getPathAsString("firstName"),
                        "Unexpected partial User firstName"
                ),
                () -> Assertions.assertEquals(
                        partialUser.lastName(),
                        ResponseManager.getPathAsString("lastName"),
                        "Unexpected partial User lastName"
                ),
                () -> Assertions.assertEquals(
                        partialUser.age(),
                        ResponseManager.getCurrentResponsePath("age", Integer.class),
                        "Unexpected partial User age"
                )
        );
    }

    @And("The user verifies that Users are sorted by {string} in {string} order")
    public void verifyUsersAreSorted(String field, String order) {
        final var actualValues = ResponseManager.<Number>getList("users.%s".formatted(field))
                .stream()
                .map(Number::doubleValue)
                .toList();
        final var expectedValues = new ArrayList<>(actualValues);
        expectedValues.sort("desc".equalsIgnoreCase(order) ? Comparator.reverseOrder() : Comparator.naturalOrder());

        Assertions.assertEquals(expectedValues, actualValues, "Users are not sorted as requested");
    }

    @And("The user verifies that every User has {string} equal to {string}")
    public void verifyEveryUserFieldEquals(String field, String expectedValue) {
        final var actualValues = ResponseManager.<String>getList("users.%s".formatted(field));
        Assertions.assertFalse(actualValues.isEmpty(), "Expected User filter results");
        Assertions.assertTrue(
                actualValues.stream().allMatch(expectedValue::equals),
                () -> "Expected every User '%s' value to equal '%s'".formatted(field, expectedValue)
        );
    }
}
