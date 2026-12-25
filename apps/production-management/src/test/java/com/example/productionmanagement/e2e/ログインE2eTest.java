package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.microsoft.playwright.Browser;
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 現場の共用タブレットの寸法で、ログインしてホームを開き、ログアウトできる。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ログインE2eTest {

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void ログインしてログアウトする() {
        List<String> ブラウザの警告 = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            page.onConsoleMessage(message -> ブラウザの警告.add(message.text()));
            page.navigate("http://localhost:" + port + "/");
            assertThat(page).hasURL(Pattern.compile("/login$"));
            画面を残す(page, "login");

            page.getByLabel("ログイン ID").fill("admin");
            page.getByLabel("パスワード").fill(ProductionDatabase.ADMIN_PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン")).click();

            assertThat(page.getByRole(AriaRole.HEADING)).hasText("ホーム");
            assertThat(page.getByRole(AriaRole.BANNER)).containsText("管理者");
            画面を残す(page, "home");

            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログアウト")).click();

            assertThat(page).hasURL(Pattern.compile("/login\\?logout$"));
        }
        // CSP に反する書き方があると、ブラウザが警告を出す。
        Assertions.assertThat(ブラウザの警告).isEmpty();
    }

    private static void 画面を残す(Page page, String 名前) {
        page.screenshot(new Page.ScreenshotOptions().setPath(Path.of("build/reports/e2e", 名前 + ".png")));
    }
}
