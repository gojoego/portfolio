package com.gojoego.portfolio;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.bind.annotation.GetMapping;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(ErrorPageTests.FailureController.class)
class ErrorPageTests {

    @Controller
    static class FailureController {

        @GetMapping("/test-failure")
        String fail() {
            throw new IllegalStateException("private diagnostic");
        }
    }

    @ParameterizedTest
    @CsvSource({
            "/missing-page, 404, Page not found.",
            "/test-failure, 500, Something went wrong."
    })
    void rendersSafeErrorPage(String path, int status, String heading, @LocalServerPort int port) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Accept", "text/html")
                .build();
        try (var client = HttpClient.newHttpClient()) {
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());

            assertThat(response.statusCode()).isEqualTo(status);
            assertThat(response.body())
                    .contains("<h1", ">" + heading + "</h1>", "<nav aria-label=\"Primary\"", "<footer")
                    .containsPattern("href=\"/css/app-[a-f0-9]{32}\\.css\"")
                    .containsPattern("<a [^>]*href=\"/\"[^>]*>Back to home</a>")
                    .contains("href=\"https://github.com/gojoego\"", "href=\"https://www.linkedin.com/in/gallegojoe\"",
                            "aria-controls=\"primary-menu\"",
                            "<script defer src=\"/vendor/bootstrap/bootstrap.bundle.min.js\"></script>")
                    .containsOnlyOnce("<script")
                    .doesNotContain(path, "private diagnostic", "IllegalStateException", "FailureController",
                            "aria-current=", "<style", "style=");
            var headers = response.headers();
            assertThat(headers.firstValue("Content-Security-Policy"))
                    .contains("default-src 'self'; object-src 'none'; base-uri 'self'; frame-ancestors 'none'");
            assertThat(headers.firstValue("X-Content-Type-Options")).contains("nosniff");
            assertThat(headers.firstValue("Referrer-Policy")).contains("strict-origin-when-cross-origin");
            assertThat(headers.firstValue("Permissions-Policy")).contains("camera=(), microphone=(), geolocation=()");
        }
    }
}
