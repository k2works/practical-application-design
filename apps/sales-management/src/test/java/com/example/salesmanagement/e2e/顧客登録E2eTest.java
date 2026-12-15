package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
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

/** 店舗スタッフが氏名と電話番号だけで顧客を登録し、同じ電話番号なら候補が示される（US-07）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 顧客登録E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 登録し同じ電話番号なら候補が示され会員番号で続けられる(Function<Playwright, BrowserType> browserType) {
        String 電話 = "090" + String.format("%08d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);
        String 氏名 = "E2E 顧客 " + UUID.randomUUID().toString().substring(0, 6);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
            page.getByLabel("ログイン ID").fill("staff");
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
            page.waitForURL("**/retail-sales");

            登録する(page, 氏名, 電話, "");
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("登録しました");
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("CST");

            登録する(page, "別の人 " + 氏名, 電話, "");
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("同一人物");
            assertThat(page.getByRole(AriaRole.TABLE)).containsText(氏名);
            assertThat(page.getByRole(AriaRole.TABLE)).containsText(電話.substring(電話.length() - 4));

            page.getByLabel("会員番号").fill("M-" + UUID.randomUUID().toString().substring(0, 8));
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("登録する")).click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("登録しました");
        }
    }

    private void 登録する(Page page, String 氏名, String 電話, String 会員) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/customers/new"));
        page.getByLabel("氏名").fill(氏名);
        page.getByLabel("電話番号").fill(電話);
        page.getByLabel("会員番号").fill(会員);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("登録する")).click();
    }
}
