package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.application.EC商品対応の登録;
import com.example.salesmanagement.ecorder.application.EC注文の取込;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.顧客番号;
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
import java.util.concurrent.ThreadLocalRandom;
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

/** EC 担当が、タブレットの幅で、EC 注文の顧客を候補の顧客に統合し、解除し、誤りはメッセージで返る（US-37）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class EC顧客統合E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
    }

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    private static void 手入力で相手を確かめる(Page page, 顧客番号 既存) {
        page.getByLabel("顧客番号を入れて相手を確かめる").fill("CST999999");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("相手を確かめる").setExact(true)).click();
        assertThat(page.getByRole(AriaRole.ALERT)).containsText("顧客が見つかりません");
        page.getByLabel("顧客番号を入れて相手を確かめる").fill(既存.値());
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("相手を確かめる").setExact(true)).click();
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("統合する相手の確認")))
                .isVisible();
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 候補の顧客に統合し_解除し_誤りはメッセージで返る(Function<Playwright, BrowserType> browserType) {
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        顧客番号 既存 = 準備する(() -> 顧客登録.登録する(new 顧客名("既存 太郎"), new 顧客識別(new 電話番号(電話), null)).顧客番号());
        EC注文番号 番号 = 準備する(() -> 取込済の注文を作る(電話));
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(768, 1024))) {
            page.setDefaultTimeout(5_000);
            ログインする(page);

            page.getByRole(AriaRole.NAVIGATION).getByRole(AriaRole.LINK,
                    new Locator.GetByRoleOptions().setName("顧客統合").setExact(true)).click();
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(番号.値())).click();
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("顧客統合の詳細"))).isVisible();
            assertThat(page.locator("#candidates")).containsText(既存.値());
            assertThat(page.locator("#candidates")).containsText("-****-");

            手入力で相手を確かめる(page, 既存);

            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("この顧客に統合する")).click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("統合しました");
            assertThat(page.locator("#matched")).containsText(既存.値());

            page.locator("textarea[name=reason]").fill("取り違えたため");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("統合を解除する")).click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("統合を解除しました");
            assertThat(page.locator("#order")).containsText("取込済");
        }
    }

    private EC注文番号 取込済の注文を作る(String 電話) {
        String 商品 = "SKU-" + UUID.randomUUID();
        対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001"));
        EC注文番号 番号 = new EC注文番号("EC-E2E-" + UUID.randomUUID());
        取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る("見本 E2E", "e2e-match@example.com", 電話, true), List.of(EC注文明細.作る(商品, 1, 500))));
        return 番号;
    }

    private <T> T 準備する(java.util.function.Supplier<T> 処理) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            return 処理.get();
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
