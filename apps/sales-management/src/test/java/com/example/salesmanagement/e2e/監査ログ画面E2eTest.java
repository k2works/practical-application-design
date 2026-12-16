package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 専務が、監査ログの画面で条件を絞って記録を見つけ、CSV のリンクを開ける（US-26）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 監査ログ画面E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
    }

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 利用者と操作で絞り込んで記録を見つけ_CSVのリンクを持つ(Function<Playwright, BrowserType> browserType) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            ログインする(page);

            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/audit-logs"));
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("監査ログ"))).isVisible();

            page.getByLabel("操作").selectOption("ログイン成功");
            page.getByLabel("利用者").fill("senmu");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("表示する")).click();

            Locator 表 = page.getByRole(AriaRole.TABLE, new Page.GetByRoleOptions().setName("監査ログ"));
            assertThat(表).containsText("senmu");
            assertThat(表).containsText("ログイン成功");
            assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("この条件を CSV で出力する")))
                    .hasAttribute("href", java.util.regex.Pattern.compile(
                            ".*/api/v1/audit-logs/export\\.csv\\?.*user=senmu.*"));
        }
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 期間が正しくなければ理由を示し_入力した値を残す(Function<Playwright, BrowserType> browserType) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            ログインする(page);

            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/audit-logs"));
            page.getByLabel("開始").fill("2042-07-05");
            page.getByLabel("終了").fill("2042-07-03");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("表示する")).click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("期間の開始は終了以前にしてください");
            assertThat(page.getByLabel("開始")).hasValue("2042-07-05");
        }
    }

    private void ログインする(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
        page.getByLabel("ログイン ID").fill("senmu");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForURL("**/retail-sales");
    }
}
