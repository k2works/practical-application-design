package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 専務が商品の画面で、新しい適用日の単価を追加する。重なる単価は理由が出る。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 価格E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private Clock 時計;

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
    void 単価を追加すると前の単価が前日で終わり重なる単価は断られる(Function<Playwright, BrowserType> browserType) {
        LocalDate 追加の開始日 = LocalDate.now(時計).plusDays(30);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800))) {
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
            page.getByLabel("ログイン ID").fill("senmu");
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
            page.waitForURL("**/retail-sales");
            String 商品コード = 商品を登録する(page);
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/products/" + 商品コード));

            単価を追加する(page, "1300", 追加の開始日);
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("単価を追加しました");
            assertThat(page.getByRole(AriaRole.TABLE)).containsText("1300");
            assertThat(page.getByRole(AriaRole.TABLE)).containsText(追加の開始日.minusDays(1).toString());

            単価を追加する(page, "1100", LocalDate.now(時計).plusDays(15));
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("重なり");
        }
    }

    private String 商品を登録する(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/products/new"));
        page.getByLabel("商品名", new Page.GetByLabelOptions().setExact(true)).fill("価格の E2E-" + UUID.randomUUID());
        page.getByLabel("商品名の読み").fill("よみ");
        page.getByLabel("直営小売の単価").fill("1200");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("登録する")).click();
        String 表示 = page.getByRole(AriaRole.STATUS).innerText();
        return 表示.substring(表示.indexOf("PD"));
    }

    private static void 単価を追加する(Page page, String 単価, LocalDate 開始日) {
        page.getByLabel("単価（", new Page.GetByLabelOptions().setExact(false)).fill(単価);
        page.getByLabel("適用開始日").fill(開始日.toString());
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("単価を追加")).click();
    }
}
