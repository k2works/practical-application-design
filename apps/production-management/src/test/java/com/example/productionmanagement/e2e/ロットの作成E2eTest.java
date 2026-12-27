package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.受注の用意;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 事務の PC で、ホームから不足数を見て、ロットを作る。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ロットの作成E2eTest {

    private static final String 納期 = LocalDate.now(ZoneId.of("Asia/Tokyo")).plusWeeks(8).toString();

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 不足している受注明細から_ロットを作る() {
        String 製品 = "E2E-LOT";
        受注の用意.製品と受注(jdbcTemplate, 製品, "ブラケット E", 納期);
        List<String> 画面の誤り = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 900))) {
            page.onPageError(画面の誤り::add);
            ログインする(page);
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("受注残・不足数")).click();
            Locator 不足の行 = page.getByRole(AriaRole.TABLE, new Page.GetByRoleOptions().setName("製品ごとの不足数"))
                    .getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(製品));
            assertThat(不足の行.getByRole(AriaRole.CELL)).hasText(
                    new String[] {製品 + " ブラケット E", "100", "0", "0", "100", 納期, "開く"});
            画面を残す(page, "order-balance");

            ボタンを押す(page, "SO-E2E-LOT の 1 行目からロットを作る");

            assertThat(page.getByRole(AriaRole.STATUS)).containsText(Pattern.compile("LT-\\d{8}-\\d{3,} を作りました"));
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("1. プレス加工、2. 製品部品組付、3. 製品仕上");
            assertThat(不足の行.getByRole(AriaRole.CELL)).hasText(
                    new String[] {製品 + " ブラケット E", "100", "0", "100", "0", 納期, "開く"});
            画面を残す(page, "production-lot");
        }
        Assertions.assertThat(画面の誤り).isEmpty();
    }

    private void ログインする(Page page) {
        page.navigate("http://localhost:" + port + "/");
        page.getByLabel("ログイン ID").fill(ProductionDatabase.業務の利用者);
        page.getByLabel("パスワード").fill(ProductionDatabase.ADMIN_PASSWORD);
        ボタンを押す(page, "ログイン");
    }

    private static void ボタンを押す(Page page, String 名前) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true)).click();
    }

    private static void 画面を残す(Page page, String 名前) {
        page.screenshot(new Page.ScreenshotOptions().setPath(Path.of("build/reports/e2e", 名前 + ".png")));
    }
}
