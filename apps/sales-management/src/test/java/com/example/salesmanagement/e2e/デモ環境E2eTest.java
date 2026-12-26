package com.example.salesmanagement.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * デモ環境と同じ設定（demo プロファイル）で起動し、専務が主な画面を開いても、どれも表示される。
 * デモ専用のシード（db/seed/demo）は、dev の画面のテストでは読まれない。誤りのあるシードが、
 * デモ環境で画面が出ない不具合（/products が 500）になったので、ここで画面から見つける。
 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class デモ環境E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    /** パス変数のない、画面の GET。ダウンロードと、操作の結果の画面は含めない。 */
    private static final List<String> 主な画面 = List.of(
            "/retail-sales",
            "/retail-sales/backfill",
            "/retail-sales/cancel",
            "/customers",
            "/customers/new",
            "/proposals",
            "/campaigns",
            "/campaigns/drafts",
            "/products",
            "/products/new",
            "/products/import",
            "/gift-sets",
            "/gift-sets/new",
            "/sales-dashboard",
            "/stock/inventory",
            "/stock/expiry-alerts",
            "/stock/expiry-thresholds",
            "/stock/allocations/open",
            "/stock/allocations/new",
            "/stock/arrivals/new",
            "/stock/productions/new",
            "/stock/stocktakes/new",
            "/product-plans",
            "/sales-responses",
            "/ec-orders",
            "/ec-product-mappings",
            "/ec-customers",
            "/users",
            "/users/new",
            "/permissions",
            "/audit-logs");

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void demoSettings(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
        // 手元のテストは HTTP で動かす（デモ環境は HTTPS の前段が受ける）。
        registry.add("server.servlet.session.cookie.secure", () -> "false");
    }

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void デモのシードで_専務が主な画面を開ける(Function<Playwright, BrowserType> browserType) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage()) {
            page.navigate(url("/login"));
            page.getByLabel("ログイン ID").fill("senmu");
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
            page.waitForURL(address -> !address.contains("/login"));

            List<String> 開けなかった画面 = 主な画面.stream()
                    .filter(パス -> Objects.requireNonNull(page.navigate(url(パス))).status() >= 400)
                    .toList();

            assertThat(開けなかった画面).isEmpty();
        }
    }

    private String url(String パス) {
        return "http://localhost:" + port + パス;
    }
}
