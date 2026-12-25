package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.springframework.boot.test.web.server.LocalServerPort;

public class ログインSteps {

    @LocalServerPort
    private int port;

    private HttpResponse<String> response;

    @もし("ログインせずに受注の画面を開く")
    public void ログインせずに受注の画面を開く() throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newBuilder().followRedirects(Redirect.NORMAL).build()) {
            URI 受注の画面 = URI.create("http://localhost:" + port + "/orders");
            response = client.send(HttpRequest.newBuilder(受注の画面).build(), HttpResponse.BodyHandlers.ofString());
        }
    }

    @ならば("ログインの画面が表示される")
    public void ログインの画面が表示される() {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.uri().getPath()).isEqualTo("/login");
        assertThat(response.body()).contains("<h1>ログイン</h1>");
    }
}
