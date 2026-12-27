package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.顧客の用意;
import com.microsoft.playwright.Browser;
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

/** 事務の PC で、ホームから月次依頼を受注として登録する。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 受注の登録E2eTest {

    private static final LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Tag("US-22-AC1")
    @Test
    void 顧客を選び_誤りを直して受注を登録する() {
        顧客と製品を用意する();
        List<String> 画面の誤り = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 900))) {
            page.onPageError(画面の誤り::add);
            ログインする(page);

            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("受注登録")).click();
            page.getByLabel("顧客").selectOption("E2E-CUS");
            ボタンを押す(page, "次へ");
            assertThat(page.getByRole(AriaRole.MAIN)).containsText("卸売企業の倉庫");

            過去の納品指定日を直して登録する(page);
            行を足し_重複を確かめて登録する(page);
        }
        Assertions.assertThat(画面の誤り).isEmpty();
    }

    private static void 過去の納品指定日を直して登録する(Page page) {
        page.getByLabel("製品").selectOption("E2E-ITEM");
        page.getByLabel("数量").fill("100");
        page.getByLabel("納品指定日").fill(今日.minusDays(1).toString());
        ボタンを押す(page, "登録");
        assertThat(page.getByRole(AriaRole.ALERT)).hasText("1 行目：納品指定日には、今日以降の日付を入力してください");
        assertThat(page.getByLabel("製品")).hasValue("E2E-ITEM");
        assertThat(page.getByLabel("数量")).hasValue("100");
        画面を残す(page, "order-error");

        page.getByLabel("納品指定日").fill(今日.toString());
        ボタンを押す(page, "登録");
        assertThat(page.getByRole(AriaRole.STATUS)).containsText(Pattern.compile("SO-\\d{6}-\\d{4} を登録しました"));
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("100 個");
        画面を残す(page, "order");
    }

    private static void 行を足し_重複を確かめて登録する(Page page) {
        page.getByLabel("顧客").selectOption("E2E-CUS");
        ボタンを押す(page, "次へ");
        一行を入力する(page, 1, "E2E-ITEM", "30");
        ボタンを押す(page, "明細の行を足す");
        一行を入力する(page, 2, "E2E-ITEM2", "50");
        ボタンを押す(page, "登録");
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("すでにあります");
        画面を残す(page, "order-duplicate");

        ボタンを押す(page, "重複を承知で登録する");
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("30 個");
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("50 個");
        画面を残す(page, "order-lines");
    }

    private static void 一行を入力する(Page page, int 行, String 製品, String 数量) {
        page.getByLabel(行 + " 行目の製品").selectOption(製品);
        page.getByLabel(行 + " 行目の数量").fill(数量);
        page.getByLabel(行 + " 行目の納品指定日").fill(今日.toString());
    }

    private void 顧客と製品を用意する() {
        顧客の用意.月次依頼の顧客(jdbcTemplate, "E2E-CUS", "卸売企業", "卸売企業の倉庫");
        jdbcTemplate.update("""
                INSERT INTO "品目マスタ" ("品目コード", "品名", "品目区分", "製品区分", "材質", "単位コード", "作成者", "更新者")
                VALUES ('E2E-ITEM', 'ブラケット B', '製品', 'プレス加工製品', 'アルミ', 'PCS', 'test', 'test'),
                       ('E2E-ITEM2', 'ブラケット C', '製品', 'プレス加工製品', 'アルミ', 'PCS', 'test', 'test')""");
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
