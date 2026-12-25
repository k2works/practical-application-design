package com.example.accounting.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.ServletContext;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

/** dev を使わない既定の設定で、セッションが守られている（NFR-S-05）。DB だけをメモリ上の H2 に替える。 */
@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {
            "spring.datasource.url=jdbc:h2:mem:session;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
            "spring.datasource.username=sa",
            "spring.flyway.enabled=true",
            "spring.flyway.locations=classpath:db/migration,classpath:db/vendor/h2"
        })
class セッションの設定Test {

    @LocalServerPort
    private int port;

    @Autowired
    private ServletContext servletContext;

    @Test
    void CookieはHTTPSだけで送りスクリプトから読ませない() throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> response = client.send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/login")).build(),
                    HttpResponse.BodyHandlers.ofString());

            assertThat(response.headers().firstValue("Set-Cookie").orElse(""))
                    .contains("JSESSIONID=", "HttpOnly", "SameSite=Lax", "Secure");
        }
    }

    @Test
    void 無操作30分で切れる() {
        assertThat(servletContext.getSessionTimeout()).isEqualTo(30);
    }
}
