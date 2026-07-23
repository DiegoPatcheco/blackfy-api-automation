Feature: Users tests

  Background: Users tests preconditions
    Given The user gets authenticated with the server

  @regression @smoke
  Scenario: Get all Users
    When The user calls the Get All Users request
    Then The user verifies that the status code matches 200
    And The user verifies that the "users" collection is not empty
    And The user verifies the Users collection schema response body

  @regression @smoke
  Scenario: Paginate Users
    Given The user paginates Users with skip 1 and limit 2
    When The user calls the Paginated Users request
    Then The user verifies that the status code matches 200
    And The user verifies that the "users" page has skip 1 and limit 2
    And The user verifies the Users collection schema response body

  @regression @smoke
  Scenario: Get single User
    When The user calls the Get Single User request with 2 id
    Then The user verifies that the status code matches 200
    And The user verifies the User schema response body

  @regression @smoke
  Scenario: Delete single User
    When The user calls the Delete Single User request with 2 id
    Then The user verifies that the status code matches 200
    And The user verifies the Delete response schema
    And The user verifies that the resource was deleted

  @regression @smoke
  Scenario: Sort Users
    Given The user sorts the Users by "age" value and "desc" order
    When The user calls the Sort Users request
    Then The user verifies that the status code matches 200
    And The user verifies that Users are sorted by "age" in "desc" order

  @regression @smoke
  Scenario: Filter User
    Given The user filters the User by "address.city" value and "Phoenix" city
    When The user calls the Search Single User request
    Then The user verifies that the status code matches 200
    And The user verifies that every User has "address.city" equal to "Phoenix"

  @regression @smoke
  Scenario: Create single User
    Given The user generates a User request body
    When The user calls the Create Single User
    Then The user verifies that the status code matches 201
    And The user verifies the User mutation response schema
    And The user verifies the User response matches the generated request body

  @regression @smoke
  Scenario: Update single User
    Given The user generates a User request body
    When The user calls the Update Single User request with 2 id
    Then The user verifies that the status code matches 200
    And The user verifies the User mutation response schema
    And The user verifies the User response matches the generated request body

  @regression @smoke
  Scenario: Partial Update single User
    Given The user generates a Partial User request body
    When The user calls the Partial Update Single User request with 2 id
    Then The user verifies that the status code matches 200
    And The user verifies the partial User response schema
    And The user verifies the partial User response matches the generated request body
