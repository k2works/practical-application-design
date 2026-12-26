package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 管理者が登録した利用者が自分のパスワードで使い始め、停止されると次の操作で使えなくなる（US-37）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 利用者の登録E2eTest {

    private static final String 対象 = "e2e-suzuki";
    private static final String 自分で決めた値 = "my-own-long-secret";

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 登録から本人の利用と停止まで() {
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page 管理者 = 画面を開く(browser);
                Page 本人 = 画面を開く(browser)) {
            ログインする(管理者, "admin", ProductionDatabase.ADMIN_PASSWORD);
            String 渡された値 = 登録する(管理者);

            ログインする(本人, 対象, 渡された値);
            assertThat(本人).hasURL(Pattern.compile("/password$"));
            パスワードを決める(本人, 渡された値);
            ログインする(本人, 対象, 自分で決めた値);
            assertThat(見出し(本人)).hasText("ホーム");
            役割で使える画面だけを使える(本人);

            停止する(管理者);
            本人.reload();
            assertThat(本人).hasURL(Pattern.compile("/login$"));
        }
    }

    /** 生産管理課の利用者は、受注を登録できない。メニューに出ず、URL を開いても断られる。 */
    private void 役割で使える画面だけを使える(Page page) {
        Locator メニュー = page.getByRole(AriaRole.NAVIGATION);
        assertThat(メニュー).containsText("生産計画");
        assertThat(メニュー).not().containsText("受注登録");
        assertThat(メニュー).not().containsText("利用者");
        画面を残す(page, "home-planner");
        page.navigate("http://localhost:" + port + "/orders/new");
        assertThat(見出し(page)).hasText("この操作はできません");
        画面を残す(page, "forbidden");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("ホームを開く")).click();
    }

    private static String 登録する(Page page) {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("利用者")).click();
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("利用者を登録する")).click();
        page.getByLabel("氏名").fill("鈴木 花子");
        page.getByLabel("所属").selectOption("生産管理課");
        page.getByLabel("ログイン ID").fill(対象);
        page.getByLabel("生産管理課", new Page.GetByLabelOptions().setExact(true)).check();
        画面を残す(page, "user-new");
        押す(page, "登録");
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("鈴木 花子（e2e-suzuki）を登録しました");
        画面を残す(page, "users");
        return page.locator(".password").textContent();
    }

    private static void 停止する(Page page) {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(対象)).click();
        page.getByText("この利用者を停止する").click();
        画面を残す(page, "user-edit");
        押す(page, "停止する");
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("停止しました");
    }

    private static void パスワードを決める(Page page, String いまの値) {
        page.getByLabel("いまのパスワード").fill(いまの値);
        page.getByLabel("新しいパスワード", new Page.GetByLabelOptions().setExact(true)).fill(自分で決めた値);
        page.getByLabel("新しいパスワード（確認）").fill(自分で決めた値);
        押す(page, "パスワードを設定する");
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("パスワードを設定しました");
    }

    private void ログインする(Page page, String ログインID, String パスワード) {
        page.navigate("http://localhost:" + port + "/login");
        page.getByLabel("ログイン ID").fill(ログインID);
        page.getByLabel("パスワード").fill(パスワード);
        押す(page, "ログイン");
    }

    private static Locator 見出し(Page page) {
        return page.getByRole(AriaRole.HEADING);
    }

    private static void 押す(Page page, String 名前) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true)).click();
    }

    /** 端末ごとに、別のログインを持たせる。 */
    private static Page 画面を開く(Browser browser) {
        return browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 900).setDeviceScaleFactor(2));
    }

    private static void 画面を残す(Page page, String 名前) {
        page.screenshot(new Page.ScreenshotOptions().setFullPage(true)
                .setPath(Path.of("build/reports/e2e", 名前 + ".png")));
    }
}
