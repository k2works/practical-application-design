package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 事務の PC で、ホームから製品を登録し、一覧で確かめる。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 製品の登録E2eTest {

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 誤りを直して製品を登録する() {
        List<String> 画面の誤り = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800))) {
            page.onPageError(画面の誤り::add);
            ログインする(page);

            リンクを押す(page, "製品");
            リンクを押す(page, "製品を登録する");
            page.getByLabel("製品名").fill("　");
            page.getByLabel("製品区分").selectOption("プレス加工製品");
            page.getByLabel("材質").fill("アルミ");
            登録する(page);

            assertThat(page.getByRole(AriaRole.ALERT)).hasText("製品名を入力してください");
            assertThat(page.getByLabel("材質")).hasValue("アルミ");
            画面を残す(page, "product-error");

            page.getByLabel("製品名").fill("ブラケット A");
            登録する(page);

            assertThat(page.getByRole(AriaRole.STATUS)).hasText(Pattern.compile("^PROD-\\d{4} を登録しました。$"));
            assertThat(page.getByRole(AriaRole.TABLE)).containsText("ブラケット A");
            画面を残す(page, "products");
        }
        Assertions.assertThat(画面の誤り).isEmpty();
    }

    private void ログインする(Page page) {
        page.navigate("http://localhost:" + port + "/");
        page.getByLabel("ログイン ID").fill(ProductionDatabase.業務の利用者);
        page.getByLabel("パスワード").fill(ProductionDatabase.ADMIN_PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン")).click();
    }

    private static void 登録する(Page page) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("登録")).click();
    }

    private static void リンクを押す(Page page, String 名前) {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(名前).setExact(true)).click();
    }

    private static void 画面を残す(Page page, String 名前) {
        page.screenshot(new Page.ScreenshotOptions().setPath(Path.of("build/reports/e2e", 名前 + ".png")));
    }
}
