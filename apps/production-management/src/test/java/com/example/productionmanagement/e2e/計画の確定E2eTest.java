package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.受注の用意;
import com.example.productionmanagement.database.設備の用意;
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

/** 事務の PC で、ロットに予定日と設備を決め、今週の計画を確定する。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 計画の確定E2eTest {

    private static final String 目印 = "E2E-PLAN";

    private final LocalDate 月曜 = LocalDate.now(ZoneId.of("Asia/Tokyo"))
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 予定を決めて_週の計画を確定する() {
        受注の用意.製品と受注(jdbcTemplate, 目印, "ブラケット F", 月曜.plusWeeks(8).plusDays(4).toString());
        設備の用意.工程ごとの設備(jdbcTemplate, 目印);
        List<String> 画面の誤り = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions()
                        .setViewportSize(1280, 900).setDeviceScaleFactor(2))) {
            page.onPageError(画面の誤り::add);
            ログインする(page);
            リンクを開く(page, "受注残・不足数");
            ボタンを押す(page, "SO-" + 目印 + " の 1 行目からロットを作る");
            リンクを開く(page, "ホーム");
            リンクを開く(page, "生産計画");
            予定を直してから確定する(page);
        }
        Assertions.assertThat(画面の誤り).isEmpty();
    }

    private void 予定を直してから確定する(Page page) {
        Locator ロット = page.getByRole(AriaRole.REGION).filter(new Locator.FilterOptions().setHasText("ブラケット F"));
        String 番号 = ロット.getAttribute("aria-label");

        予定を入れる(page, 番号, 2, 1, 3);
        assertThat(page.getByRole(AriaRole.ALERT)).hasText("製品部品組付の予定日は、プレス加工の予定日より前にできません");
        assertThat(page.getByLabel(番号 + " プレス加工の予定日")).hasValue(月曜.plusDays(2).toString());
        画面を残す(page, "production-plan-error");

        予定を入れる(page, 番号, 0, 1, 2);
        assertThat(page.getByRole(AriaRole.STATUS)).hasText(番号 + " の予定を保存しました。");
        画面を残す(page, "production-plan-scheduled");

        ボタンを押す(page, "この週の計画を確定する");
        assertThat(page.getByRole(AriaRole.STATUS)).hasText(Pattern.compile("^第 \\d+ 版を確定しました。$"));
        assertThat(ロット).containsText("指示済");
        assertThat(page.getByLabel(番号 + " プレス加工の予定日")).hasValue(月曜.toString());
        画面を残す(page, "production-plan-confirmed");
    }

    private void 予定を入れる(Page page, String 番号, int... 月曜からの日数) {
        String[] 工程 = {"プレス加工", "製品部品組付", "製品仕上"};
        String[] コード = {"PRESS", "ASM", "FINISH"};
        for (int 位置 = 0; 位置 < 工程.length; 位置++) {
            page.getByLabel(番号 + " " + 工程[位置] + "の予定日").fill(月曜.plusDays(月曜からの日数[位置]).toString());
            page.getByLabel(番号 + " " + 工程[位置] + "の設備").selectOption(目印 + "-" + コード[位置]);
        }
        ボタンを押す(page, 番号 + " の予定を保存する");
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
