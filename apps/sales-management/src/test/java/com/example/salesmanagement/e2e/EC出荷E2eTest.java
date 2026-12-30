package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.application.EC商品対応の登録;
import com.example.salesmanagement.ecorder.application.EC顧客の統合;
import com.example.salesmanagement.ecorder.application.EC注文の取込;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.必要な商品の一覧;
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
import java.util.function.Supplier;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** EC 担当が、タブレットの幅で、顧客を結んだ EC 注文を選んで引き当て、出荷を指示し、梱包一覧に載せる（US-38）。在庫の窓口は差し替える。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class EC出荷E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC注文の引当 引当;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC出荷の記録 出荷;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC注文のキャンセル キャンセル;

    @MockitoBean
    private 在庫の引当の窓口 窓口;

    @MockitoBean
    private com.example.salesmanagement.shared.売上の計上の窓口 売上;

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
    void 注文を選んで引き当て_出荷を指示すると_梱包一覧に載る(Function<Playwright, BrowserType> browserType) {
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString()))
                .thenAnswer(呼び出し -> new 引当番号の一覧(List.of("AL-" + Integer.toHexString(呼び出し.getArgument(2).hashCode()))));
        EC注文番号 番号 = 準備する(this::結んだ注文を作る);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(768, 1024))) {
            page.setDefaultTimeout(5_000);
            ログインする(page);

            page.getByRole(AriaRole.NAVIGATION).getByRole(AriaRole.LINK,
                    new Locator.GetByRoleOptions().setName("EC 出荷").setExact(true)).click();
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("EC 出荷").setExact(true)))
                    .isVisible();
            page.getByLabel(番号.値() + "を選ぶ").check();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("引き当てる").setExact(true)).click();
            assertThat(page.locator("#results")).containsText(番号.値() + "：引当済");

            page.locator("#allocated tr", new Page.LocatorOptions().setHasText(番号.値()))
                    .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("出荷を指示する")).click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("出荷を指示しました");
            assertThat(page.locator("#packing")).containsText(番号.値());
        }
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 注文を選ばずに引き当てると_メッセージで返る(Function<Playwright, BrowserType> browserType) {
        EC注文番号 番号 = 準備する(this::結んだ注文を作る);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(768, 1024))) {
            page.setDefaultTimeout(5_000);
            ログインする(page);
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/ec-shipments"));
            assertThat(page.getByLabel(番号.値() + "を選ぶ")).isVisible();

            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("引き当てる").setExact(true)).click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("引き当てる注文を選んでください");
        }
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 人が対応する注文を対応済みにすると_欄から消える(Function<Playwright, BrowserType> browserType) {
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString()))
                .thenAnswer(呼び出し -> new 引当番号の一覧(List.of("AL-" + Integer.toHexString(呼び出し.getArgument(2).hashCode()))));
        EC注文番号 番号 = 準備する(this::出荷後にキャンセルが来た注文を作る);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(768, 1024))) {
            page.setDefaultTimeout(5_000);
            ログインする(page);
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/ec-shipments"));
            assertThat(page.locator("#manual")).containsText(番号.値());

            page.locator("#manual tr", new Page.LocatorOptions().setHasText(番号.値()))
                    .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("対応済みにする（確認へ）")).click();
            assertThat(page.locator("#handled-target")).containsText(番号.値());
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("対応済みにする")).click();

            assertThat(page.getByRole(AriaRole.STATUS)).containsText("対応済みにしました");
            assertThat(page.locator("#manual tr", new Page.LocatorOptions().setHasText(番号.値()))).hasCount(0);
        }
    }

    private EC注文番号 出荷後にキャンセルが来た注文を作る() {
        EC注文番号 番号 = 結んだ注文を作る();
        引当.引き当てる(番号);
        引当.出荷を指示する(番号);
        String 配送 = "TRK-" + UUID.randomUUID().toString().substring(0, 8);
        出荷.出荷する(番号, new com.example.salesmanagement.ecorder.domain.配送番号(配送));
        キャンセル.取り消す(番号);
        return 番号;
    }

    private EC注文番号 結んだ注文を作る() {
        String 商品 = "SKU-" + UUID.randomUUID();
        対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001"));
        EC注文番号 番号 = new EC注文番号("EC-E2E-" + UUID.randomUUID());
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る("見本 E2E", "e2e-ship@example.com", 電話, true), List.of(EC注文明細.作る(商品, 1, 500))));
        String 既存の電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        統合.統合する(番号,
                顧客登録.登録する(new 顧客名("既存 太郎"), new 顧客識別(new 電話番号(既存の電話), null)).顧客番号());
        return 番号;
    }

    private <T> T 準備する(Supplier<T> 処理) {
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
