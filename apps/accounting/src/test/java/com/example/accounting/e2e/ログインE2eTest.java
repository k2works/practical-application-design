package com.example.accounting.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 経理の PC とタブレットの寸法で、ログインして仕訳入力の画面を開き、ログアウトできる。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class ログインE2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> PASSWORD);
    }

    static Stream<Arguments> 端末() {
        return Stream.of(
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("Chromium", Playwright::chromium), 1280, 800),
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("WebKit", Playwright::webkit), 1024, 768));
    }

    @ParameterizedTest
    @MethodSource("端末")
    void ログインが切れた後に操作すると_理由を見てログインし直せる(
            Function<Playwright, BrowserType> browserType, int width, int height) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(width, height))) {
            page.navigate("http://localhost:" + port + "/login");
            page.context().clearCookies();
            ログインする(page);

            assertThat(page).hasURL(Pattern.compile("/login\\?expired$"));
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("もう一度ログインしてください");
            ログインする(page);
            assertThat(page).hasURL(Pattern.compile("/journals/new"));
        }
    }

    private static void ログインする(Page page) {
        page.getByLabel("利用者 ID").fill("keiri");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン")).click();
    }

    @ParameterizedTest
    @MethodSource("端末")
    void ログインしてログアウトする(Function<Playwright, BrowserType> browserType, int width, int height) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(width, height))) {
            page.navigate("http://localhost:" + port + "/journals/new");
            assertThat(page).hasURL(Pattern.compile("/login$"));

            ログインする(page);

            assertThat(page).hasURL(Pattern.compile("/journals/new"));
            assertThat(page.getByRole(AriaRole.HEADING)).hasText("仕訳入力");

            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログアウト")).click();

            assertThat(page).hasURL(Pattern.compile("/login\\?logout$"));
            page.navigate("http://localhost:" + port + "/journals/new");
            assertThat(page).hasURL(Pattern.compile("/login$"));
        }
    }
}
