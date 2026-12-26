package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.顧客の用意;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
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

    private static final String 納期 = "2027-02-26";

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
        String 製品 = 製品と受注を用意する();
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
                    new String[] {製品 + " ブラケット E", "100", "0", "100", 納期});
            画面を残す(page, "order-balance");

            ボタンを押す(page, "SO-E2E-LOT の 1 行目からロットを作る");

            assertThat(page.getByRole(AriaRole.STATUS)).containsText(Pattern.compile("LT-\\d{8}-\\d{3,} を作りました"));
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("1. プレス加工、2. 製品部品組付、3. 製品仕上");
            assertThat(不足の行.getByRole(AriaRole.CELL)).hasText(
                    new String[] {製品 + " ブラケット E", "100", "100", "0", 納期});
            画面を残す(page, "production-lot");
        }
        Assertions.assertThat(画面の誤り).isEmpty();
    }

    private String 製品と受注を用意する() {
        String 製品 = "E2E-LOT";
        顧客の用意.月次依頼の顧客(jdbcTemplate, "E2E-LOT", "卸売企業", "卸売企業の倉庫");
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES (?, 'ブラケット E', '製品', 'プレス加工製品', 'アルミ', 'PCS', 'test', 'test')""", 製品);
        jdbcTemplate.update("""
                INSERT INTO "工程表" ("品目コード", "工順", "工程コード", "作成者", "更新者")
                VALUES (?, 1, 'PRESS', 'test', 'test'), (?, 2, 'ASM', 'test', 'test'),
                       (?, 3, 'FINISH', 'test', 'test')""",
                製品, 製品, 製品);
        jdbcTemplate.update("""
                INSERT INTO "受注データ" ("受注番号", "取引先コード", "受注日", "発注方式", "作成者", "更新者")
                VALUES ('SO-E2E-LOT', 'E2E-LOT', '2027-01-04', '月次依頼', 'test', 'test')""");
        jdbcTemplate.update("""
                INSERT INTO "受注明細データ" ("受注番号", "受注行番号", "取引先コード", "品目コード", "受注数量", "納期",
                                              "納品先番号", "作成者", "更新者")
                VALUES ('SO-E2E-LOT', 1, 'E2E-LOT', ?, 100, CAST(? AS DATE), 1, 'test', 'test')""", 製品, 納期);
        return 製品;
    }

    private void ログインする(Page page) {
        page.navigate("http://localhost:" + port + "/");
        page.getByLabel("ログイン ID").fill("admin");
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
