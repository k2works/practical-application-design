package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.RequestOptions;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 役割の違う利用者 1 人の PC。ログインの成否や拒否も、結果として返す。
 *
 * <p>利用者の管理、パスワードの設定、科目の変更の画面はまだ無い。形は仮で、作る Bolt で確定する。
 */
final class 利用者の端末 implements AutoCloseable {

    private final String baseUrl;
    private final Playwright playwright = Playwright.create();
    private final Page page;

    利用者の端末(int port) {
        this.baseUrl = "http://localhost:" + port;
        this.page = playwright.chromium().launch().newPage(new Browser.NewPageOptions().setViewportSize(1280, 800));
        page.setDefaultTimeout(5_000);
    }

    /** ログインの画面から出られたら true。 */
    boolean ログインしてみる(String ログインID, String パスワード) {
        page.navigate(baseUrl + "/login");
        page.getByLabel("利用者 ID").fill(ログインID);
        page.getByLabel("パスワード").fill(パスワード);
        ボタン("ログイン").click();
        return !今の画面().startsWith("/login");
    }

    /** 開いた後の画面のパスを返す。別の画面へ移されることもある。 */
    String 開く(String path) {
        page.navigate(baseUrl + path);
        return 今の画面();
    }

    String 今の画面() {
        return page.url().replace(baseUrl, "");
    }

    String 本文() {
        return page.getByRole(AriaRole.MAIN).innerText();
    }

    /** ボタンを押して、画面が裏で送った記録の応答を待つ。 */
    void 記録を待って押す(String ボタン, String 送り先) {
        page.waitForResponse(応答 -> 応答.url().endsWith(送り先),
                new Page.WaitForResponseOptions().setTimeout(5_000),
                () -> page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(ボタン)).click());
    }

    void 画面の大きさを変える(int 幅, int 高さ) {
        page.setViewportSize(幅, 高さ);
    }

    /** 後から読み込む部分が出るまで待つ。 */
    void 現れるまで待つ(String... 文字) {
        for (String 一つ : 文字) {
            page.getByRole(AriaRole.MAIN).getByText(一つ).first().waitFor();
        }
    }

    /** チェックを付けて、「表示」を押す。 */
    void 選んで表示する(String 名前) {
        page.getByLabel(名前, new Page.GetByLabelOptions().setExact(true)).check();
        ボタン("表示").click();
    }

    /** 確認のダイアログで「OK」を選んで押す。 */
    void 確認して押す(String 名前) {
        page.onceDialog(Dialog::accept);
        ボタン(名前).click();
    }

    void リンクを開く(String 名前) {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(名前)).click();
    }

    String 見出し() {
        return page.getByRole(AriaRole.HEADING).first().innerText().strip();
    }

    List<String> メニュー() {
        return page.getByRole(AriaRole.NAVIGATION).getByRole(AriaRole.LINK).allInnerTexts();
    }

    /** 画面を通さずに仕訳の保存を呼び出し、応答の状態を返す。トークンは、開ける画面のものを使う。 */
    int 仕訳の保存を直接呼び出す() {
        String token = page.locator("input[name=_csrf]").first().getAttribute("value");
        return page.request().post(baseUrl + "/api/v1/journals", RequestOptions.create()
                .setHeader("X-CSRF-TOKEN", token).setData(Map.of("requestId", "direct"))).status();
    }

    /** 利用者を登録し、1 回だけ表示される仮のパスワードを返す。 */
    String 利用者を登録する(String ログインID, String 氏名, String 役割) {
        assertThat(開く("/users")).as("利用者と権限の画面").isEqualTo("/users");
        page.getByLabel("利用者 ID").fill(ログインID);
        page.getByLabel("氏名").fill(氏名);
        page.getByLabel("役割", new Page.GetByLabelOptions().setExact(true)).selectOption(役割);
        ボタン("登録").click();
        return page.getByLabel("仮のパスワード").innerText().strip();
    }

    void 利用者を無効にする(String ログインID) {
        開く("/users");
        一覧の行(ログインID).getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("無効にする")).click();
        ボタン("無効にする").click();
    }

    /** 社長は、管理部門の責任者が画面で登録して、仮のパスワードを決め直す。 */
    void 社長としてログインする(int port) {
        String 仮のパスワード;
        try (利用者の端末 責任者 = new 利用者の端末(port)) {
            assertThat(責任者.ログインしてみる("sekinin", CucumberSpringConfiguration.責任者のパスワード)).isTrue();
            仮のパスワード = 責任者.利用者を登録する("shacho", "見本の社長", "社長");
        }
        assertThat(ログインしてみる("shacho", 仮のパスワード)).isTrue();
        パスワードを決める(UUID.randomUUID().toString());
    }

    void パスワードを決める(String 新しいパスワード) {
        page.getByLabel("新しいパスワード").fill(新しいパスワード);
        page.getByLabel("確認のため、もう一度").fill(新しいパスワード);
        ボタン("設定").click();
    }

    void 費用の科目を登録する(String コード, String 名称, String 費用の区分) {
        開く("/accounts");
        page.getByLabel("コード").fill(コード);
        page.getByLabel("名称").fill(名称);
        page.getByLabel("区分", new Page.GetByLabelOptions().setExact(true)).selectOption("費用");
        page.getByLabel("費用の区分").selectOption(費用の区分);
        ボタン("登録").click();
        assertThat(一覧の行(コード).innerText()).as("登録した科目").contains(名称, 費用の区分);
    }

    void 費用の区分を変える(String コード, String 費用の区分) {
        開く("/accounts");
        一覧の行(コード).getByRole(AriaRole.LINK).click();
        page.getByLabel("費用の区分").selectOption(費用の区分);
        ボタン("更新").click();
        assertThat(一覧の行(コード).innerText()).as("変更した科目").contains(費用の区分);
    }

    @Override
    public void close() {
        playwright.close();
    }

    private Locator 一覧の行(String 含む文字) {
        return page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(含む文字));
    }

    private Locator ボタン(String 名前) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true));
    }
}
