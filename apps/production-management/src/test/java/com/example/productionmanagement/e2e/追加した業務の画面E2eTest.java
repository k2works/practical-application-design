package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.FilePayload;
import com.microsoft.playwright.options.SelectOption;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 資材、需要計画、金型製作、不良と出力、技能と OJT を、デモのデータの上で画面から操作する。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {"prodmgmt.login.prefill=true", "spring.config.import=classpath:demo-users.yaml"})
class 追加した業務の画面E2eTest {

    private static final LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.デモの設定("demo_e2e").forEach((名前, 値) -> registry.add(名前, () -> 値));
    }

    @Test
    void 資材を登録して発注し_入荷を登録する() {
        操作する(page -> {
            開く(page, "/materials");
            page.fill("#name", "E2E の板");
            page.selectOption("#kind", "材料");
            page.selectOption("#unit", "SHT");
            page.fill("#leadDays", "5");
            page.fill("#supplier", "（架空）板材商事");
            ボタンを押す(page, "登録");
            成功した(page);

            開く(page, "/materials/orders");
            page.selectOption("#material", "MAT-0003");
            page.fill("#quantity", "100");
            ボタンを押す(page, "発注");
            成功した(page);
            page.locator("tr", new Page.LocatorOptions().setHasText("100 個")).last()
                    .locator("input[name=quantity]").fill("100");
            page.locator("tr", new Page.LocatorOptions().setHasText("100 個")).last()
                    .getByRole(AriaRole.BUTTON, new com.microsoft.playwright.Locator.GetByRoleOptions()
                            .setName("入荷を登録")).click();
            成功した(page);
        });
    }

    @Test
    void 販売予測を取り込んで_需要計画を確定する() {
        String 月 = YearMonth.from(今日).plusMonths(2).toString();
        操作する(page -> {
            開く(page, "/demand/forecasts");
            page.selectOption("#customer", "CUS-003");
            page.setInputFiles("#file", new FilePayload("forecast.csv", "text/csv",
                    ("顧客側製品コード,対象月,数量\nHC-OD-101," + 月 + ",900\n").getBytes(StandardCharsets.UTF_8)));
            ボタンを押す(page, "取り込む");
            成功した(page);

            開く(page, "/demand/plans");
            page.locator("button[aria-label$='を確定する']").first().click();
            成功した(page);
            開く(page, "/demand/capacity");
            assertThat(page.getByRole(AriaRole.TABLE)).isVisible();
        });
    }

    @Test
    void 金型製作の案件を受け付けて_仕様を確定する() {
        操作する(page -> {
            開く(page, "/die-cases");
            page.selectOption("#customer", "CUS-001");
            page.fill("#product", "E2E の小鍋");
            page.fill("#drawing", "DRW-E2E");
            page.fill("#received", 今日.toString());
            page.fill("#due", 今日.plusDays(60).toString());
            ボタンを押す(page, "受け付ける");
            成功した(page);
            本文にある(page, "E2E の小鍋");

            開く(page, "/die-cases");
            page.locator("tr", new Page.LocatorOptions().setHasText("E2E の小鍋")).getByRole(AriaRole.LINK).click();
            ボタンを押す(page, "仕様確認を始める");
            page.fill("#specDate", 今日.toString());
            page.fill("#specContent", "板厚 0.8mm で確定");
            ボタンを押す(page, "仕様を確定する");
            成功した(page);
            本文にある(page, "板厚 0.8mm で確定");
        });
    }

    @Test
    void 不良を記録して_原価データを出力する() {
        操作する(page -> {
            開く(page, "/defects");
            page.locator("select[id^=process-]").first().selectOption(new SelectOption().setIndex(1));
            page.locator("select[id^=cause-]").first().selectOption("加工");
            page.locator("input[id^=description-]").first().fill("穴の位置がずれた");
            page.locator("input[id^=quantity-]").first().fill("2");
            page.locator("button", new Page.LocatorOptions().setHasText("不良を記録する")).first().click();
            成功した(page);
            本文にある(page, "穴の位置がずれた");

            開く(page, "/exports");
            page.fill("#from", 今日.minusDays(90).toString());
            page.fill("#to", 今日.toString());
            Assertions.assertThat(page.waitForDownload(() -> ボタンを押す(page, "CSV を出力する")).suggestedFilename())
                    .endsWith(".csv");
        });
    }

    @Test
    void 技能を登録して_レベルと作業標準を記録する() {
        操作する(page -> {
            開く(page, "/skills");
            page.fill("#name", "E2E の研磨");
            ボタンを押す(page, "技能を登録する");
            成功した(page);
            本文にある(page, "E2E の研磨");
            page.selectOption("#skill", new SelectOption().setLabel("E2E の研磨"));
            page.selectOption("#worker", "WK-005");
            page.selectOption("#level", "指導付き");
            ボタンを押す(page, "レベルを記録する");
            成功した(page);
            本文にある(page, "（架空）金型担当 E（指導付き）");
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("E2E の研磨")).click();
            page.fill("#text", "1. 面を確かめる。\n2. 番手の順に磨く。");
            ボタンを押す(page, "作業標準を登録する");
            成功した(page);
            本文にある(page, "番手の順に磨く");
        });
    }

    @Test
    void OJT_の計画を作って_実績を記録する() {
        操作する(page -> {
            開く(page, "/ojt");
            page.selectOption("#worker", "WK-005");
            page.selectOption("#skill", new SelectOption().setLabel("金型の組立"));
            page.selectOption("#level", "単独");
            page.fill("#from", 今日.toString());
            page.fill("#to", 今日.plusDays(30).toString());
            page.selectOption("#trainer", "WK-006");
            ボタンを押す(page, "計画を作る");
            成功した(page);
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("金型の組立")).click();
            page.fill("#date", 今日.toString());
            page.fill("#text", "指導者と一緒に磨いた");
            ボタンを押す(page, "実績を記録する");
            成功した(page);
            本文にある(page, "指導者と一緒に磨いた");
        });
    }

    private void 操作する(Consumer<Page> 操作) {
        List<String> 画面の誤り = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 900))) {
            page.setDefaultTimeout(15_000);
            page.onPageError(画面の誤り::add);
            開く(page, "/login");
            ボタンを押す(page, "ログイン");
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("ホーム"))).isVisible();
            操作.accept(page);
        }
        Assertions.assertThat(画面の誤り).isEmpty();
    }

    private void 開く(Page page, String 場所) {
        page.navigate("http://localhost:" + port + 場所);
    }

    private static void ボタンを押す(Page page, String 名前) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true)).click();
    }

    private static void 本文にある(Page page, String 内容) {
        assertThat(page.getByRole(AriaRole.MAIN)).containsText(内容);
    }

    private static void 成功した(Page page) {
        page.waitForLoadState();
        Assertions.assertThat(page.getByRole(AriaRole.STATUS).count()).as("%s %s", page.url(),
                page.locator("main").innerText()).isPositive();

    }
}
