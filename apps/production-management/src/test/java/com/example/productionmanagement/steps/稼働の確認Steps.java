package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

public class 稼働の確認Steps {

    @LocalServerPort
    private int port;

    private ResponseEntity<String> response;

    @もし("稼働の状態を確かめる")
    public void 稼働の状態を確かめる() {
        response = RestClient.create("http://localhost:" + port)
                .get().uri("/actuator/health").retrieve().toEntity(String.class);
    }

    @ならば("稼働中と返る")
    public void 稼働中と返る() {
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).contains("\"status\":\"UP\"");
    }
}
