package com.example.salesmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.ならば;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.springframework.boot.test.web.server.LocalServerPort;

/** 稼働の確認。 */
public class HealthSteps {

    @LocalServerPort
    private int port;

    private HttpResponse<String> response;

    @もし("稼働の状態を問い合わせる")
    public void 稼働の状態を問い合わせる() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/actuator/health"))
                .build();
        try (HttpClient client = HttpClient.newHttpClient()) {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }

    @ならば("稼働中と答える")
    public void 稼働中と答える() {
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"status\":\"UP\"");
    }
}
