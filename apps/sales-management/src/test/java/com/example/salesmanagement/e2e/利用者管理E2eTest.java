package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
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

/** 専務が画面で利用者を登録し、停止する。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 利用者管理E2eTest {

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
    void 利用者を登録して停止する(Function<Playwright, BrowserType> browserType) {
        String loginId = "e2e-" + UUID.randomUUID().toString().substring(0, 8);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800))) {
            専務でログインする(page);
            page.navigate("http://localhost:" + port + "/users");

            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("利用者を登録する")).click();
            入力する(page, "staff", "山田 太郎");
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("このログイン ID は使われています");
            入力する(page, loginId, "山田 太郎");
            assertThat(page.locator("#initial-password")).not().isEmpty();

            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("利用者の一覧へ")).click();
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(loginId)).click();
            ボタン(page, "停止する").click();
            page.getByRole(AriaRole.DIALOG).getByRole(AriaRole.BUTTON,
                    new Locator.GetByRoleOptions().setName("停止する")).click();

            assertThat(page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(loginId)))
                    .containsText("停止");
        }
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 役割に許す操作を変える(Function<Playwright, BrowserType> browserType) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800))) {
            専務でログインする(page);
            page.navigate("http://localhost:" + port + "/permissions");

            Locator 管理者 = page.getByRole(AriaRole.GROUP, new Page.GetByRoleOptions().setName("管理者"));
            assertThat(管理者.getByLabel("利用者の管理")).isDisabled();
            Locator 経理 = page.getByRole(AriaRole.GROUP, new Page.GetByRoleOptions().setName("経理"));
            boolean 変更前 = 経理.getByLabel("売上の参照").isChecked();
            経理.getByLabel("売上の参照").setChecked(!変更前);
            経理.getByRole(AriaRole.BUTTON).click();

            assertThat(page.getByRole(AriaRole.STATUS)).containsText("保存しました");
            assertThat(経理.getByLabel("売上の参照")).isChecked(new LocatorAssertions.IsCheckedOptions().setChecked(!変更前));
        }
    }

    private void 専務でログインする(Page page) {
        page.navigate("http://localhost:" + port + "/login");
        page.getByLabel("ログイン ID").fill("senmu");
        page.getByLabel("パスワード").fill(PASSWORD);
        ボタン(page, "ログイン").click();
        page.waitForURL("**/retail-sales");
    }

    private static void 入力する(Page page, String loginId, String 氏名) {
        page.getByLabel("ログイン ID").fill(loginId);
        page.getByLabel("氏名").fill(氏名);
        page.getByLabel("所属").selectOption("121000");
        page.getByLabel("店舗スタッフ").check();
        ボタン(page, "登録する").click();
    }

    private static Locator ボタン(Page page, String 名前) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true));
    }
}
