package com.example.productionmanagement.manual;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.nio.file.Path;
import java.util.function.Consumer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 操作マニュアルの画像を撮る。架空のデータを持つデモ環境を使い、パスワードはログインの画面に入っている値のままにする。 */
@Tag("manual")
class マニュアルの画面Test {

    private final String 接続先 = System.getProperty("manual.url");
    private final Path 置き場 = Path.of(System.getProperty("manual.dir", "build/manual"));

    @Test
    void 受注から納品までの画面を撮る() {
        撮影する(page -> {
            page.navigate(接続先 + "/login");
            撮る(page, "00-login");
            ログインする(page, "sales");
            撮る(page, "/orders/new", "02-order-new");
            ログインする(page, "planner");
            撮る(page, "/order-balance", "03-order-balance");
            撮る(page, "/production-plans", "03-production-plan");
            撮る(page, "/work-instructions", "03-work-instructions");
            撮る(page, "/stocks", "05-stocks");
            撮る(page, "/shipping-instructions", "05-shipping");
            撮る(page, "/progress", "06-progress");
            撮る(page, "/indicators", "06-indicators");
            撮る(page, "/masters/products", "07-products");
            撮る(page, "/stocks/opening", "08-opening-stock");
            撮る(page, "/orders/opening", "08-opening-orders");
            ログインする(page, "inspector");
            撮る(page, "/inspections", "04-inspections");
        });
    }

    @Test
    void 資材と需要計画の画面を撮る() {
        撮影する(page -> {
            ログインする(page, "material");
            撮る(page, "/materials", "09-materials");
            撮る(page, "/materials/requirements", "09-requirements");
            撮る(page, "/materials/orders", "09-orders");
            撮る(page, "/materials/stocks", "09-stocks");
            ログインする(page, "planner");
            撮る(page, "/demand/forecasts", "10-forecasts");
            撮る(page, "/demand/plans", "10-plans");
            撮る(page, "/demand/capacity", "10-capacity");
        });
    }

    @Test
    void 金型と品質と技能の画面を撮る() {
        撮影する(page -> {
            ログインする(page, "design");
            撮る(page, "/die-cases", "11-die-cases");
            page.locator("tr", new Page.LocatorOptions().setHasText("ケトル")).getByRole(AriaRole.LINK).click();
            assertThat(page.getByRole(AriaRole.MAIN)).containsText("工程の日程と実績");
            撮る(page, "11-die-case");
            ログインする(page, "inspector");
            撮る(page, "/defects", "12-defects");
            ログインする(page, "president");
            撮る(page, "/exports", "12-exports");
            ログインする(page, "diemaking");
            撮る(page, "/skills", "13-skills");
            撮る(page, "/ojt", "13-ojt");
        });
    }

    private void 撮影する(Consumer<Page> 撮影) {
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800))) {
            page.setDefaultTimeout(60_000);
            撮影.accept(page);
        }
    }

    private void ログインする(Page page, String ログインID) {
        page.context().clearCookies();
        page.navigate(接続先 + "/login");
        page.getByLabel("ログイン ID").fill(ログインID);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン")).click();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("ホーム"))).isVisible();
    }

    private void 撮る(Page page, String 場所, String 名前) {
        page.navigate(接続先 + 場所);
        assertThat(page.getByRole(AriaRole.MAIN)).isVisible();
        撮る(page, 名前);
    }

    private void 撮る(Page page, String 名前) {
        page.screenshot(new Page.ScreenshotOptions().setPath(置き場.resolve(名前 + ".png")));
    }
}
