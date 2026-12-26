package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.salesmanagement.ecorder.application.EC注文の取込;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.time.LocalDateTime;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 専務が、タブレットの幅で、保留の EC 注文を見つけ、EC 商品の対応を登録して、取込済にする（US-36）。誤りはメッセージで返る。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class EC注文E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private EC注文の取込 取込;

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
    void 保留の注文を見つけ_対応を登録して_取込済にする(Function<Playwright, BrowserType> browserType) {
        String EC商品 = "E2E-SKU-" + UUID.randomUUID().toString().substring(0, 8);
        EC注文番号 番号 = 保留の注文を受ける(EC商品);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(768, 1024))) {
            page.setDefaultTimeout(5_000);
            ログインする(page);

            メニューを開く(page, "EC 注文");
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName(番号.値()))).containsText("保留");

            メニューを開く(page, "EC 商品の対応");
            assertThat(page.locator("#unmapped")).containsText(EC商品);

            page.getByLabel("EC 商品コード").fill(EC商品);
            page.getByLabel("自社の商品コード").fill("NOPE-0000");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("登録する")).click();
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("商品が見つかりません");

            page.getByLabel("自社の商品コード").fill("PD000001");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("登録する")).click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("1 件の注文を取り込みました");
            assertThat(page.locator("#mappings")).containsText(EC商品);

            メニューを開く(page, "EC 注文");
            assertThat(page.getByRole(AriaRole.ROW, new Page.GetByRoleOptions().setName(番号.値()))).containsText("取込済");
        }
    }

    private EC注文番号 保留の注文を受ける(String EC商品) {
        EC注文番号 番号 = new EC注文番号("EC-E2E-" + UUID.randomUUID());
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("ec-receiver", "n/a", List.of()));
        try {
            取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                    EC顧客.作る("見本 E2E", "e2e@example.com", "090-0000-0000", true),
                    List.of(EC注文明細.作る(EC商品, 1, 500))));
        } finally {
            SecurityContextHolder.clearContext();
        }
        return 番号;
    }

    private void メニューを開く(Page page, String 名前) {
        page.getByRole(AriaRole.NAVIGATION).getByRole(AriaRole.LINK,
                new Locator.GetByRoleOptions().setName(名前).setExact(true)).click();
    }

    private void ログインする(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
        page.getByLabel("ログイン ID").fill("senmu");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForURL("**/retail-sales");
    }
}
