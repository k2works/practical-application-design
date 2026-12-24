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
import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;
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

/** 専務が、タブレットの幅で、候補を見て引当を確定し、出庫する。足りないときは確定させない（US-32）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 引当E2eTest {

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
    void 候補を見て確定し_出庫する_足りないときは確定させない(Function<Playwright, BrowserType> browserType) {
        String 商品名 = "E2E 引当商品 " + UUID.randomUUID().toString().substring(0, 6);
        String ロット = "LOT-E2E-" + UUID.randomUUID().toString().substring(0, 6);
        入荷を足す(商品を足す(商品名), ロット);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(768, 1024))) {
            // 待ち時間に上限を付ける（T95）。候補の表示や確定は、5 秒以内に終わる
            page.setDefaultTimeout(5_000);
            ログインする(page);
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/stock/allocations/new"));

            見込みを見る(page, 商品名, "99");
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("不足は 89");
            assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する"))).hasCount(0);

            見込みを見る(page, 商品名, "4");
            assertThat(page.getByText(ロット).first()).isVisible();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する")).click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("引当を確定しました");

            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("ALLOC")).first().click();
            assertThat(page.getByText("引当済み").first()).isVisible();
            // 出庫の確認ダイアログを承諾する（ハンドラの中では、ページを操作しない）
            page.onDialog(Dialog::accept);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("出庫する")).click();
            assertThat(page.getByText("出庫済").first()).isVisible();
            assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("出庫する"))).hasCount(0);
        }
    }

    private void 見込みを見る(Page page, String 商品名, String 数量) {
        page.getByLabel("商品").selectOption(new SelectOption().setLabel(商品名 + "（冷蔵）"));
        page.getByLabel("数量").fill(数量);
        page.getByLabel("用途の伝票番号").fill("SHIP-E2E");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("候補を見る")).click();
        page.waitForLoadState();
    }

    private void ログインする(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
        page.getByLabel("ログイン ID").fill("senmu");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForURL("**/retail-sales");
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

    private void 入荷を足す(String 商品, String ロット) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, 'E2E 引当の仕入先', CAST('仕入先' AS \"取引先区分\"), 'e2e', 'e2e')", 仕入先);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            入荷記録.記録する(new 入荷の入力(
                    仕入先, new 商品コード(商品), LocalDate.now(), 10, 10, LocalDate.of(2099, 12, 31), null, ロット,
                    "FACTORY-COLD"));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
