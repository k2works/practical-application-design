package com.example.accounting.e2e;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ViewportSize;
import java.util.function.Consumer;
import java.util.function.Function;

/** 仕訳入力の画面の操作。 */
final class 仕訳入力の操作 {

    private final int port;
    private final String パスワード;

    仕訳入力の操作(int port, String パスワード) {
        this.port = port;
        this.パスワード = パスワード;
    }

    /** ログインした後の、仕訳入力の画面を渡す。 */
    void 開いて(Function<Playwright, BrowserType> browserType, ViewportSize 寸法, Consumer<Page> 操作) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(寸法))) {
            page.setDefaultTimeout(5_000);
            page.navigate("http://localhost:" + port + "/login");
            ログインする(page);
            操作.accept(page);
        }
    }

    void ログインする(Page page) {
        page.getByLabel("利用者 ID").fill("keiri");
        page.getByLabel("パスワード").fill(パスワード);
        ボタン(page, "ログイン").click();
    }

    static void 見出しを入れる(Page page, String 起票日) {
        page.getByLabel("起票日").fill(起票日);
        page.getByLabel("摘要").fill("見本の売上");
    }

    static void 行を足して入れる(Page page, int 行, String... 値) {
        ボタン(page, "行を追加").click();
        行を入れる(page, 行, 値);
    }

    /** 値は、貸借、科目、金額、税区分の順。 */
    static void 行を入れる(Page page, int 行, String... 値) {
        page.getByLabel(行 + " 行目の貸借").selectOption(値[0]);
        page.getByLabel(行 + " 行目の勘定科目").selectOption(値[1]);
        page.getByLabel(行 + " 行目の金額").fill(値[2]);
        page.getByLabel(行 + " 行目の税区分").selectOption(値[3]);
    }

    static Locator ボタン(Page page, String 名前) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true));
    }
}
