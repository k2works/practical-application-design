package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.salesmanagement.security.presentation.利用者の準備;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 初回のログインでは、理由を示されながらパスワードを決めてから業務の画面へ進む。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 初回設定E2eTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 弱いパスワードは理由が示され決め直すと業務を始められる(Function<Playwright, BrowserType> browserType) {
        String loginId = "e2e-" + UUID.randomUUID().toString().substring(0, 8);
        利用者の準備.初回設定前を用意する(jdbc, loginId, "店舗スタッフ");
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            page.navigate("http://localhost:" + port + "/login");
            page.getByLabel("ログイン ID").fill(loginId);
            page.getByLabel("パスワード").fill("x");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン")).click();
            assertThat(page).hasURL(Pattern.compile("/password$"));

            設定する(page, "password1");
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("推測されやすい");

            設定する(page, "shop-counter-2030");
            assertThat(page).hasURL(Pattern.compile("/retail-sales$"));
        }
    }

    private static void 設定する(Page page, String 値) {
        page.getByLabel("新しいパスワード", new Page.GetByLabelOptions().setExact(true)).fill(値);
        page.getByLabel("新しいパスワード（確認）").fill(値);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("設定する")).click();
    }
}
