package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

/** 本番の設定では、セッションの Cookie を HTTPS だけで送り、スクリプトから読ませない。 */
@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {
            "spring.profiles.active=dev",
            "server.servlet.session.cookie.secure=true"
        })
class セッションのCookieTest {

    @LocalServerPort
    private int port;

    @Test
    void Cookieの属性() throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> response = client.send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/login")).build(),
                    HttpResponse.BodyHandlers.ofString());

            assertThat(response.headers().firstValue("Set-Cookie").orElse(""))
                    .contains("JSESSIONID=", "HttpOnly", "SameSite=Lax", "Secure");
        }
    }
}
