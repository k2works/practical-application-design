package com.example.accounting.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.accounting.testsupport.記録の初期化;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 責任者が、PC とタブレットの寸法で、会計年度と 12 期間を作れる。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 会計期間E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.sekinin", () -> PASSWORD);
    }

    static Stream<Arguments> 端末() {
        return Stream.of(
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("Chromium", Playwright::chromium), 1280, 800),
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("WebKit", Playwright::webkit), 1024, 768));
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @ParameterizedTest
    @MethodSource("端末")
    void 会計年度を作る(Function<Playwright, BrowserType> browserType, int width, int height) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(width, height))) {
            page.navigate("http://localhost:" + port + "/login");
            page.getByLabel("利用者 ID").fill("sekinin");
            page.getByLabel("パスワード").fill(PASSWORD);
            ボタンを押す(page, "ログイン");
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("会計期間")).click();

            page.getByLabel("開始日").fill("2027-04-02");
            ボタンを押す(page, "作成");
            assertThat(page.getByText("開始日は、月の初日（1 日）にしてください。")).isVisible();

            page.getByLabel("開始日").fill("2027-04-01");
            ボタンを押す(page, "作成");
            assertThat(page.getByRole(AriaRole.STATUS)).hasText("2028 年 3 月期の会計年度と 12 の期間を作成しました。");
            assertThat(page.getByRole(AriaRole.ROW)).hasCount(13);
        }
    }

    private static void ボタンを押す(Page page, String 名前) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true)).click();
    }
}
