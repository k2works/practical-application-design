package com.example.accounting.manual;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.closing.application.締めの申請;
import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.仕訳の訂正;
import com.example.accounting.journal.application.期首残高の指示;
import com.example.accounting.journal.application.期首残高の登録;
import com.example.accounting.journal.application.訂正の指示;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.FilePayload;
import java.nio.charset.StandardCharsets;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** ユーザーマニュアルの画面を撮る。manualScreenshots で実行し、docs/manual/assets に書き出す。 */
@Tag("manual")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 画面の撮影Test {

    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final String 経理の利用者 = "keiri";
    private static final String 責任者の利用者 = "sekinin";
    private static final String 社長の利用者 = "shacho";
    private static final 操作者 経理 = new 操作者(経理の利用者);
    private static final String 四月の締め = "/closing/2027/1";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @Autowired
    private 下書きの保存 保存;

    @Autowired
    private 仕訳の確定 確定;

    @Autowired
    private 仕訳の訂正 訂正;

    @Autowired
    private 期首残高の登録 期首残高;

    @Autowired
    private 締めの申請 申請;

    @DynamicPropertySource
    static void initialPasswords(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords." + 経理の利用者, () -> PASSWORD);
        registry.add("accounting.initial-passwords." + 責任者の利用者, () -> PASSWORD);
    }

    @BeforeEach
    void 用意する() {
        準備.用意する();
        準備.費用の科目を足す();
        仕訳の例.内訳のマスタを用意する(jdbcTemplate);
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ"
                    ("ログインID", "利用者名", "役割", "パスワードハッシュ", "利用者状態", "初回設定済", "作成者", "更新者")
                SELECT 'shacho', '社長', '社長', "パスワードハッシュ", '有効', TRUE, 'system', 'system'
                FROM "利用者マスタ" WHERE "ログインID" = 'keiri'""");
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 画面を撮る() {
        確定仕訳 売上 = 記帳を用意する();
        try (Playwright playwright = Playwright.create(); Browser browser = ブラウザを起動する(playwright)) {
            ログインの前を撮る(browser);
            利用者で開く(browser, 責任者の利用者, this::管理の画面を撮る);
            利用者で開く(browser, 経理の利用者, page -> 仕訳の画面を撮る(page, 売上));
            利用者で開く(browser, 経理の利用者, this::帳簿の画面を撮る);
            締めを撮る(browser);
        }
        // 最後の画面まで撮れたことを確かめる。途中の画面の失敗は、そこで例外になる。
        assertThat(Path.of(System.getProperty("manual.assets"), "08-closing-approve.png")).isNotEmptyFile();
    }

    /** 日付の入力欄の表示順は、ブラウザの言語で決まる。 */
    private static Browser ブラウザを起動する(Playwright playwright) {
        return playwright.chromium().launch(new BrowserType.LaunchOptions().setArgs(List.of("--lang=ja-JP")));
    }

    private 確定仕訳 記帳を用意する() {
        期首残高.登録する(new 期首残高の指示(要求(), new 仕訳明細の集まり(List.of(
                仕訳の例.行(1, 貸借区分.借方, "11410", 1_100_000, "99"),
                仕訳の例.行(2, 貸借区分.貸方, "21510", 1_100_000, "99"))), List.of(), Optional.empty()), 経理);
        確定仕訳 売上 = 記帳する(仕訳の例.税込の売上("2027-04-12", 500_000));
        記帳する(仕訳の例.税込の売上("2027-04-20", 300_000));
        記帳する(仕訳の例.税込の売上("2027-04-30", 50_000).決算整理にする());
        訂正する(記帳する(仕訳の例.税込の売上("2027-04-25", 80_000)));
        保存.保存する(要求(), 仕訳の例.税込の売上("2027-05-10", 200_000), 経理);
        return 売上;
    }

    private static 保存要求ID 要求() {
        return new 保存要求ID(UUID.randomUUID().toString());
    }

    private 確定仕訳 記帳する(仕訳の内容 内容) {
        var 下書き = 保存.保存する(要求(), 内容, 経理).下書き();
        return 確定.確定する(下書き.番号(), 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
    }

    private void 訂正する(確定仕訳 元) {
        訂正.訂正する(new 訂正の指示(元.番号(), new 訂正の日付(LocalDate.of(2027, 4, 28)), new 訂正理由("金額の誤り"),
                new 訂正要求ID(UUID.randomUUID().toString()), Optional.empty()), 経理);
    }

    private void ログインの前を撮る(Browser browser) {
        try (BrowserContext context = 新しい画面(browser); Page page = context.newPage()) {
            撮る(page, "/login", "02-login");
        }
    }

    private BrowserContext 新しい画面(Browser browser) {
        return browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(1280, 800).setLocale("ja-JP").setTimezoneId("Asia/Tokyo")
                .setBaseURL("http://localhost:" + port));
    }

    private void 利用者で開く(Browser browser, String 利用者, Consumer<Page> 操作) {
        try (BrowserContext context = 新しい画面(browser); Page page = context.newPage()) {
            page.navigate("/login");
            page.getByLabel("利用者 ID").fill(利用者);
            page.getByLabel("パスワード").fill(PASSWORD);
            ボタン(page, "ログイン").click();
            page.waitForURL(url -> !url.contains("/login"));
            操作.accept(page);
        }
    }

    private void 管理の画面を撮る(Page page) {
        撮る(page, "/users", "02-users");
        撮る(page, "/audit-logs", "02-audit-logs");
        撮る(page, "/password/change", "02-password-change");
        撮る(page, "/accounts", "03-accounts");
        撮る(page, "/partners", "03-partners");
        撮る(page, "/products", "03-products");
        撮る(page, "/fiscal-periods", "04-fiscal-periods");
        撮る(page, "/opening-balance", "04-opening-balance");
    }

    private void 仕訳の画面を撮る(Page page, 確定仕訳 売上) {
        撮る(page, "/journals?from=2027-04-01&to=2027-05-31", "06-journal-list");
        撮る(page, "/journals/" + 売上.番号().値(), "06-journal-detail");
        撮る(page, "/journals/" + 売上.番号().値() + "/correction", "06-correction");
        page.navigate("/journals/new");
        page.getByLabel("起票日").fill("2027-05-15");
        page.getByLabel("摘要").fill("5 月分の売上");
        行を入れる(page, 1, "借方", "11410", "110000", "99");
        ボタン(page, "行を追加").click();
        行を入れる(page, 2, "貸方", "41110", "100000", "10");
        ボタン(page, "行を追加").click();
        行を入れる(page, 3, "貸方", "21510", "10000", "99");
        撮る(page, "05-journal-entry");
        page.navigate("/imports");
        page.getByLabel("CSV ファイル").setInputFiles(new FilePayload("sales.csv", "text/csv", """
                伝票番号,起票日,貸借,勘定科目コード,金額,税区分コード,取引先コード,製品コード,摘要
                S-1,2027-05-12,借方,11410,110000,99,C-001,,5 月の売上
                S-1,2027-05-12,貸方,41110,100000,10,,P-001,
                S-1,2027-05-12,貸方,21510,10000,99,,,
                """.getBytes(StandardCharsets.UTF_8)));
        ボタン(page, "内容を確かめる").click();
        撮る(page, "05-import-check");
    }

    /** 値は、貸借、科目、金額、税区分の順。 */
    private static void 行を入れる(Page page, int 行, String... 値) {
        page.getByLabel(行 + " 行目の貸借").selectOption(値[0]);
        page.getByLabel(行 + " 行目の勘定科目").selectOption(値[1]);
        page.getByLabel(行 + " 行目の金額").fill(値[2]);
        page.getByLabel(行 + " 行目の税区分").selectOption(値[3]);
    }

    private void 帳簿の画面を撮る(Page page) {
        撮る(page, "/ledger?account=11410&from=2027-04-01&to=2027-04-30", "07-general-ledger");
        撮る(page, "/trial-balance?from=2027-04-01&to=2027-04-30", "07-trial-balance");
        撮る(page, "/financial-statements?to=2027-04-30", "09-balance-sheet");
        撮る(page, "/financial-statements?to=2027-04-30&view=損益計算書", "09-income-statement");
        撮る(page, "/financial-statements?to=2027-05-31&compare=前月", "09-comparison");
    }

    private void 締めを撮る(Browser browser) {
        利用者で開く(browser, 経理の利用者, page -> 撮る(page, 四月の締め, "08-closing-request"));
        申請.申請する(new 会計期間ID(new 決算期(2027), new 月度(1)), true, 経理);
        利用者で開く(browser, 社長の利用者, page -> 撮る(page, 四月の締め, "08-closing-approve"));
    }

    private static void 撮る(Page page, String 住所, String 名前) {
        page.navigate(住所);
        撮る(page, 名前);
    }

    private static void 撮る(Page page, String 名前) {
        page.waitForLoadState();
        page.screenshot(new Page.ScreenshotOptions().setFullPage(true)
                .setPath(Path.of(System.getProperty("manual.assets"), 名前 + ".png")));
    }

    private static Locator ボタン(Page page, String 名前) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true));
    }
}
