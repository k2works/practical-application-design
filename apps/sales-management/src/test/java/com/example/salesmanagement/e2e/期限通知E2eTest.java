package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import com.example.salesmanagement.stock.application.期限の確認;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 専務が、タブレットの幅で、期限の通知を見て既読にし、閾値を変える。入力の誤りはメッセージで返る（US-35）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 期限通知E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 期限の確認 確認;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
    }

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 通知を見て既読にし_閾値を変えて_誤りはメッセージで返る(Function<Playwright, BrowserType> browserType) {
        String ロット = "LOT-E2E-" + UUID.randomUUID().toString().substring(0, 6);
        期限間近のロットを通知する(ロット);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(768, 1024))) {
            // 待ち時間に上限を付ける（T95）。1 つの操作は、5 秒以内に終わる
            page.setDefaultTimeout(5_000);
            ログインする(page);
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/stock/expiry-alerts"));

            Locator 行 = page.locator("tr", new Page.LocatorOptions().setHasText(ロット));
            assertThat(行).containsText("期限間近");
            行.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("既読にする")).click();
            // 「既読にする」の文字にも「既読」が含まれるので、押したあとは、ボタンが無くなったことで確かめる。
        Locator 既読後の行 = page.locator("tr", new Page.LocatorOptions().setHasText(ロット));
        assertThat(既読後の行.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("既読にする"))).hasCount(0);

            page.getByRole(AriaRole.NAVIGATION).getByRole(AriaRole.LINK,
                    new Locator.GetByRoleOptions().setName("期限の閾値").setExact(true)).click();
            page.getByLabel("閾値（日）").fill("-1");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("変更")).click();
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("閾値は 0 以上で入力してください");

            page.getByLabel("温度帯").selectOption("常温");
            page.getByLabel("閾値（日）").fill("7");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("変更")).click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("閾値を変更しました");
        }
    }

    private void 期限間近のロットを通知する(String ロット) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, 'E2E 期限通知の仕入先', CAST('仕入先' AS \"取引先区分\"), 'e2e', 'e2e')", 仕入先);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            String 商品 = 商品登録.登録する(
                    new 商品の内容(
                            new 商品名("E2E 期限通知 " + UUID.randomUUID(), "よみ"),
                            new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷蔵),
                            new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                    new 単価(new 金額(800))).商品コード().値();
            入荷記録.記録する(new 入荷の入力(
                    仕入先, new 商品コード(商品), LocalDate.now(時計), 6, 6, LocalDate.now(時計).plusDays(1), null, ロット,
                    "FACTORY-COLD"));
            確認.今日の状態を調べて通知する();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void ログインする(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
        page.getByLabel("ログイン ID").fill("senmu");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForURL("**/retail-sales");
    }
}
