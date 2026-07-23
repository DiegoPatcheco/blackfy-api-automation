package utilities;

import io.restassured.filter.FilterContext;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.http.Header;
import io.restassured.internal.support.Prettifier;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class RequestFilter extends RequestLoggingFilter {
    private static final String REDACTED = "[REDACTED]";
    private static final Set<String> SENSITIVE_HEADERS = Set.of(
            "authorization",
            "cookie",
            "set-cookie",
            "proxy-authorization",
            "x-api-key"
    );
    private static final Pattern SENSITIVE_JSON_FIELD = Pattern.compile(
            "(?i)(\"(?:password|accessToken|refreshToken|token|secret|apiKey)\"\\s*:\\s*\")([^\"]*)(\")"
    );

    public Response filter(
            FilterableRequestSpecification requestSpec,
            FilterableResponseSpecification responseSpec,
            FilterContext ctx
    ) {
        final var response = ctx.next(requestSpec, responseSpec);
        final var requestInfo = getRequestInfo(requestSpec);
        final var responseInfo = getResponseInfo(response);
        logMessage(requestInfo, responseInfo);
        return response;
    }

    private String getRequestInfo(FilterableRequestSpecification requestSpec) {
        final var requestMethodURL = String.format("(%s) \t %s",
                requestSpec.getMethod(),
                requestSpec.getURI()
        );
        System.out.println(requestMethodURL);

        final var requestHeaderMessage = getHeadersInfo(requestSpec.getHeaders().asList());
        final var requestBodyMessage = redactSensitiveJson(
                new Prettifier().getPrettifiedBodyIfPossible(requestSpec)
        );

        if (requestBodyMessage == null) {
            Logs.trace("requestInfo body is null");
            return String.format(
                    """
                            \n=============================================
                            Request
                            =============================================
                            %s
                            %s
                            """, requestMethodURL, requestHeaderMessage
            );
        } else {
            Logs.trace("requestInfo body is NOT null");
            return String.format(
                    """
                            \n=============================================
                            Request
                            =============================================
                            %s
                            Request Headers:
                            %s
                            Request Body:
                            %s
                            """, requestMethodURL, requestHeaderMessage, requestBodyMessage
            );
        }
    }

    private String getResponseInfo(Response response) {
        final var responseStatusCodeResponseTime =
                String.format("Status Code: %d \t Response Time: %dms",
                        response.getStatusCode(),
                        response.getTime()
                );
        System.out.println(responseStatusCodeResponseTime);

        final var responseHeaderMessage = getHeadersInfo(response.getHeaders().asList());
        final var responseBodyMessage = redactSensitiveJson(response.getBody().asPrettyString());

        if (responseBodyMessage == null) {
            Logs.trace("requestInfo body is null");
            return String.format(
                    """
                            =============================================
                            Response
                            =============================================
                            %s
                            Response Headers:
                            %s
                            """, responseStatusCodeResponseTime, responseHeaderMessage
            );
        } else {
            Logs.trace("requestInfo body is NOT null");
            return String.format(
                    """
                            =============================================
                            Response
                            =============================================
                            %s
                            Response Headers:
                            %s
                            Response Body:
                            %s
                            """, responseStatusCodeResponseTime, responseHeaderMessage, responseBodyMessage
            );
        }
    }

    private String getHeadersInfo(List<Header> listHeader) {
        final var stringBuilder = new StringBuilder();
        for (var header : listHeader) {
            final var headerValue = SENSITIVE_HEADERS.contains(header.getName().toLowerCase(Locale.ROOT))
                    ? REDACTED
                    : header.getValue();
            stringBuilder.append(String.format("\t%s: %s%n", header.getName(), headerValue));
        }
        return stringBuilder.toString();
    }

    private String redactSensitiveJson(String body) {
        if (body == null || body.isBlank()) {
            return body;
        }

        return SENSITIVE_JSON_FIELD.matcher(body).replaceAll("$1" + REDACTED + "$3");
    }

    private void logMessage(String requestInfo, String responseInfo) {
        final var message = String.format("""
                %s
                %s
                """, requestInfo, responseInfo);
        Logs.debug(message);
    }
}
