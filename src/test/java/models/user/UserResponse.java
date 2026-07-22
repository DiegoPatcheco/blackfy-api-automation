package models.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserResponse(
        @JsonProperty("id") int id,
        @JsonProperty("firstName") String firstName,
        @JsonProperty("lastName") String lastName,
        @JsonProperty("age") int age,
        @JsonProperty("gender") String gender,
        @JsonProperty("email") String email,
        @JsonProperty("phone") String phone,
        @JsonProperty("role") String role,
        @JsonProperty("address") Address address,
        @JsonProperty("company") Company company
) {
}
