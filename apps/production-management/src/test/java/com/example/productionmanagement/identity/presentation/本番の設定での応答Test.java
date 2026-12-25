package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ設定で起動したサーバーの、セッションの Cookie とエラーの画面。 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 本番の設定での応答Test {

    @LocalServerPort
    private int port;

    @Value("${server.servlet.session.timeout}")
    private String 有効期間;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void セッションのCookieはHTTPSだけで送り_スクリプトから読ませない() throws IOException, InterruptedException {
        assertThat(送る(要求("/login")).headers().firstValue("Set-Cookie").orElse(""))
                .contains("JSESSIONID=", "HttpOnly", "SameSite=Lax", "Secure");
        assertThat(有効期間).isEqualTo("30m");
    }

    @Test
    void ログインの画面を開いたまま期限が切れると_開き直す案内が出る() throws IOException, InterruptedException {
        HttpResponse<String> response = 送る(要求("/login").POST(BodyPublishers.noBody()));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.body()).contains("画面を開き直してください", "href=\"/\"");
    }

    private HttpRequest.Builder 要求(String パス) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + パス)).header("Accept", "text/html");
    }

    private static HttpResponse<String> 送る(HttpRequest.Builder 要求) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            return client.send(要求.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
