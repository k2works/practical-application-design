package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** タブレットの大きさで、登録した商品を検索して販売する（US-04、US-11）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 店頭販売E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
    }

    static Stream<Named<Function<Playwright, BrowserType>>> browsers() {
        return Stream.of(
                Named.of("Chromium", Playwright::chromium),
                Named.of("WebKit", Playwright::webkit));
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 商品を検索して2個を確定する(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, page -> {
            String 商品名 = 商品を登録して明細に2個加える(page);
            int 記録の前 = 販売の件数();
            assertThat(page.locator("#total")).hasText("2,592 円");

            ボタン(page, "確定する").click();

            assertThat(page.locator("#completed")).containsText("販売を記録しました");
            assertThat(page.locator("#sale-number")).containsText("TS-");
            assertThat(page.locator("#propose")).isHidden();
            assertThat(販売の件数()).isEqualTo(記録の前 + 1);
            ボタン(page, "次の販売へ").click();
            assertThat(page.locator("#lines")).not().containsText(商品名);
        });
    }

    /** 顧客の画面で顧客を選んで戻っても、入力中の明細は残り、顧客と支払手段つきで記録される（US-13）。 */
    @ParameterizedTest
    @MethodSource("browsers")
    void 顧客を選んで戻っても明細が残り顧客つきで確定できる(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, page -> {
            String 商品名 = 商品を登録して明細に2個加える(page);
            String 顧客番号 = 顧客を登録する(page);
            page.navigate("http://localhost:" + port + "/customers/" + 顧客番号);
            ボタン(page, "この顧客で販売する").click();
            page.waitForURL("**/retail-sales");

            assertThat(page.locator("#lines")).containsText(商品名);
            assertThat(page.locator("#customer-name")).containsText(顧客番号);
            assertThat(page.locator("#customer-name")).not().containsText("様");
            assertThat(page.locator("#total")).hasText("2,592 円");
            assertThat(page.getByLabel("商品を探す")).hasValue("");
            page.getByLabel("支払手段").selectOption("キャッシュレス");
            ボタン(page, "確定する").click();

            // 非表示の要素にも文字はあるので、表示されるまで待ってから記録を確かめる。
            assertThat(page.locator("#completed")).isVisible();
            assertThat(page.locator("#completed")).containsText("販売を記録しました");
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT count(*) FROM \"店頭販売データ\" WHERE \"顧客コード\" = ?"
                            + " AND CAST(\"支払手段\" AS VARCHAR) = 'キャッシュレス'",
                    Integer.class, 顧客番号)).isEqualTo(1);
            assertThat(page.locator("#propose")).hasAttribute("href", java.util.regex.Pattern.compile(
                    "/proposals\\?customer=" + 顧客番号 + "&sale=TS-.+"));
            ボタン(page, "次の販売へ").click();
            assertThat(page.locator("#customer-name")).hasText("匿名");
        });
    }

    private String 顧客を登録する(Page page) {
        String 電話 = "090" + String.format("%08d", Math.abs(UUID.randomUUID().getLeastSignificantBits()) % 100_000_000L);
        page.navigate("http://localhost:" + port + "/customers/new");
        page.getByLabel("氏名").fill("E2E 紐づけ " + UUID.randomUUID().toString().substring(0, 6));
        page.getByLabel("電話番号").fill(電話);
        ボタン(page, "登録する").click();
        String 状態 = page.getByRole(AriaRole.STATUS).first().innerText();
        return 状態.replaceAll("(?s).*(CST\\d+).*", "$1");
    }

    /** 区分をタップすると、名称を入れなくても、その区分の商品が出る（US-04）。 */
    @ParameterizedTest
    @MethodSource("browsers")
    void 区分をタップして商品を選ぶ(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, page -> {
            String 商品名 = "E2E 区分 " + UUID.randomUUID().toString().substring(0, 8);
            専務が商品を登録する(Objects.requireNonNull(page.context().browser()), 商品名);
            page.navigate("http://localhost:" + port + "/retail-sales");

            ボタン(page, "加工品").click();
            assertThat(page.locator("#candidates button").filter(
                    new com.microsoft.playwright.Locator.FilterOptions().setHasText(商品名))).hasCount(1);
            assertThat(ボタン(page, "加工品")).hasAttribute("aria-pressed", "true");

            ボタン(page, "総菜").click();
            assertThat(page.locator("#candidates button").filter(
                    new com.microsoft.playwright.Locator.FilterOptions().setHasText(商品名))).hasCount(0);

            ボタン(page, "すべて").click();
            // 名称を入れなくても、よく売れる順の商品が出る。
            assertThat(page.locator("#candidates button").filter(
                    new com.microsoft.playwright.Locator.FilterOptions().setHasText(商品名))).hasCount(1);
            page.getByLabel("商品を探す").fill(商品名);
            assertThat(page.locator("#candidates button")).hasCount(1);
        });
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 中断すると記録が残らない(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, page -> {
            String 商品名 = 商品を登録して明細に2個加える(page);
            int 記録の前 = 販売の件数();

            page.reload();
            assertThat(page.locator("#lines")).containsText(商品名);
            ボタン(page, "中断する").click();
            ボタン(page, "販売を続ける").click();
            assertThat(page.locator("#lines")).containsText(商品名);
            ボタン(page, "中断する").click();
            ボタン(page, "明細を破棄する").click();

            assertThat(page.locator("#lines")).not().containsText(商品名);
            assertThat(販売の件数()).isEqualTo(記録の前);
        });
    }

    /** サーバーは記録したが、応答が端末に届かない場合（US-11）。 */
    @ParameterizedTest
    @MethodSource("browsers")
    void 確定の応答が届かなくても再送で二重に記録しない(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, page -> {
            String 商品名 = 商品を登録して明細に2個加える(page);
            int 記録の前 = 販売の件数();
            page.route("**/api/v1/retail-sales", route -> {
                route.fetch();
                route.abort();
            });

            ボタン(page, "確定する").click();

            assertThat(page.locator("#pending")).containsText("記録できたか確認できません");
            assertThat(ボタン(page, "中断する")).isDisabled();
            page.reload();
            assertThat(page.locator("#lines")).containsText(商品名);
            assertThat(page.locator("#pending")).containsText("記録できたか確認できません");

            page.unroute("**/api/v1/retail-sales");
            ボタン(page, "もう一度送る").click();

            assertThat(page.locator("#completed")).containsText("販売を記録しました");
            assertThat(販売の件数()).isEqualTo(記録の前 + 1);
        });
    }

    /** 金額を確かめられないときに、前の合計をお客様に伝えないようにする。 */
    @ParameterizedTest
    @MethodSource("browsers")
    void 金額を確かめられないときは合計を出さず計算し直せる(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, page -> {
            String 商品名 = 商品を登録して明細に2個加える(page);
            assertThat(page.locator("#total")).hasText("2,592 円");
            page.route("**/api/v1/retail-sales/preview", com.microsoft.playwright.Route::abort);

            ボタン(page, "削除").click();

            assertThat(page.locator("#total")).hasText("—");
            assertThat(ボタン(page, "確定する")).isDisabled();
            page.unroute("**/api/v1/retail-sales/preview");
            ボタン(page, "もう一度計算する").click();
            assertThat(page.locator("#total")).hasText("0 円");
            assertThat(page.locator("#lines")).not().containsText(商品名);
        });
    }

    /** 同じ確定要求が別の内容で記録済みの場合に、二重に記録させない。 */
    @ParameterizedTest
    @MethodSource("browsers")
    void 内容が違う記録済みの販売は番号を示して再送させない(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, page -> {
            商品を登録して明細に2個加える(page);
            com.microsoft.playwright.Route.FulfillOptions 内容違い = new com.microsoft.playwright.Route.FulfillOptions()
                    .setStatus(409)
                    .setContentType("application/problem+json")
                    .setBody("{\"code\":\"REQUEST_CONTENT_MISMATCH\",\"saleNumber\":\"TS-20270209-0009\"}");
            page.route("**/api/v1/retail-sales", route -> route.fulfill(内容違い));

            ボタン(page, "確定する").click();

            assertThat(page.getByRole(com.microsoft.playwright.options.AriaRole.ALERT))
                    .containsText("TS-20270209-0009 としてすでに記録されています");
            assertThat(ボタン(page, "確定する")).isHidden();
            ボタン(page, "次の販売へ").click();
            assertThat(page.locator("#total")).hasText("0 円");
        });
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 確定の送信中は画面に示して操作を止める(Function<Playwright, BrowserType> browserType) {
        操作する(browserType, page -> {
            商品を登録して明細に2個加える(page);
            List<com.microsoft.playwright.Route> 保留 = new ArrayList<>();
            page.route("**/api/v1/retail-sales", 保留::add);

            ボタン(page, "確定する").click();

            assertThat(page.locator("#sending")).containsText("記録しています");
            assertThat(ボタン(page, "中断する")).isDisabled();
            保留.get(0).resume();
            assertThat(page.locator("#completed")).containsText("販売を記録しました");
            assertThat(page.locator("#sending")).isHidden();
        });
    }

    private void 操作する(Function<Playwright, BrowserType> browserType, Consumer<Page> 操作) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            ログインする(page, "staff");
            操作.accept(page);
        }
    }

    private String 商品を登録して明細に2個加える(Page page) {
        String 商品名 = "E2E ハム " + UUID.randomUUID().toString().substring(0, 8);
        専務が商品を登録する(Objects.requireNonNull(page.context().browser()), 商品名);

        page.navigate("http://localhost:" + port + "/retail-sales");
        page.getByLabel("商品を探す").fill(商品名);
        com.microsoft.playwright.Locator 候補 = page.locator("#candidates button")
                .filter(new com.microsoft.playwright.Locator.FilterOptions().setHasText(商品名));
        assertThat(候補).containsText("税抜");
        候補.click();
        page.getByLabel("個数").fill("2");
        ボタン(page, "明細に加える").click();
        assertThat(page.locator("#lines")).containsText(商品名);
        // 次の商品を続けて入力できるように、検索と選択は空に戻る。
        assertThat(page.getByLabel("商品を探す")).hasValue("");
        assertThat(page.locator("#candidates button")).hasCount(0);
        assertThat(ボタン(page, "明細に加える")).isDisabled();
        return 商品名;
    }

    private void ログインする(Page page, String loginId) {
        page.navigate("http://localhost:" + port + "/login");
        page.getByLabel("ログイン ID").fill(loginId);
        page.getByLabel("パスワード").fill(PASSWORD);
        ボタン(page, "ログイン").click();
        page.waitForURL("**/retail-sales");
    }

    /** 商品の登録は専務の操作なので、店舗の端末とは別の画面で行う。 */
    private void 専務が商品を登録する(Browser browser, String 商品名) {
        try (Page page = browser.newPage()) {
            ログインする(page, "senmu");
            page.navigate("http://localhost:" + port + "/products/new");
            page.getByLabel("商品名", new Page.GetByLabelOptions().setExact(true)).fill(商品名);
            page.getByLabel("商品名の読み").fill("はむ");
            page.getByLabel("直営小売の単価").fill("1200");
            ボタン(page, "登録する").click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("登録しました");
        }
    }

    private static com.microsoft.playwright.Locator ボタン(Page page, String 名前) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true));
    }

    private int 販売の件数() {
        return Objects.requireNonNull(
                jdbcTemplate.queryForObject("SELECT count(*) FROM \"店頭販売データ\"", Integer.class));
    }
}
