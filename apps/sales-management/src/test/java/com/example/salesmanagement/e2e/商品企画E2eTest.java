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

/** 専務が、タブレットの幅で、企画を起こし、試作と店舗の評価を残し、理由を付けて採用する。誤りはメッセージで返る（US-27）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 商品企画E2eTest {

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
    void 企画を起こし_試作と店舗の評価を残し_理由を付けて採用する(Function<Playwright, BrowserType> browserType) {
        String 名称 = "E2E 企画 " + UUID.randomUUID().toString().substring(0, 6);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(768, 1024))) {
            page.setDefaultTimeout(5_000);
            ログインする(page);
            メニューを開く(page, "商品企画");

            page.getByLabel("名称").fill(名称);
            page.getByLabel("狙い").fill("在庫の冷凍肉を使い切る");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("企画を起こす")).click();
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("企画の詳細"))).isVisible();
            assertThat(page.locator("table").first()).containsText("企画中");

            試作を記録する(page, 名称);
            メニューを開く(page, "商品企画");
            page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName(名称))
                    .getByRole(AriaRole.LINK).first().click();
            店舗の評価を残して採用する(page);
            商品として登録する(page);
            販売反応で判断を残す(page, 名称);
        }
    }

    private void 試作を記録する(Page page, String 名称) {
        メニューを開く(page, "試作の記録");
        Locator 試作の枠 = page.locator("fieldset", new Page.LocatorOptions().setHasText(名称));
        試作の枠.getByLabel("原価の見込み").fill("abc");
        試作の枠.getByLabel("試作のメモ").fill("焼き色はよい");
        試作の枠.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("記録する")).click();
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("原価の見込みは、数字で入れてください");
        試作の枠.getByLabel("原価の見込み").fill("320");
        試作の枠.getByLabel("試作のメモ").fill("焼き色はよい");
        試作の枠.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("記録する")).click();
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("試作を記録しました");
    }

    private void 店舗の評価を残して採用する(Page page) {
        page.locator("fieldset", new Page.LocatorOptions().setHasText("店舗の評価を残す"))
                .getByLabel("評価のメモ").fill("常連に評判がよい");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("評価を残す")).click();
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("店舗の評価を記録しました");

        page.locator("fieldset", new Page.LocatorOptions().setHasText("採用する"))
                .getByLabel("理由").fill("原価が収まる");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("採用する")).click();
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("採用しました");
        assertThat(page.locator("table").first()).containsText("原価が収まる");
    }

    private void 商品として登録する(Page page) {
        Locator 登録の枠 = page.locator("fieldset", new Page.LocatorOptions().setHasText("商品として登録する"));
        登録の枠.getByLabel("店頭の単価").fill("abc");
        登録の枠.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("商品として登録する")).click();
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("単価は 1 円以上の整数で入力してください");
        page.locator("fieldset", new Page.LocatorOptions().setHasText("商品として登録する"))
                .getByLabel("店頭の単価").fill("1000");
        page.locator("fieldset", new Page.LocatorOptions().setHasText("商品として登録する"))
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("商品として登録する")).click();
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("商品として登録しました");
        assertThat(page.locator("table").first()).containsText("商品登録済");
        assertThat(page.locator("table").first()).containsText("商品コード");
    }

    private void 販売反応で判断を残す(Page page, String 名称) {
        メニューを開く(page, "販売反応");
        page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName(名称)).getByRole(AriaRole.LINK).first().click();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("販売反応の詳細"))).isVisible();
        assertThat(page.getByText("まだ売れていません")).isVisible();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("提案への反応（0 件）"))).isVisible();

        page.getByLabel("理由").fill(" ");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("判断を記録する")).click();
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("理由を入力してください");
        page.getByLabel("判断").selectOption("改良");
        page.getByLabel("理由").fill("まだ売れていないので、改良して出し直す");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("判断を記録する")).click();
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("判断を記録しました");
        assertThat(page.locator("#decisions")).containsText("まだ売れていないので、改良して出し直す");
    }

    private void メニューを開く(Page page, String 名前) {
        page.getByRole(AriaRole.NAVIGATION).getByRole(AriaRole.LINK,
                new Locator.GetByRoleOptions().setName(名前).setExact(true)).click();
    }

    private void ログインする(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
        page.getByLabel("ログイン ID").fill("senmu");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForURL("**/retail-sales");
    }
}
