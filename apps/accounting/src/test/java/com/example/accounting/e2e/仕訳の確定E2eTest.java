package com.example.accounting.e2e;

import static com.example.accounting.e2e.仕訳入力の操作.ボタン;
import static com.example.accounting.e2e.仕訳入力の操作.行を入れる;
import static com.example.accounting.e2e.仕訳入力の操作.行を足して入れる;
import static com.example.accounting.e2e.仕訳入力の操作.見出しを入れる;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ViewportSize;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 仕訳入力の画面から確定する。通信が切れても、二重に確定しない（US-10）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳の確定E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final String 保存して確定 = "保存して確定";
    private static final String 確定する = "確定する";
    private static final String 送り直す = "もう一度送る";
    private static final String 確定の表示 = "仕訳 J-2027-000001 を確定しました。";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> PASSWORD);
    }

    static Stream<Arguments> 端末() {
        return Stream.of(
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("Chromium", Playwright::chromium), 1280, 800),
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("WebKit", Playwright::webkit), 1024, 768));
    }

    @BeforeEach
    void 用意する() {
        準備.用意する();
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @ParameterizedTest
    @MethodSource("端末")
    void 保存して確定すると_仕訳番号が出る_二度押しても1件だけ(
            Function<Playwright, BrowserType> browserType, int width, int height) {
        new 仕訳入力の操作(port, PASSWORD).開いて(browserType, new ViewportSize(width, height), page -> {
            一致した仕訳を入れる(page);
            ボタン(page, 保存して確定).dblclick();

            assertThat(page.getByText(確定の表示)).isVisible();
            assertThat(page.getByLabel("仕訳番号")).hasText("J-2027-000001");
            assertThat(page.getByText("確定した仕訳は、変更も削除もできません。")).isVisible();
            assertThat(page.getByLabel("摘要")).isDisabled();
            assertThat(ボタン(page, 確定する)).isHidden();
            一件だけ確定した();

            ボタン(page, "次の仕訳を入力する").click();
            assertThat(page.getByLabel("摘要")).isEnabled();
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"**/api/v1/journals", "**/api/v1/journals/*/confirm"})
    void 保存か確定の応答が届かなくても_送り直せば1件だけ確定する(String 届かない応答) {
        PCで開いて(page -> {
            page.route(届かない応答, route -> {
                route.fetch();
                route.abort();
            }, new Page.RouteOptions().setTimes(1));
            一致した仕訳を入れる(page);
            ボタン(page, 保存して確定).click();
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("できたか確認できません。");
            assertThat(page.getByLabel("摘要")).isDisabled();

            ボタン(page, 送り直す).click();
            assertThat(page.getByText(確定の表示)).isVisible();
            assertThat(page.getByRole(AriaRole.ALERT)).hasCount(0);
            一件だけ確定した();
        });
    }

    @Test
    void 確定できない仕訳は_下書きに残して理由を示す() {
        PCで開いて(page -> {
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", "110000", "99");
            行を足して入れる(page, 2, "貸方", "41110", "100000", "10");
            ボタン(page, 保存して確定).click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("確定していません。");
            assertThat(ボタン(page, 確定する)).isDisabled();
            assertThat(ボタン(page, 確定する)).hasAccessibleDescription("貸借が一致していません。借方が 10,000 円多くなっています。");
            assertThat(確定した件数()).isZero();
            assertThat(借方の残高()).isZero();
        });
    }

    @Test
    void 保存した後にほかの人が直せば_理由と開き直すリンクを出して確定しない() {
        PCで開いて(page -> {
            一致した仕訳を入れる(page);
            ボタン(page, "保存（下書き）").click();
            assertThat(ボタン(page, 確定する)).isEnabled();
            jdbcTemplate.update("UPDATE \"仕訳\" SET \"バージョン\" = \"バージョン\" + 1");
            ボタン(page, 確定する).click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("ほかの人が直しました。開き直して確かめてください。");
            assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("今の内容を読み込む"))).isVisible();
            assertThat(確定した件数()).isZero();
        });
    }

    @Test
    void 保存した後に期間が締まれば_理由を示し下書きのまま残す() {
        PCで開いて(page -> {
            一致した仕訳を入れる(page);
            ボタン(page, "保存（下書き）").click();
            assertThat(ボタン(page, 確定する)).isEnabled();
            jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = '締め済' WHERE \"月度\" = 1");
            ボタン(page, 確定する).click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("2027-04-10 の会計期間は「締め済」です。");
            assertThat(page.getByText("下書きを保存しました")).isVisible();
            assertThat(確定した件数()).isZero();
        });
    }

    @Test
    void 確定のときにログインが切れていても_ログインし直せば確定できる() {
        PCで開いて(page -> {
            一致した仕訳を入れる(page);
            ボタン(page, "保存（下書き）").click();
            assertThat(ボタン(page, 確定する)).isEnabled();
            page.context().clearCookies();
            ボタン(page, 確定する).click();
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("ログインの期限が切れました。");

            Page 別のタブ = page.context().waitForPage(() -> page.getByRole(AriaRole.LINK,
                    new Page.GetByRoleOptions().setName("別のタブでログイン")).click());
            new 仕訳入力の操作(port, PASSWORD).ログインする(別のタブ);
            assertThat(別のタブ.getByLabel("起票日")).isVisible();
            assertThat(page.getByText(確定の表示)).not().isVisible();
            ボタン(page, 確定する).click();
            assertThat(page.getByText(確定の表示)).isVisible();
            一件だけ確定した();
        });
    }

    private void PCで開いて(Consumer<Page> 操作) {
        new 仕訳入力の操作(port, PASSWORD).開いて(Playwright::chromium, new ViewportSize(1280, 800), 操作);
    }

    private static void 一致した仕訳を入れる(Page page) {
        見出しを入れる(page, "2027-04-10");
        行を入れる(page, 1, "借方", "11410", "110000", "99");
        行を足して入れる(page, 2, "貸方", "41110", "100000", "10");
        行を足して入れる(page, 3, "貸方", "21510", "10000", "99");
    }

    private void 一件だけ確定した() {
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"仕訳\"", Integer.class)).isEqualTo(1);
        assertThat(確定した件数()).isEqualTo(1);
        assertThat(借方の残高()).isEqualTo(110_000);
    }

    private Integer 確定した件数() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM \"仕訳\" WHERE \"仕訳状態\" = '確定'", Integer.class);
    }

    private Integer 借方の残高() {
        return jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(\"借方金額\"), 0) FROM \"月次勘定科目残高\"", Integer.class);
    }
}
