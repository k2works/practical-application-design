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
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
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

/** 専務が、タブレットの幅で、保管場所を棚卸して、数えた実数を確定する。数え忘れは確定しない（US-33）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 棚卸E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 入荷の記録 入荷記録;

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
    void 棚卸表を見て数え_数え忘れは断り_実数を入れて確定する(Function<Playwright, BrowserType> browserType) {
        String 場所 = 場所を作る();
        String ロット = "LOT-E2E-" + UUID.randomUUID().toString().substring(0, 6);
        入荷を足す(商品を足す("E2E 棚卸 " + UUID.randomUUID().toString().substring(0, 6)), ロット, 場所);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(768, 1024))) {
            // 待ち時間に上限を付ける（T95）。1 つの操作は、5 秒以内に終わる
            page.setDefaultTimeout(5_000);
            ログインする(page);
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/stock/stocktakes/new"));

            page.getByLabel("保管場所").selectOption(場所);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("数える表を開く")).click();
            page.waitForURL("**/stock/stocktakes/ST*");
            棚卸表を見る(page, ロット);
            数えて確定する(page, ロット);
        }
    }

    private void 棚卸表を見る(Page page, String ロット) {
        String 表のURL = page.url();
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("印刷用の棚卸表")).click();
        assertThat(page.getByRole(AriaRole.CELL, new Page.GetByRoleOptions().setName(ロット))).isVisible();
        Objects.requireNonNull(page.navigate(表のURL));
    }

    private void 数えて確定する(Page page, String ロット) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する")).click();
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("の実数を入力してください");

        page.getByLabel("ロット " + ロット + " の実数").fill("7");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する")).click();
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("差異の理由を選んでください");
        assertThat(page.getByLabel("ロット " + ロット + " の実数")).hasValue("7");

        page.getByLabel("ロット " + ロット + " の差異の理由").selectOption("破損");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する")).click();
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("を確定しました");
    }

    private void ログインする(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
        page.getByLabel("ログイン ID").fill("senmu");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForURL("**/retail-sales");
    }

    private String 場所を作る() {
        String コード = "E-" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"ロケーションマスタ\" (\"ロケーションコード\", \"倉庫コード\", \"保管場所区分\", \"作成者\", \"更新者\") "
                + "SELECT ?, \"倉庫コード\", '冷蔵庫', 'e2e', 'e2e' FROM \"ロケーションマスタ\" "
                + "WHERE \"ロケーションコード\" = 'FACTORY-COLD'", コード);
        return コード;
    }

    private String 商品を足す(String 名前) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            return 商品登録.登録する(
                    new 商品の内容(
                            new 商品名(名前, "よみ"),
                            new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷蔵),
                            new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                    new 単価(new 金額(800))).商品コード().値();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void 入荷を足す(String 商品, String ロット, String 場所) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, 'E2E 棚卸の仕入先', CAST('仕入先' AS \"取引先区分\"), 'e2e', 'e2e')", 仕入先);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            入荷記録.記録する(new 入荷の入力(
                    仕入先, new 商品コード(商品), LocalDate.now(), 10, 10, LocalDate.of(2099, 12, 31), null, ロット, 場所));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
