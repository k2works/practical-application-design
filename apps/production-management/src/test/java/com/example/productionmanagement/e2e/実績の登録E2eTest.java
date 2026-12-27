package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.確定したロットの用意;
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

/** 現場のタブレットの大きさで、生産指示を開き、3 つの工程の完了を登録する。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 実績の登録E2eTest {

    private static final String 目印 = "E2E-RSLT";
    private static final String ロット = "LT-" + 目印;

    private final LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Tag("US-22-AC2")
    @Test
    void 生産指示から_三つの工程の完了を登録する() {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, 今日);
        List<String> 画面の誤り = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions()
                        .setViewportSize(1280, 800).setDeviceScaleFactor(2))) {
            page.onPageError(画面の誤り::add);
            ログインする(page, ProductionDatabase.業務の利用者);
            リンクを開く(page, "生産指示");
            三つの工程を終える(page);
        }
        Assertions.assertThat(画面の誤り).isEmpty();
        Assertions.assertThat(jdbcTemplate.queryForObject("""
                SELECT "ステータス"::text FROM "作業指示データ" WHERE "作業指示番号" = ?""", String.class, ロット))
                .isEqualTo("仕上完了");
    }

    @Tag("US-20-AC4")
    @Test
    void 共用端末では_ログインすると生産指示が開き_担当者をボタンで選ぶ() {
        String 端末 = "e2e-terminal";
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 端末, 今日);
        jdbcTemplate.update("""
                WITH u AS (
                  INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "共用端末", "仮パスワード",
                                              "作成者", "更新者")
                  SELECT ?, 'プレス加工課の端末', '200', "パスワードハッシュ", TRUE, FALSE, 'test', 'test'
                  FROM "利用者マスタ" WHERE "ログインID" = ? RETURNING "利用者ID")
                INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者") SELECT "利用者ID", '製造課', 'test', 'test' FROM u""",
                端末, ProductionDatabase.業務の利用者);
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions()
                        .setViewportSize(1280, 800).setDeviceScaleFactor(2))) {
            ログインする(page, 端末);
            リンクを開く(page, "LT-" + 端末 + " プレス加工の実績を入力する");
            page.getByLabel("加工数（個）").fill("100");
            page.getByLabel("段取時間（分）").fill("30");
            page.getByLabel("担当 " + 端末).check();
            押せる大きさを確かめる(page);
            画面を残す(page, "process-result-shared");
            ボタンを押す(page, "完了を登録する");
            リンクを開く(page, "次の日");
            リンクを開く(page, "LT-" + 端末 + " 製品部品組付の実績を入力する");
            assertThat(page.getByLabel("担当 " + 端末)).isChecked();
        }
    }

    /** 手袋をした指でも押せるように、操作部品の高さは 48px 以上にする（NFR-U-13）。 */
    private static void 押せる大きさを確かめる(Page page) {
        Locator 部品 = page.locator("main button, main select, main input[type=text], main label.check");
        Assertions.assertThat(部品.all()).isNotEmpty()
                .allSatisfy(一つ -> Assertions.assertThat(一つ.boundingBox().height).isGreaterThanOrEqualTo(48));
    }

    private void 三つの工程を終える(Page page) {
        画面を残す(page, "work-instructions");
        リンクを開く(page, ロット + " プレス加工の実績を入力する");
        入力する(page, "99");
        page.getByLabel("段取時間（分）").fill("30");
        ボタンを押す(page, "完了を登録する");
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("加工数が予定の 100 個より 1 個少なくなっています。不足の理由を選んで登録してください");
        assertThat(page.getByLabel("段取時間（分）")).hasValue("30");
        画面を残す(page, "process-result-error");
        入力する(page, "100");
        ボタンを押す(page, "完了を登録する");
        assertThat(page.getByRole(AriaRole.STATUS)).hasText(ロット + " のプレス加工を、100 個で完了しました。");
        次の工程を終える(page, "製品部品組付");
        次の工程を終える(page, "製品仕上");
        画面を残す(page, "work-instructions-finished");
    }

    private void 次の工程を終える(Page page, String 工程) {
        リンクを開く(page, "次の日");
        リンクを開く(page, ロット + " " + 工程 + "の実績を入力する");
        assertThat(page.getByLabel("段取時間（分）")).hasCount(0);
        入力する(page, "100");
        ボタンを押す(page, "完了を登録する");
        assertThat(page.getByRole(AriaRole.STATUS)).hasText(ロット + " の" + 工程 + "を、100 個で完了しました。");
    }

    private static void 入力する(Page page, String 数) {
        page.getByLabel("加工数（個）").fill(数);
        page.getByLabel("担当者").selectOption("WK-" + 目印);
    }

    private void ログインする(Page page, String 利用者) {
        page.navigate("http://localhost:" + port + "/");
        page.getByLabel("ログイン ID").fill(利用者);
        page.getByLabel("パスワード").fill(ProductionDatabase.ADMIN_PASSWORD);
        ボタンを押す(page, "ログイン");
    }

    private static void リンクを開く(Page page, String 名前) {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(名前).setExact(true)).click();
    }

    private static void ボタンを押す(Page page, String 名前) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true)).click();
    }

    private static void 画面を残す(Page page, String 名前) {
        page.screenshot(new Page.ScreenshotOptions().setFullPage(true)
                .setPath(Path.of("build/reports/e2e", 名前 + ".png")));
    }
}
