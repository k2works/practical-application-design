package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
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

/** 役割ごとのメニューで画面を行き来でき、使えない画面は直接開いても拒否される。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class メニューE2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
    }

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 店舗スタッフはタブで店頭の画面を行き来し利用者管理は拒否される(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, "staff", page -> {
            行き来する(page, List.of("顧客", "提案", "取消", "販売"));
            assertThat(リンク(page, "利用者・権限")).hasCount(0);

            Response 応答 = page.navigate(url("/users"));

            Assertions.assertThat(応答.status()).isEqualTo(403);
            assertThat(page.getByRole(AriaRole.HEADING)).hasText("この画面は使えません");
        });
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 専務はすべての画面へ行ける(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, "senmu", page -> 行き来する(page,
                List.of("商品", "ギフトセット", "入荷", "引当・出庫", "補充入庫", "棚卸", "在庫照会", "期限の通知", "期限の閾値", "商品企画",
                        "試作の記録", "販売反応", "売上",
                        "利用者・権限", "監査ログ", "顧客", "販売")));
    }

    private void 行き来する(Page page, List<String> 名前一覧) {
        名前一覧.forEach(名前 -> {
            リンク(page, 名前).click();
            assertThat(リンク(page, 名前)).hasAttribute("aria-current", "page");
        });
    }

    private static Locator リンク(Page page, String 名前) {
        return page.getByRole(AriaRole.NAVIGATION)
                .getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName(名前).setExact(true));
    }

    private String url(String パス) {
        return "http://localhost:" + port + パス;
    }

    private void 操作する(Function<Playwright, BrowserType> browserType, String loginId,
            java.util.function.Consumer<Page> 操作) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            page.navigate(url("/login"));
            page.getByLabel("ログイン ID").fill(loginId);
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン")).click();
            page.waitForURL("**/retail-sales");
            操作.accept(page);
        }
    }
}
