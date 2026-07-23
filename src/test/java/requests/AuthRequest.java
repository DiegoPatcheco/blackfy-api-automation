package requests;

import io.restassured.http.Method;
import utilities.BaseRequest;
import utilities.Logs;
import utilities.ResponseManager;

import java.util.Map;

public class AuthRequest extends BaseRequest {
    public void login(String username, String password) {
        Logs.info("(POST) Login Request");

        final var response = getRequest()
                .basePath("login")
                .body(Map.of(
                        "username", username,
                        "password", password,
                        "expiresInMins", 45
                ))
                .request(Method.POST);

        ResponseManager.setResponse(response);
    }
}
