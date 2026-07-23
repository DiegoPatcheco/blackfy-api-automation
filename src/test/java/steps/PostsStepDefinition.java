package steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import models.post.PartialPost;
import models.post.Post;
import models.post.PostResponse;
import org.junit.jupiter.api.Assertions;
import requests.PostRequest;
import utilities.ResponseManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;

public class PostsStepDefinition {
    private final PostRequest postRequest = new PostRequest();
    private Map<String, String> queryParamMap;
    private Map<String, Integer> paginationParamMap;
    private Post post;
    private PartialPost partialPost;

    @When("The user calls the Get All Posts request")
    public void callGetAllPostsRequest() {
        postRequest.getAllPosts();
    }

    @And("The user verifies the Posts collection schema response body")
    public void verifyPostsCollectionSchemaResponseBody() {
        ResponseManager.doSchemaValidation("src/test/resources/schemas/post/GetAllPosts.json");
    }

    @Given("The user paginates Posts with skip {int} and limit {int}")
    public void paginatePosts(int skip, int limit) {
        paginationParamMap = Map.of("skip", skip, "limit", limit);
    }

    @When("The user calls the Paginated Posts request")
    public void callPaginatedPostsRequest() {
        postRequest.getAllPosts(paginationParamMap);
    }

    @When("The user calls the Get Single Post request with {int} id")
    public void callGetSinglePostRequest(int id) {
        postRequest.getSinglePost(id);
    }

    @And("The user verifies the Post schema response body")
    public void verifyPostSchemaResponseBody() {
        ResponseManager.doSchemaValidation("src/test/resources/schemas/post/GetSinglePost.json");
    }

    @When("The user calls the Delete Single Post request with {int} id")
    public void callDeleteSinglePostRequest(int id) {
        postRequest.deleteSinglePost(id);
    }

    @Given("The user sorts the Posts by {string} value and {string} order")
    public void sortPostsByValueAndOrder(String key, String value) {
        queryParamMap = Map.of(
                "sortBy", key,
                "order", value
        );
    }

    @When("The user calls the Sort Posts request")
    public void callSortPostsRequest() {
        postRequest.sortPosts(queryParamMap);
    }

    @Given("The user search the Post that contains {string}")
    public void searchPostContaining(String value) {
        queryParamMap = Map.of(
                "q", value
        );
    }

    @When("The user calls the Search Single Post request")
    public void callSearchSinglePostRequest() {
        postRequest.searchPosts(queryParamMap);
    }

    @Given("The user generates a Post request body")
    public void generatePostRequestBody() {
        post = Post.generateRandomPost();
    }

    @When("The user calls the Create Single Post")
    public void callCreateSinglePost() {
        postRequest.createPost(post);
    }

    @When("The user calls the Update Single Post request with {int} id")
    public void callUpdateSinglePostRequest(int id) {
        postRequest.updatePost(id, post);
    }

    @Given("The user generates a Partial Post request body")
    public void generatePartialPostRequestBody() {
        partialPost = PartialPost.generateRandomPartialPost();
    }

    @When("The user calls the Partial Update Single Post request with {int} id")
    public void callPartialUpdateSinglePostRequest(int id) {
        postRequest.partialUpdatePost(id, partialPost);
    }

    @And("The user verifies the Post response matches the generated request body")
    public void verifyPostResponseMatchesRequestBody() {
        final var postResponse = ResponseManager.getResponseBody(PostResponse.class);

        Assertions.assertAll(
                () -> Assertions.assertTrue(postResponse.id() > 0, "Expected a positive Post id"),
                () -> Assertions.assertEquals(post.title(), postResponse.title(), "Unexpected Post title"),
                () -> Assertions.assertEquals(post.body(), postResponse.body(), "Unexpected Post body"),
                () -> Assertions.assertEquals(post.tags(), postResponse.tags(), "Unexpected Post tags"),
                () -> Assertions.assertEquals(post.reactions(), postResponse.reactions(), "Unexpected Post reactions"),
                () -> Assertions.assertEquals(post.userId(), postResponse.userId(), "Unexpected Post userId")
        );
    }

    @And("The user verifies the partial Post response matches the generated request body")
    public void verifyPartialPostResponseMatchesRequestBody() {
        Assertions.assertAll(
                () -> Assertions.assertEquals(
                        partialPost.title(),
                        ResponseManager.getPathAsString("title"),
                        "Unexpected partial Post title"
                ),
                () -> Assertions.assertEquals(
                        partialPost.body(),
                        ResponseManager.getPathAsString("body"),
                        "Unexpected partial Post body"
                )
        );
    }

    @And("The user verifies that Posts are sorted by {string} in {string} order")
    public void verifyPostsAreSorted(String field, String order) {
        final var actualValues = ResponseManager.<Number>getList("posts.%s".formatted(field))
                .stream()
                .map(Number::doubleValue)
                .toList();
        final var expectedValues = new ArrayList<>(actualValues);
        expectedValues.sort("desc".equalsIgnoreCase(order) ? Comparator.reverseOrder() : Comparator.naturalOrder());

        Assertions.assertEquals(expectedValues, actualValues, "Posts are not sorted as requested");
    }

    @And("The user verifies that every Post result contains {string}")
    public void verifyEveryPostResultContains(String expectedText) {
        final var results = ResponseManager.<Map<String, Object>>getList("posts");
        Assertions.assertFalse(results.isEmpty(), "Expected Post search results");
        Assertions.assertTrue(
                results.stream().allMatch(result -> result.toString().toLowerCase().contains(expectedText.toLowerCase())),
                () -> "Expected every Post result to contain '%s'".formatted(expectedText)
        );
    }
}
