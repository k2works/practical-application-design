package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.RequestOptions;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * 利用者 1 人の PC。ブラウザで画面を操作し、同じログインのまま API も呼ぶ。
 *
 * <p>画面と API の形はここだけに置く。まだ無いものの形は仮で、作る Bolt で確定する。
 */
final class 経理の端末 implements AutoCloseable {

    /** 島が描画されるまで待つ長さ。無い画面を長く待たない。 */
    private static final double 待つ時間 = 5_000;

    private final String baseUrl;
    private final Playwright playwright = Playwright.create();
    private final Browser browser;
    private final Page page;

    経理の端末(int port) {
        this.baseUrl = "http://localhost:" + port;
        this.browser = playwright.chromium().launch();
        this.page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800));
        page.setDefaultTimeout(待つ時間);
    }

    void ログインする(String ログインID, String パスワード) {
        画面を開く("/login");
        page.getByLabel("利用者 ID").fill(ログインID);
        page.getByLabel("パスワード").fill(パスワード);
        ボタン("ログイン").click();
        assertThat(今の画面()).as("ログインに成功した後の画面").isEqualTo("/journals/new");
    }

    void 勘定科目を登録する(見本の科目 科目) {
        画面を開く("/accounts");
        page.getByLabel("コード").fill(科目.コード());
        page.getByLabel("名称").fill(科目.名称());
        page.getByLabel("区分", 完全に一致()).selectOption(科目.区分());
        ボタン("登録").click();
        表に出るのを待つ(科目.コード(), 科目.名称());
    }

    void 取引先が必須の勘定科目を登録する(見本の科目 科目) {
        画面を開く("/accounts");
        page.getByLabel("コード").fill(科目.コード());
        page.getByLabel("名称").fill(科目.名称());
        page.getByLabel("区分", 完全に一致()).selectOption(科目.区分());
        page.getByLabel("取引先が必須").check();
        ボタン("登録").click();
        表に出るのを待つ(科目.コード(), 科目.名称());
    }

    void 製品を登録する(String コード, String 名称, String 系列名) {
        画面を開く("/products");
        page.getByLabel("コード").fill(コード);
        page.getByLabel("名称", 完全に一致()).fill(名称);
        page.getByLabel("新しい系列名").fill(系列名);
        ボタン("登録").click();
        表に出るのを待つ(コード, 名称);
    }

    void 取引先を登録する(String コード, String 名称, String 区分) {
        画面を開く("/partners");
        page.getByLabel("コード").fill(コード);
        page.getByLabel("名称").fill(名称);
        page.getByLabel("区分", 完全に一致()).selectOption(区分);
        ボタン("登録").click();
        表に出るのを待つ(コード, 名称);
    }

    /** クリックの直後は前の画面のことがあるので、表示されるまで待つ。 */
    private void 表に出るのを待つ(String... 文) {
        for (String 一つ : 文) {
            PlaywrightAssertions.assertThat(page.getByRole(AriaRole.TABLE)).containsText(一つ);
        }
    }

    /** 保存できなかった理由。 */
    String 保存できない理由() {
        return page.getByRole(AriaRole.ALERT).innerText().strip();
    }

    String 入力されている摘要() {
        return page.getByLabel("摘要").inputValue();
    }

    void 会計年度を作る(LocalDate 開始日) {
        画面を開く("/fiscal-periods");
        page.getByLabel("開始日").fill(開始日.toString());
        ボタン("作成").click();
        表に出るのを待つ("記帳可");
    }

    void 下書きを保存する(仕訳の入力 仕訳) {
        仕訳を入力する(仕訳);
        ボタン("保存（下書き）").click();
    }

    /** 次の操作で画面を移る前に、保存の応答を待つ。 */
    void 下書きの保存を待つ() {
        page.getByText("下書きを保存しました。").waitFor();
    }

    void 一覧の下書きをすべて選んでまとめて確定する() {
        画面を開く("/journals");
        page.getByRole(AriaRole.CHECKBOX).all().forEach(Locator::check);
        ボタン("まとめて確定").click();
        ボタン("確定を実行する").click();
    }

    String 本文() {
        return page.getByRole(AriaRole.MAIN).innerText();
    }

    /** 画面から確定して、表示された仕訳番号を返す。 */
    String 確定する(仕訳の入力 仕訳) {
        仕訳を入力する(仕訳);
        ボタン("保存して確定").click();
        return page.getByLabel("仕訳番号").innerText().strip();
    }

    /** 区分を「決算整理」にして確定する。 */
    String 決算整理を確定する(仕訳の入力 仕訳) {
        仕訳を入力する(仕訳);
        page.getByLabel("区分", 完全に一致()).selectOption("決算整理");
        ボタン("保存して確定").click();
        return page.getByLabel("仕訳番号").innerText().strip();
    }

    /** 期首残高の画面で、借方と貸方に同じ金額を入れて確定する。 */
    void 期首残高を確定する(String 借方の科目, int 金額, String 貸方の科目) {
        画面を開く("/opening-balance");
        page.getByLabel(借方の科目 + " の借方").fill(String.valueOf(金額));
        page.getByLabel(貸方の科目 + " の貸方").fill(String.valueOf(金額));
        期首残高を送る("期首残高を確定する");
    }

    void 締めを申請する(int 決算期, int 月度) {
        画面を開く("/closing/" + 決算期 + "/" + 月度);
        page.onceDialog(Dialog::accept);
        ボタン("締めを申請する").click();
        ボタン("申請を取り下げる").waitFor();
    }

    String 差額() {
        return page.getByLabel("差額").innerText().strip();
    }

    /** 保存した下書きの「確定する」が押せないことを確かめ、ボタンに結び付いた理由を返す。 */
    String 確定できない理由() {
        Locator 確定 = ボタン("確定する");
        assertThat(確定.isDisabled()).as("「確定する」が押せない").isTrue();
        return page.locator("#" + 確定.getAttribute("aria-describedby")).innerText().strip();
    }

    /** 試算表の合計の行を、借方合計、貸方合計の順に返す。 */
    List<String> 試算表の合計(YearMonth 月) {
        画面を開く("/trial-balance?from=" + 月.atDay(1) + "&to=" + 月.atEndOfMonth());
        Locator 合計の行 = page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText("合計"));
        return 合計の行.getByRole(AriaRole.CELL).allTextContents().stream().map(String::strip).limit(2).toList();
    }

    /** 詳細から訂正の画面を開き、元の金額を行の順に直して、訂正を確定する。 */
    void 金額を直して訂正する(int 仕訳ID, LocalDate 日付, String 理由, List<Integer> 金額) {
        画面を開く("/journals/" + 仕訳ID);
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("訂正する")).click();
        for (int 行 = 0; 行 < 金額.size(); 行++) {
            page.getByLabel((行 + 1) + " 行目の金額").fill(String.valueOf(金額.get(行)));
        }
        page.getByLabel("訂正の日付").fill(日付.toString());
        page.getByLabel("訂正の理由").fill(理由);
        page.onceDialog(Dialog::accept);
        ボタン("訂正を確定する").click();
        page.getByText("を訂正しました。").waitFor();
    }

    String 詳細の本文(int 仕訳ID) {
        画面を開く("/journals/" + 仕訳ID);
        return 本文();
    }

    /** 期首残高の画面で、借方と貸方の金額を入れて、確定を押す。 */
    void 期首残高を確定しようとする(String 借方の科目, String 借方, String 貸方の科目, String 貸方) {
        画面を開く("/opening-balance");
        page.getByLabel(借方の科目 + " の借方").fill(借方);
        page.getByLabel(貸方の科目 + " の貸方").fill(貸方);
        page.onceDialog(Dialog::accept);
        ボタン("期首残高を確定する").click();
        page.getByRole(AriaRole.ALERT).waitFor();
    }

    /** 誤りがあると示された入力欄の名前。 */
    List<String> 誤りの欄() {
        return page.locator("[aria-invalid=true]").all().stream()
                .map(欄 -> 欄.getAttribute("aria-label")).toList();
    }

    /** 取引先別の科目は、科目の残高を入れ、行を足して取引先ごとの金額を入れる。 */
    void 取引先別の期首残高を入れる(String 科目, int 残高, String 取引先コード, String 相手の科目) {
        画面を開く("/opening-balance");
        page.getByLabel(科目 + " の借方").fill(String.valueOf(残高));
        ボタン(科目 + " の内訳を追加").click();
        page.getByLabel(科目 + " の取引先").selectOption(取引先コード);
        page.getByLabel(科目 + " の内訳の金額").fill(String.valueOf(残高));
        page.getByLabel(相手の科目 + " の貸方").fill(String.valueOf(残高));
        期首残高を送る("期首残高を確定する");
    }

    /** 開き直すと、今の残高が入っている。 */
    void 期首残高を直して登録し直す(String 科目, int 残高, String 相手の科目) {
        画面を開く("/opening-balance");
        page.getByLabel(科目 + " の借方").fill(String.valueOf(残高));
        page.getByLabel(科目 + " の内訳の金額").fill(String.valueOf(残高));
        page.getByLabel(相手の科目 + " の貸方").fill(String.valueOf(残高));
        期首残高を送る("期首残高を登録し直す");
    }

    private void 期首残高を送る(String ボタン名) {
        page.onceDialog(Dialog::accept);
        ボタン(ボタン名).click();
        page.getByText("期首残高を確定しました").waitFor();
    }

    String 期首残高の差額() {
        return page.getByLabel("差額").innerText().strip();
    }

    String 理由() {
        return page.getByRole(AriaRole.ALERT).innerText().strip();
    }

    /** 帳簿をたどって見た内容。 */
    record 帳簿の追跡(String 試算表の行, String 元帳の行, String 詳細の本文) {
    }

    /** 試算表の科目名から元帳を開き、明細の仕訳番号から詳細を開く。 */
    帳簿の追跡 試算表から元帳と仕訳へたどる(YearMonth 月, String 科目コード, String 科目名) {
        String 試算表の行 = String.join(" ", 試算表の行(月, 科目コード));
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(科目名).setExact(true)).click();
        String 終了残高の行 = page.getByRole(AriaRole.ROW)
                .filter(new Locator.FilterOptions().setHasText("期間の計と終了残高")).textContent();
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("J-2027-000001")).click();
        page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("仕訳の詳細")).waitFor();
        return new 帳簿の追跡(試算表の行, 終了残高の行, 本文());
    }

    /** 試算表の、その科目の行。 */
    List<String> 試算表の行(YearMonth 月, String 科目コード) {
        画面を開く("/trial-balance?from=" + 月.atDay(1) + "&to=" + 月.atEndOfMonth());
        Locator 行 = page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(科目コード));
        return 行.getByRole(AriaRole.CELL).allTextContents().stream().map(String::strip).toList();
    }

    /** API で下書きを保存し、その ID を返す。 */
    int 下書きを送る(String 保存要求ID, 仕訳の入力 仕訳) {
        List<Map<String, Object>> lines = 仕訳.行の一覧().stream()
                .map(行 -> Map.<String, Object>of(
                        "side", 行.貸借(),
                        "accountCode", 行.科目().コード(),
                        "amount", 行.金額(),
                        "taxCode", 行.科目().税区分()))
                .toList();
        String 応答 = 送る("/api/v1/journals", Map.of(
                "requestId", 保存要求ID,
                "entryDate", 仕訳.起票日().toString(),
                "type", "通常",
                "description", "見本の売上",
                "lines", lines));
        return Integer.parseInt(応答の値(応答, "id"));
    }

    /** API で確定し、仕訳番号を返す。同じ確定要求 ID で呼ぶと、再送になる。 */
    String 確定を送る(int 仕訳ID, String 確定要求ID) {
        Map<String, Object> 確定の内容 = Map.of("requestId", 確定要求ID, "version", 1);
        return 応答の値(送る("/api/v1/journals/" + 仕訳ID + "/confirm", 確定の内容), "journalNumber");
    }

    /** ログインの前でも開けるように、結果は確かめずに画面だけを開く。 */
    Response 開いてみる(String path) {
        return page.navigate(baseUrl + path);
    }

    String 今の画面() {
        return page.url().replace(baseUrl, "");
    }

    @Override
    public void close() {
        browser.close();
        playwright.close();
    }

    private void 画面を開く(String path) {
        assertThat(開いてみる(path).status()).as("画面 GET %s", path).isEqualTo(200);
    }

    private void 仕訳を入力する(仕訳の入力 仕訳) {
        画面を開く("/journals/new");
        page.getByLabel("起票日").fill(仕訳.起票日().toString());
        page.getByLabel("摘要").fill("見本の売上");
        仕訳.行の一覧().forEach(this::行を足す);
    }

    /** 画面は空の行を 1 つ持ち、「行を追加」で次の空の行ができる。 */
    private void 行を足す(仕訳の入力.行 行) {
        page.getByLabel("貸借").last().selectOption(行.貸借());
        page.getByLabel("勘定科目").last().selectOption(行.科目().コード());
        page.getByLabel("金額").last().fill(String.valueOf(行.金額()));
        page.getByLabel("税区分").last().selectOption(行.科目().税区分());
        if (!行.取引先().isEmpty()) {
            page.getByLabel("取引先").last().selectOption(行.取引先());
        }
        if (!行.製品().isEmpty()) {
            page.getByLabel("製品").last().selectOption(行.製品());
        }
        ボタン("行を追加").click();
    }

    private String 送る(String path, Map<String, Object> 内容) {
        画面を開く("/journals/new");
        String token = page.locator("meta[name=_csrf]").getAttribute("content");
        APIResponse response = page.request().post(baseUrl + path,
                RequestOptions.create().setHeader("X-CSRF-TOKEN", token).setData(内容));
        assertThat(response.status()).as("API POST %s", path).isBetween(200, 299);
        return response.text();
    }

    private static String 応答の値(String json, String 項目) {
        var 値 = JsonParser.parseString(json).getAsJsonObject().get(項目);
        assertThat(値).as("応答の %s", 項目).isNotNull();
        return 値.getAsString();
    }

    private Locator ボタン(String 名前) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true));
    }

    private static Page.GetByLabelOptions 完全に一致() {
        return new Page.GetByLabelOptions().setExact(true);
    }
}
