Feature: Auth tests

  @regression @smoke
  Scenario: Login with valid credentials
    Given The user gets the "valid" credentials Login request body
    When The user calls the Login request
    Then The user verifies that the status code matches 200
    And The user gets the Login response body
    And The user verifies the Login response schema
    And The user verifies that the id is positive
    And The user verifies that the authenticated username matches the request
    And The user verifies that both access and refresh tokens are valid JWTs
