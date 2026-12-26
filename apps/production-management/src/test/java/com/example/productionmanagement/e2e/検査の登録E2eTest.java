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

/** 検査場のタブレットの大きさで、検査待ちのロットを検査し、製品在庫と不足数に映ることを確かめる。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 検査の登録E2eTest {

    private static final String 目印 = "E2E-INSP";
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

    @Test
    void 検査を登録すると_製品在庫に載り_受注に引き当てられる() {
        確定したロットの用意.三つの工程のロット(jdbcTemplate, 目印, 今日);
        確定したロットの用意.仕上まで完了する(jdbcTemplate, 目印, ロット);
        List<String> 画面の誤り = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions()
                        .setViewportSize(1280, 800).setDeviceScaleFactor(2))) {
            page.onPageError(画面の誤り::add);
            ログインする(page);
            リンクを開く(page, "検査");
            検査する(page);
        }
        Assertions.assertThat(画面の誤り).isEmpty();
        Assertions.assertThat(jdbcTemplate.queryForObject("""
                SELECT "ステータス"::text FROM "作業指示データ" WHERE "作業指示番号" = ?""", String.class, ロット))
                .isEqualTo("検査済");
    }

    private void 検査する(Page page) {
        画面を残す(page, "inspections");
        リンクを開く(page, ロット + " の検査を入力する");
        入力する(page, "99");
        ボタンを押す(page, "検査を登録する");
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("検査待ちの 100 個に合わせてください");
        画面を残す(page, "inspection-error");
        入力する(page, "100");
        ボタンを押す(page, "検査を登録する");
        assertThat(page.getByRole(AriaRole.STATUS)).hasText(ロット + " の検査を登録し、合格した 100 個を製品在庫に計上しました。");
        リンクを開く(page, "製品在庫を見る");
        assertThat(page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(目印)))
                .hasText(Pattern.compile("製品 " + 目印 + "\\s*100\\s*100\\s*0\\s*" + 今日));
        画面を残す(page, "stocks");
    }

    private static void 入力する(Page page, String 合格数) {
        page.getByLabel("合格数（個）", new Page.GetByLabelOptions().setExact(true)).fill(合格数);
        page.getByLabel("検査者").selectOption("WK-" + 目印);
    }

    private void ログインする(Page page) {
        page.navigate("http://localhost:" + port + "/");
        page.getByLabel("ログイン ID").fill(ProductionDatabase.業務の利用者);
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
