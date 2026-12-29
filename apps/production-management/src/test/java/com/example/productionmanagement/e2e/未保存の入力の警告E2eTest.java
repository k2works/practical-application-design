package com.example.productionmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.productionmanagement.database.ProductionDatabase;
import com.example.productionmanagement.database.受注の用意;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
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

/** 生産計画で、保存していない入力があるまま確定しようとしたら知らせる。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class 未保存の入力の警告E2eTest {

    private static final String 納期 = LocalDate.now(ZoneId.of("Asia/Tokyo")).plusWeeks(8).toString();

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    @Test
    void 保存していない入力があるまま確定を押すと_確かめて_やめれば入力が残る() {
        String 製品 = "E2E-UNSAVED";
        受注の用意.製品と受注(jdbcTemplate, 製品, "ブラケット U", 納期);
        List<String> 確かめた言葉 = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 900))) {
            page.onDialog(dialog -> {
                確かめた言葉.add(dialog.message());
                dialog.dismiss();
            });
            ログインする(page);
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("受注残・不足数")).click();
            ボタンを押す(page, "SO-" + 製品 + " の 1 行目からロットを作る");
            page.navigate("http://localhost:" + port + "/production-plans");
            Locator 予定日 = page.getByLabel(Pattern.compile("プレス加工の予定日$")).last();
            予定日.fill(納期);

            ボタンを押す(page, "この週の計画を確定する");

            assertThat(予定日).hasValue(納期);
        }
        Assertions.assertThat(確かめた言葉).containsExactly("保存していない入力があります。このまま進むと消えます。進みますか？");
    }

    private void ログインする(Page page) {
        page.navigate("http://localhost:" + port + "/");
        page.getByLabel("ログイン ID").fill(ProductionDatabase.業務の利用者);
        page.getByLabel("パスワード").fill(ProductionDatabase.ADMIN_PASSWORD);
        ボタンを押す(page, "ログイン");
    }

    private static void ボタンを押す(Page page, String 名前) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true)).click();
    }
}
