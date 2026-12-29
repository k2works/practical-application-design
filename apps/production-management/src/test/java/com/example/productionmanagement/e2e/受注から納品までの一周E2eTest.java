package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.設備の用意;
import com.example.productionmanagement.database.顧客の用意;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 製品の登録から納品までを、画面だけで一周する。細かな分岐は、画面ごとのテストで確かめる。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 受注から納品までの一周E2eTest {

    private static final String 目印 = "E2E-ROUND";
    private static final String 製品名 = "ブラケット R";

    private final LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));
    private final LocalDate 月曜 = 今日.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    /** 予定日（月曜から 3 日）が、どの曜日に動かしても出荷の期限を超えない納期にする。 */
    private final LocalDate 納期 = 月曜.plusDays(11);

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    /** 顧客、設備、担当者を登録する画面は後の Bolt で作るので、DB に用意する。 */
    @BeforeEach
    void まだ画面のないマスタを用意する() {
        顧客の用意.月次依頼の顧客(jdbcTemplate, 目印, "一周の顧客", "一周の倉庫");
        設備の用意.工程ごとの設備(jdbcTemplate, 目印);
        jdbcTemplate.update("""
                INSERT INTO "担当者マスタ" ("担当者コード", "担当者名", "部門コード", "作成者", "更新者")
                VALUES (?, '一周の担当', '200', 'test', 'test')""", "WK-" + 目印);
    }

    @Test
    void 月次依頼の製品を_受注から納品まで一周する() {
        List<String> 画面の誤り = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions()
                        .setViewportSize(1280, 800).setDeviceScaleFactor(2))) {
            page.onPageError(画面の誤り::add);
            ログインする(page);
            String 受注番号 = 受注する(page, 製品を登録する(page));
            String ロット = 計画を確定する(page, 受注番号);
            三つの工程を終える(page, ロット);
            検査する(page, ロット);
            在庫を確かめる(page, "100\\s*100\\s*0");
            納品する(page, 出荷を指示する(page, 受注番号));
            在庫を確かめる(page, "0\\s*0\\s*0");
            メニューを開く(page, "受注残・不足数");
            assertThat(page.getByRole(AriaRole.MAIN)).not().containsText(受注番号);
        }
        Assertions.assertThat(画面の誤り).isEmpty();
    }

    private String 製品を登録する(Page page) {
        メニューを開く(page, "製品");
        リンクを開く(page, "製品を登録する");
        page.getByLabel("製品名").fill(製品名);
        page.getByLabel("製品区分").selectOption("プレス加工製品");
        page.getByLabel("材質").fill("アルミ");
        ボタンを押す(page, "登録");
        return 知らせから探す(page, "(PROD-\\d{4}) を登録しました");
    }

    private String 受注する(Page page, String 製品) {
        メニューを開く(page, "受注登録");
        page.getByLabel("顧客").selectOption(目印);
        ボタンを押す(page, "次へ");
        page.getByLabel("製品").selectOption(製品);
        page.getByLabel("数量").fill("100");
        page.getByLabel("納品指定日").fill(納期.toString());
        ボタンを押す(page, "登録");
        return 知らせから探す(page, "(SO-\\d{6}-\\d{4}) を登録しました");
    }

    private String 計画を確定する(Page page, String 受注番号) {
        メニューを開く(page, "受注残・不足数");
        ボタンを押す(page, 受注番号 + " の 1 行目からロットを作る");
        String ロット = 知らせから探す(page, "(LT-\\d{8}-\\d{3,}) を作りました");
        メニューを開く(page, "生産計画");
        予定を入れる(page, ロット + " プレス加工", 0, "PRESS");
        予定を入れる(page, ロット + " 製品部品組付", 1, "ASM");
        予定を入れる(page, ロット + " 製品仕上", 2, "FINISH");
        ボタンを押す(page, ロット + " の予定を保存する");
        ボタンを押す(page, "この週の計画を確定する");
        知らせから探す(page, "(第 \\d+ 版)を確定しました");
        return ロット;
    }

    private void 予定を入れる(Page page, String 工程, int 月曜からの日数, String 設備) {
        page.getByLabel(工程 + "の予定日").fill(月曜.plusDays(月曜からの日数).toString());
        page.getByLabel(工程 + "の設備").selectOption(目印 + "-" + 設備);
    }

    private void 三つの工程を終える(Page page, String ロット) {
        page.navigate(先頭のページ() + "work-instructions/" + 月曜);
        リンクを開く(page, ロット + " プレス加工の実績を入力する");
        page.getByLabel("段取時間（分）").fill("30");
        完了を登録する(page, "プレス加工");
        for (String 工程 : List.of("製品部品組付", "製品仕上")) {
            リンクを開く(page, "次の日");
            リンクを開く(page, ロット + " " + 工程 + "の実績を入力する");
            完了を登録する(page, 工程);
        }
    }

    private static void 完了を登録する(Page page, String 工程) {
        page.getByLabel("加工数（個）").fill("100");
        page.getByLabel("担当者").selectOption("WK-" + 目印);
        ボタンを押す(page, "完了を登録する");
        知らせから探す(page, "(" + 工程 + ")を、100 個で完了しました");
    }

    private void 検査する(Page page, String ロット) {
        メニューを開く(page, "検査");
        リンクを開く(page, ロット + " の検査を入力する");
        page.getByLabel("合格数（個）", new Page.GetByLabelOptions().setExact(true)).fill("100");
        page.getByLabel("検査者").selectOption("WK-" + 目印);
        ボタンを押す(page, "検査を登録する");
        知らせから探す(page, "合格した (100) 個を製品在庫に計上しました");
    }

    private String 出荷を指示する(Page page, String 受注番号) {
        メニューを開く(page, "出荷指示");
        画面を残す(page, "shipping-instructions");
        リンクを開く(page, 受注番号 + " の 1 行目の出荷を指示する");
        assertThat(page.getByLabel("出荷日")).hasValue(納期.toString());
        page.getByLabel("出荷日").fill(納期.plusDays(1).toString());
        ボタンを押す(page, "出荷を指示する");
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("納期 " + 納期 + " を過ぎます");
        assertThat(page.getByLabel("納期に遅れることを承知して指示する")).not().isChecked();
        画面を残す(page, "shipping-instruction-late");
        page.getByLabel("出荷日").fill(今日.toString());
        ボタンを押す(page, "出荷を指示する");
        return 知らせから探す(page, "出荷番号は (SH-\\d{6}-\\d{4})");
    }

    private void 納品する(Page page, String 出荷番号) {
        メニューを開く(page, "納品実績");
        画面を残す(page, "deliveries");
        リンクを開く(page, 出荷番号 + " の納品を登録する");
        page.getByLabel("納品日").fill(今日.minusDays(1).toString());
        ボタンを押す(page, "納品を登録する");
        assertThat(page.getByRole(AriaRole.ALERT)).hasText("納品日には、出荷日以後の日付を入力してください");
        page.getByLabel("納品日").fill(今日.toString());
        ボタンを押す(page, "納品を登録する");
        知らせから探す(page, "製品在庫から (100) 個を出荷しました");
        画面を残す(page, "delivery");
    }

    private void 在庫を確かめる(Page page, String 数の並び) {
        メニューを開く(page, "製品在庫");
        assertThat(page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(製品名)))
                .hasText(Pattern.compile(製品名 + "\\s*" + 数の並び + "\\s*" + 今日));
    }

    private static String 知らせから探す(Page page, String 形) {
        Locator 知らせ = page.getByRole(AriaRole.STATUS);
        assertThat(知らせ).containsText(Pattern.compile(形));
        Matcher 一致 = Pattern.compile(形).matcher(知らせ.textContent());
        Assertions.assertThat(一致.find()).isTrue();
        return 一致.group(1);
    }

    private void ログインする(Page page) {
        page.navigate(先頭のページ());
        page.getByLabel("ログイン ID").fill(ProductionDatabase.業務の利用者);
        page.getByLabel("パスワード").fill(ProductionDatabase.ADMIN_PASSWORD);
        ボタンを押す(page, "ログイン");
    }

    private void メニューを開く(Page page, String 名前) {
        page.navigate(先頭のページ());
        リンクを開く(page, 名前);
    }

    private String 先頭のページ() {
        return "http://localhost:" + port + "/";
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
