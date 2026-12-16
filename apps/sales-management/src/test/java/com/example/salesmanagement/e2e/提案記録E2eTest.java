package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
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

/** 店舗スタッフが、タブレットで提案と反応を記録し、あとから反応を追記する（US-16）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 提案記録E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 提案を記録し_履歴に出て_反応を追記できる(Function<Playwright, BrowserType> browserType) {
        String 名称 = "提案の E2E 商品-" + UUID.randomUUID();
        String 顧客 = 準備する(名称);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            ログインする(page);

            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/customers/" + 顧客));
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("提案を記録する")).click();
            page.waitForURL("**/proposals?customer=" + 顧客);
            page.getByLabel("商品 1").selectOption(new com.microsoft.playwright.options.SelectOption().setLabel(名称));
            page.getByLabel("調理法（定型）").selectOption("焼く");
            page.getByLabel("喜んだ").check();
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("記録する")).click();

            assertThat(page.getByRole(AriaRole.STATUS).first()).containsText("を記録しました");
            assertThat(page.getByRole(AriaRole.TABLE)).containsText(名称);
            assertThat(page.getByRole(AriaRole.TABLE)).containsText("喜んだ");

            page.getByLabel("反応 ", new Page.GetByLabelOptions().setExact(false)).selectOption("ふつう");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("追記する")).click();

            assertThat(page.getByRole(AriaRole.STATUS).first()).containsText("に反応を追記しました");
            assertThat(page.getByRole(AriaRole.TABLE)).containsText("追記 1 回");
            assertThat(page.getByRole(AriaRole.TABLE)).containsText("ふつう");
        }
    }

    private void ログインする(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
        page.getByLabel("ログイン ID").fill("staff");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForURL("**/retail-sales");
    }

    /** 画面を通らない準備なので、利用者を名乗って登録する。顧客番号を返す。 */
    private String 準備する(String 商品の名称) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            商品登録.登録する(
                    new 商品の内容(
                            new 商品名(商品の名称, "よみ"),
                            new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                            new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                    new 単価(new 金額(800)));
            return 顧客登録.登録する(
                    new 顧客名("提案 E2E"),
                    new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8))))
                    .顧客番号().値();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
