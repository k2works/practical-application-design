package com.example.accounting.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Response;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

/** 経理の PC と社長のタブレットの寸法で、ブラウザからシステムを開ける（UI 設計 2 章）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class HealthE2eTest {

    @LocalServerPort
    private int port;

    static Stream<Arguments> 端末() {
        return Stream.of(
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("Chromium", Playwright::chromium), 1280, 800),
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("WebKit", Playwright::webkit), 1024, 768));
    }

    @ParameterizedTest
    @MethodSource("端末")
    void 端末の寸法で稼働の確認を開ける(Function<Playwright, BrowserType> browserType, int width, int height) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(width, height))) {
            Response response = page.navigate("http://localhost:" + port + "/actuator/health");

            assertThat(response.status()).isEqualTo(200);
            assertThat(page.locator("body").textContent()).contains("\"status\":\"UP\"");
        }
    }
}
