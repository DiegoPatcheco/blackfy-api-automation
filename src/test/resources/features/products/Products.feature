Feature: Products tests

  Background: Products tests preconditions
    Given The user gets authenticated with the server

  @regression @smoke
  Scenario: Get all Products
    When The user calls the Get All Products request
    Then The user verifies that the status code matches 200
    And The user verifies that the "products" collection is not empty
    And The user verifies the Products collection schema response body

  @regression @smoke
  Scenario: Paginate Products
    Given The user paginates Products with skip 1 and limit 2
    When The user calls the Paginated Products request
    Then The user verifies that the status code matches 200
    And The user verifies that the "products" page has skip 1 and limit 2
    And The user verifies the Products collection schema response body

  @regression @smoke
  Scenario: Get single Product
    When The user calls the Get Single Product request with 2 id
    Then The user verifies that the status code matches 200
    And The user verifies the Product schema response body

  @regression @smoke
  Scenario: Delete single Product
    When The user calls the Delete Single Product request with 2 id
    Then The user verifies that the status code matches 200
    And The user verifies the Delete response schema
    And The user verifies that the resource was deleted

  @regression @smoke
  Scenario: Sort Products
    Given The user sorts the Products by "price" value and "asc" order
    When The user calls the Sort Products request
    Then The user verifies that the status code matches 200
    And The user verifies that Products are sorted by "price" in "asc" order

  @regression @smoke
  Scenario: Search Product
    Given The user search the Product that contains "kitchen"
    When The user calls the Search Single Product request
    Then The user verifies that the status code matches 200
    And The user verifies that every Product result contains "kitchen"

  @regression @smoke
  Scenario: Create single Product
    Given The user generates a Product request body
    When The user calls the Create Single Product
    Then The user verifies that the status code matches 201
    And The user verifies the Product mutation response schema
    And The user verifies the Product response matches the generated request body

  @regression @smoke
  Scenario: Update single Product
    Given The user generates a Product request body
    When The user calls the Update Single Product request with 2 id
    Then The user verifies that the status code matches 200
    And The user verifies the Product mutation response schema
    And The user verifies the Product response matches the generated request body

  @regression @smoke
  Scenario: Partial Update single Product
    Given The user generates a Partial Product request body
    When The user calls the Partial Update Single Product request with 2 id
    Then The user verifies that the status code matches 200
    And The user verifies the partial Product response schema
    And The user verifies the partial Product response matches the generated request body
