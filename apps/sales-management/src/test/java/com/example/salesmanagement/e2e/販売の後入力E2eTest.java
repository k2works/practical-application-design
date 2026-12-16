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

/** 店舗スタッフが、タブレットの後入力の画面で、紙の控えを入力して記録する（US-47）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 販売の後入力E2eTest {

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
                            new 商品名("後入力の E2E 商品-" + UUID.randomUUID(), "よみ"),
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
    void 控えを入力して記録すると完了が表示され_同じ控えは重複として断られる(Function<Playwright, BrowserType> browserType) {
        String 商品 = 商品を登録する();
        String 控え = "R-" + UUID.randomUUID().toString().substring(0, 8);
        String 日時 = LocalDateTime.now(時計).minusDays(1).withHour(15).withMinute(30).withSecond(0).withNano(0).toString();
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
            page.getByLabel("ログイン ID").fill("staff");
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
            page.waitForURL("**/retail-sales");

            入力する(page, 商品, 控え, 日時);

            assertThat(page.getByRole(AriaRole.STATUS).first()).containsText("を記録しました");

            入力する(page, 商品, 控え, 日時);

            assertThat(page.getByRole(AriaRole.ALERT).first()).containsText("この控え番号はすでに入力されています");
            assertThat(page.getByLabel("控えの番号（なければ空のまま）")).hasValue(控え);
        }
    }

    private void 入力する(Page page, String 商品, String 控え, String 日時) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/retail-sales/backfill"));
        page.getByLabel("販売の日時").fill(日時);
        page.getByLabel("控えの番号（なければ空のまま）").fill(控え);
        page.getByLabel("商品 1").selectOption(商品);
        page.getByLabel("数量 1").fill("1");
        page.getByLabel("金額 1").fill("1980");
        page.getByLabel("控えの合計", new Page.GetByLabelOptions().setExact(false)).fill("1980");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("記録する")).click();
    }
}
