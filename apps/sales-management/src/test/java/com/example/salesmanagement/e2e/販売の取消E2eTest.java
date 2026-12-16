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
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.time.Clock;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 店舗スタッフが、タブレットの取消の画面で当日の販売を選び、理由を選んで取り消す（US-14）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 販売の取消E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }

    /** 画面を通らない準備なので、利用者を名乗って登録する。 */
    private String 商品を登録する() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            return 商品登録.登録する(
                    new 商品の内容(
                            new 商品名("取消の E2E 商品-" + UUID.randomUUID(), "よみ"),
                            new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                            new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                    new 単価(new 金額(800))).商品コード().値();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 販売を選び理由を選んで取り消すと取消済みになる(Function<Playwright, BrowserType> browserType) {
        String 番号 = 販売の仕込み.仕込む(jdbc, 商品を登録する(), LocalDateTime.now(時計));
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
            page.getByLabel("ログイン ID").fill("staff");
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
            page.waitForURL("**/retail-sales");

            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/retail-sales/cancel"));
            assertThat(page.getByLabel("日付")).hasCount(0);
            page.getByLabel("選ぶ " + 番号).click();
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("明細"))).isVisible();
            assertThat(page.getByText("仕込みの商品").last()).isVisible();
            assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("取り消す"))).isVisible();
            page.getByLabel("取消の理由").selectOption("入力の誤り");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("取り消す")).click();

            assertThat(page.getByRole(AriaRole.STATUS).first()).containsText("取り消しました");
            assertThat(page.getByRole(AriaRole.ROW).filter(new com.microsoft.playwright.Locator.FilterOptions()
                    .setHasText(番号))).containsText("取消済み");
        }
    }
}
