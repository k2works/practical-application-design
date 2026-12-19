package com.example.salesmanagement.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.security.presentation.利用者の準備;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 役割ごとに、全画面を直接開いて、許した画面だけに到達できる（US-24）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "sales.test.database=route-e2e")
@ActiveProfiles("dev")
class 全画面の権限E2eTest {

    private static final List<画面> 全画面 = List.of(
            new 画面("/retail-sales", "店頭販売"),
            new 画面("/retail-sales/backfill", "後入力"),
            new 画面("/retail-sales/cancel", "販売の取消"),
            new 画面("/customers", "顧客"),
            new 画面("/customers/new", "顧客"),
            new 画面("/proposals", "提案"),
            new 画面("/campaigns", "案内"),
            new 画面("/campaigns/drafts", "案内"),
            new 画面("/products", "商品の管理"),
            new 画面("/products/new", "商品の管理"),
            new 画面("/products/import", "商品の管理"),
            new 画面("/gift-sets", "商品の管理"),
            new 画面("/gift-sets/new", "商品の管理"),
            new 画面("/sales-dashboard", "売上の参照"),
            new 画面("/users", "利用者の管理"),
            new 画面("/users/new", "利用者の管理"),
            new 画面("/permissions", "利用者の管理"),
            new 画面("/audit-logs", "監査ログの参照"));

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    static Stream<Arguments> ブラウザと役割() {
        List<Arguments> 役割一覧 = List.of(
                Arguments.of("店舗スタッフ", Set.of("店頭販売", "後入力", "販売の取消", "顧客", "提案", "案内")),
                Arguments.of("EC 担当", Set.of()),
                Arguments.of("卸売営業", Set.of()),
                Arguments.of("工場", Set.of()),
                Arguments.of("経理", Set.of()),
                Arguments.of("経営", Set.of("商品の管理", "売上の参照")),
                Arguments.of("管理者", Set.of("店頭販売", "後入力", "販売の取消", "前日以前の販売の取消", "七日より前の後入力", "顧客", "提案", "案内", "商品の管理",
                        "売上の参照", "利用者の管理", "監査ログの参照")));
        return Stream.of(
                        Named.<Function<Playwright, BrowserType>>of("Chromium", Playwright::chromium),
                        Named.<Function<Playwright, BrowserType>>of("WebKit", Playwright::webkit))
                .flatMap(browser -> 役割一覧.stream()
                        .map(役割 -> Arguments.of(browser, 役割.get()[0], 役割.get()[1])));
    }

    @ParameterizedTest(name = "{0} {1}")
    @MethodSource("ブラウザと役割")
    void 許していない画面は直接開いても403になる(
            Function<Playwright, BrowserType> browserType, String 役割, Set<String> 許す操作) {
        String loginId = "route-" + 役割.replace(" ", "");
        利用者の準備.用意する(jdbc, loginId, "有効", 役割);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage()) {
            ログインする(page, loginId);

            List<String> 拒否された画面 = 全画面.stream()
                    .map(画面::パス)
                    .filter(パス -> Objects.requireNonNull(page.navigate(url(パス))).status() == 403)
                    .toList();

            assertThat(拒否された画面).containsExactlyElementsOf(全画面.stream()
                    .filter(画面 -> !許す操作.contains(画面.操作()))
                    .map(画面::パス)
                    .toList());
        }
    }

    private void ログインする(Page page, String loginId) {
        page.navigate(url("/login"));
        page.getByLabel("ログイン ID").fill(loginId);
        page.getByLabel("パスワード").fill("x");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForURL(address -> !address.contains("/login"));
    }

    private String url(String パス) {
        return "http://localhost:" + port + パス;
    }

    private record 画面(String パス, String 操作) {
    }
}
