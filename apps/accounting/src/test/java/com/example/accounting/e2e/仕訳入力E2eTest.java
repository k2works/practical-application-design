package com.example.accounting.e2e;

import static com.example.accounting.e2e.仕訳入力の操作.ボタン;
import static com.example.accounting.e2e.仕訳入力の操作.見出しを入れる;
import static com.example.accounting.e2e.仕訳入力の操作.行を入れる;
import static com.example.accounting.e2e.仕訳入力の操作.行を足して入れる;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ViewportSize;
import java.util.ArrayList;
import java.util.List;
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

/** 経理の PC とタブレットの寸法で、仕訳を入力して下書きに保存できる（US-08）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳入力E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final String 保存 = "保存（下書き）";
    private static final String 送り直す = "もう一度送る";
    private static final String API = "**/api/v1/journals";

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
        役割を変える("経理担当者");
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 区分を決算整理にすると_起票日が月の末日になる() {
        new 仕訳入力の操作(port, PASSWORD).開いて(Playwright::chromium, new ViewportSize(1280, 800), page -> {
            // 画面の準備ができると、明細の行が出る。
            assertThat(page.getByLabel("1 行目の税区分")).isVisible();
            var 区分 = page.getByLabel("区分", new Page.GetByLabelOptions().setExact(true));
            区分.selectOption("決算整理");
            assertThat(page.getByLabel("起票日")).hasValue("2027-04-30");

            page.getByLabel("起票日").fill("2027-05-10");
            区分.selectOption("通常");
            区分.selectOption("決算整理");
            assertThat(page.getByLabel("起票日")).hasValue("2027-05-31");
        });
    }

    @Test
    void 決算整理を保存して次の仕訳へ進むと_区分が決算整理のまま始まる() {
        PCで開いて(page -> {
            // 画面の準備ができると、明細の行が出る。
            assertThat(page.getByLabel("1 行目の税区分")).isVisible();
            page.getByLabel("区分", new Page.GetByLabelOptions().setExact(true)).selectOption("決算整理");
            page.getByLabel("摘要").fill("減価償却");
            行を入れる(page, 1, "借方", "11410", "100", "99");
            ボタン(page, 保存).click();
            ボタン(page, "次の仕訳を入力する").click();

            assertThat(page.getByLabel("区分", new Page.GetByLabelOptions().setExact(true))).hasValue("決算整理");
            assertThat(page.getByLabel("起票日")).hasValue("2027-04-30");
        });
    }

    @ParameterizedTest
    @MethodSource("端末")
    void 入力のたびに差額が変わり_一致した下書きを保存できる(
            Function<Playwright, BrowserType> browserType, int width, int height) {
        開いて(browserType, width, height, page -> {
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", "110,000", "99");
            行を足して入れる(page, 2, "貸方", "41110", "100000", "10");
            assertThat(page.getByLabel("借方合計")).hasText("110,000");
            assertThat(page.getByLabel("貸方合計")).hasText("100,000");
            assertThat(page.getByLabel("差額")).hasText("10,000");
            assertThat(page.getByText("差額あり（借方が多い）")).isVisible();

            行を足して入れる(page, 3, "貸方", "21510", "１００００", "99");
            assertThat(page.getByLabel("差額")).hasText("0");
            assertThat(page.getByText("差額あり")).isHidden();

            ボタン(page, "3 行目を削除").click();
            assertThat(page.getByLabel("差額")).hasText("10,000");
            行を足して入れる(page, 3, "貸方", "21510", "10000", "99");
            ボタン(page, "行を追加").click();

            ボタン(page, 保存).dblclick();
            assertThat(page.getByRole(AriaRole.STATUS).filter(含む("下書きを保存しました"))).isVisible();
            assertThat(page.getByText("この仕訳は確定できる状態です。")).isVisible();
            assertThat(page.getByLabel("摘要")).isDisabled();
            assertThat(件数("仕訳")).isEqualTo(1);
            assertThat(件数("仕訳貸借明細")).isEqualTo(3);
            次の仕訳へ進む(page);
        });
    }

    @Test
    void 下書きを直して保存し_複製は日付を空にし_削除は確認してから行う() {
        PCで開いて(page -> {
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", "100", "99");
            ボタン(page, 保存).click();
            page.getByRole(AriaRole.LINK, 名前("この下書きを直す")).click();

            String 修正の住所 = page.url();
            assertThat(page.getByLabel("起票日")).hasValue("2027-04-10");
            assertThat(page.getByLabel("1 行目の勘定科目")).hasValue("11410");
            page.getByLabel("1 行目の金額").fill("300");
            ボタン(page, 保存).click();
            assertThat(page.getByText("下書きを保存しました。")).isVisible();

            page.getByRole(AriaRole.LINK, 名前("複製して入力")).click();
            assertThat(page.getByLabel("起票日")).hasValue("");
            assertThat(page.getByLabel("1 行目の金額")).hasValue("300");
            page.navigate(修正の住所);
            ボタン(page, "削除する").click();
            assertThat(page.getByText("削除すると元に戻せません。")).isVisible();
            ボタン(page, "削除を実行する").click();
            assertThat(page.getByText("下書きを削除しました。")).isVisible();
        });
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"仕訳\"", Integer.class)).isZero();
    }

    private static Page.GetByRoleOptions 名前(String 名前) {
        return new Page.GetByRoleOptions().setName(名前);
    }

    @Test
    void 起票日を入れると_保存の前に記帳できるかが分かる() {
        PCで開いて(page -> {
            page.getByLabel("起票日").fill("2027-03-31");
            assertThat(page.getByText("2027-03-31 の会計期間がありません。")).isVisible();
            page.getByLabel("起票日").fill("2027-04-10");
            assertThat(page.getByText("記帳できる日付です。")).isVisible();
            assertThat(page.getByText("2027-03-31 の会計期間がありません。")).isHidden();
        });
    }

    @Test
    void 製品は収益と費用の科目だけで選べ_製品の税区分が入る() {
        仕訳の例.内訳のマスタを用意する(jdbcTemplate);
        jdbcTemplate.update("UPDATE \"製品マスタ\" SET \"既定の課税取引コード\" = '10' WHERE \"製品コード\" = 'P-001'");
        PCで開いて(page -> {
            page.getByLabel("1 行目の勘定科目").selectOption("11410");
            assertThat(page.getByLabel("1 行目の製品")).isDisabled();
            page.getByLabel("1 行目の勘定科目").selectOption("41110");
            page.getByLabel("1 行目の製品").selectOption("P-001");
            assertThat(page.getByLabel("1 行目の税区分")).hasValue("10");
            page.getByLabel("1 行目の勘定科目").selectOption("11410");
            assertThat(page.getByLabel("1 行目の製品")).hasValue("");
        });
    }

    /** 製品の既定の税区分は売上の行のもの。仕入や経費で選んだ税区分を、売上の区分に変えない。 */
    @Test
    void 費用の行で製品を選んでも_選んだ税区分は変わらない() {
        準備.費用の科目を足す();
        仕訳の例.内訳のマスタを用意する(jdbcTemplate);
        jdbcTemplate.update("UPDATE \"製品マスタ\" SET \"既定の課税取引コード\" = '10' WHERE \"製品コード\" = 'P-001'");
        PCで開いて(page -> {
            page.getByLabel("1 行目の勘定科目").selectOption("62100");
            page.getByLabel("1 行目の税区分").selectOption("11");
            assertThat(page.getByLabel("1 行目の製品").locator("option").first()).hasText("指定しない（共通費）");
            page.getByLabel("1 行目の製品").selectOption("P-001");
            assertThat(page.getByLabel("1 行目の税区分")).hasValue("11");
        });
    }

    @Test
    void 貸借が一致しなくても保存でき_確定できない理由が出る() {
        PCで開いて(page -> {
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "貸方", "41110", "100000", "10");
            assertThat(page.getByText("差額あり（貸方が多い）")).isVisible();
            ボタン(page, 保存).click();

            assertThat(page.getByText("貸借が一致していません。貸方が 100,000 円多くなっています。")).isVisible();
            assertThat(page.getByText("借方と貸方の明細を、合わせて 2 件以上入力してください。")).isVisible();
            assertThat(page.getByRole(AriaRole.LINK, 名前("この下書きを直す"))).isVisible();
            assertThat(件数("仕訳")).isEqualTo(1);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"110.000", "110.0", "1000円", "△500"})
    void 数字だけでない金額は_別の額に読み替えずに断る(String 金額) {
        PCで開いて(page -> {
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", 金額, "99");
            行を足して入れる(page, 2, "貸方", "41110", 金額, "10");
            ボタン(page, "保存して確定").click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("1 行目：金額を、数字だけで入力してください");
            assertThat(page.getByLabel("1 行目の金額")).hasValue(金額);
            assertThat(件数("仕訳")).isZero();
        });
    }

    @Test
    void 保存していない入力があるときだけ_画面を離れる前に確かめる() {
        PCで開いて(page -> {
            List<String> 確認 = new ArrayList<>();
            page.onDialog(dialog -> {
                確認.add(dialog.type());
                dialog.dismiss();
            });
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", "100", "99");
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("勘定科目")).click();
            page.waitForCondition(() -> !確認.isEmpty());
            assertThat(確認).containsExactly("beforeunload");
            assertThat(page.getByLabel("摘要")).hasValue("見本の売上");

            ボタン(page, 保存).click();
            次の仕訳へ進む(page);
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("勘定科目")).click();
            page.waitForURL("**/accounts");
            assertThat(確認).hasSize(1);
        });
    }

    @Test
    void 誤りは該当する欄に示し_直せば保存できる() {
        PCで開いて(page -> {
            見出しを入れる(page, "2027-03-31");
            行を入れる(page, 1, "借方", "11410", "100", "99");
            ボタン(page, "行を追加").click();
            行を足して入れる(page, 3, "貸方", "41110", "0", "10");
            ボタン(page, 保存).click();
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("2 行目：明細の金額は、1 円以上");
            assertThat(page.getByLabel("2 行目の貸借")).isFocused();

            page.getByLabel("2 行目の金額").fill("100");
            ボタン(page, 保存).click();
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("2027-03-31 の会計期間がありません。");
            assertThat(page.getByLabel("起票日")).isFocused();
            assertThat(page.getByLabel("起票日")).hasAttribute("aria-invalid", "true");

            page.getByLabel("起票日").fill("2027-04-01");
            ボタン(page, 保存).click();
            assertThat(page.getByText("この仕訳は確定できる状態です。")).isVisible();
            assertThat(page.getByRole(AriaRole.ALERT)).hasCount(0);
        });
    }

    @Test
    void 応答が届かなければ入力を残し_送り直しても1件だけ残る() {
        PCで開いて(page -> {
            page.route(API, route -> {
                route.fetch();
                route.abort();
            }, new Page.RouteOptions().setTimes(1));
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", "100", "99");
            ボタン(page, 保存).click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("保存できたか確認できません。");
            assertThat(page.getByLabel("摘要")).hasValue("見本の売上");
            assertThat(page.getByLabel("摘要")).isDisabled();
            assertThat(件数("仕訳")).isEqualTo(1);

            ボタン(page, 送り直す).click();
            assertThat(page.getByText("下書きを保存しました")).isVisible();
            assertThat(件数("仕訳")).isEqualTo(1);
        });
    }

    @Test
    void サーバーの誤りで結果が分からなければ_入力を変えさせず_送り直させる() {
        PCで開いて(page -> {
            page.route(API, route -> route.fulfill(new Route.FulfillOptions().setStatus(500)),
                    new Page.RouteOptions().setTimes(2));
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", "100", "99");
            ボタン(page, 保存).click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("保存できたか確認できません。");
            assertThat(page.getByLabel("摘要")).isDisabled();
            assertThat(ボタン(page, 保存)).isHidden();
            assertThat(件数("仕訳")).isZero();
            assertThat(ボタン(page, "次の仕訳を入力する")).isHidden();
            ボタン(page, 送り直す).click();
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("続くときは、システムの管理者に連絡してください。");
            assertThat(ボタン(page, "次の仕訳を入力する")).isVisible();
            ボタン(page, 送り直す).click();
            assertThat(page.getByText("下書きを保存しました")).isVisible();
            assertThat(件数("仕訳")).isEqualTo(1);
        });
    }

    @Test
    void 送り直した要求が前の保存と食い違えば_次の仕訳へ進ませる() {
        PCで開いて(page -> {
            page.route(API, route -> route.fulfill(new Route.FulfillOptions().setStatus(409)
                    .setContentType("application/problem+json")
                    .setBody("{\"code\":\"REQUEST_ID_CONFLICT\",\"detail\":\"前の保存と内容が違います。\"}")));
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", "100", "99");
            ボタン(page, 保存).click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("前の保存と内容が違います。");
            assertThat(ボタン(page, 保存)).isHidden();
            assertThat(ボタン(page, "次の仕訳を入力する")).isVisible();
        });
    }

    @Test
    void ログインの期限が切れても入力は残り_別のタブでログインすれば保存できる() {
        PCで開いて(page -> {
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", "100", "99");
            page.context().clearCookies();
            ボタン(page, 保存).click();
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("ログインの期限が切れました。");
            assertThat(件数("仕訳")).isZero();

            Page 別のタブ = page.context().waitForPage(() -> page.getByRole(AriaRole.LINK,
                    new Page.GetByRoleOptions().setName("別のタブでログイン")).click());
            new 仕訳入力の操作(port, PASSWORD).ログインする(別のタブ);
            assertThat(別のタブ.getByLabel("起票日")).isVisible();
            assertThat(page.getByLabel("起票日")).hasValue("2027-04-10");
            assertThat(件数("仕訳")).as("自動では保存しない").isZero();
            ボタン(page, 保存).click();
            assertThat(page.getByText("下書きを保存しました")).isVisible();
            assertThat(件数("仕訳")).isEqualTo(1);
        });
    }

    /** 入力の途中で役割が変わると、ログインし直しても保存できない。理由を分けて示す。 */
    @Test
    void 権限がないときは_ログイン切れと分けて示し入力を残す() {
        PCで開いて(page -> {
            見出しを入れる(page, "2027-04-10");
            行を入れる(page, 1, "借方", "11410", "100", "99");
            役割を変える("税理士");
            ボタン(page, 保存).click();
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("この操作を行う権限がありません。");
            assertThat(page.getByLabel("起票日")).hasValue("2027-04-10");

            page.navigate("http://localhost:" + port + "/accounts");
            assertThat(page.getByRole(AriaRole.HEADING)).hasText("この操作を行う権限がありません");
            assertThat(page.getByRole(AriaRole.NAVIGATION).getByRole(AriaRole.LINK))
                    .hasText(new String[] {"仕訳一覧", "試算表", "総勘定元帳", "財務諸表"});
        });
        assertThat(件数("仕訳")).isZero();
    }

    private void 役割を変える(String 役割) {
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"役割\" = ? WHERE \"ログインID\" = 'keiri'", 役割);
    }

    @Test
    void キーボードだけで明細を入れて保存できる() {
        PCで開いて(page -> {
            見出しを入れる(page, "2027-04-10");
            // キーは欄を待たずに届くので、行の用意が済んでから始める。
            assertThat(page.getByLabel("1 行目の貸借")).isVisible();
            page.getByLabel("摘要").focus();
            キーで行を入れる(page, "ArrowDown", 1, "100", 1);
            page.keyboard().press("Shift+Tab");
            page.keyboard().press("Enter");
            assertThat(page.getByLabel("2 行目の貸借")).isFocused();
            page.keyboard().press("Shift+Tab");
            キーで行を入れる(page, "ArrowDown ArrowDown", 3, "100", 2);
            assertThat(page.getByLabel("差額")).hasText("0");
            // 税区分の後は、取引先、製品、行の削除、行を追加、保存の順。
            押す(page, "Tab", 5);
            assertThat(ボタン(page, 保存)).isFocused();
            page.keyboard().press("Enter");
            assertThat(page.getByText("この仕訳は確定できる状態です。")).isVisible();
            assertThat(ボタン(page, "次の仕訳を入力する")).isFocused();
        });
    }

    private static void 次の仕訳へ進む(Page page) {
        ボタン(page, "次の仕訳を入力する").click();
        assertThat(page.getByLabel("摘要")).isEnabled();
        assertThat(page.getByLabel("摘要")).hasValue("");
    }

    /** 今いる欄の次から、貸借、科目、金額、税区分の順に、キーだけで入れる。最後は税区分の欄にいる。 */
    private static void キーで行を入れる(Page page, String 貸借のキー, int 科目の位置, String 金額, int 税区分の位置) {
        page.keyboard().press("Tab");
        Stream.of(貸借のキー.split(" ")).forEach(page.keyboard()::press);
        page.keyboard().press("Tab");
        押す(page, "ArrowDown", 科目の位置);
        page.keyboard().press("Tab");
        page.keyboard().type(金額);
        page.keyboard().press("Tab");
        押す(page, "ArrowDown", 税区分の位置);
    }

    private static void 押す(Page page, String キー, int 回数) {
        Stream.generate(() -> キー).limit(回数).forEach(page.keyboard()::press);
    }

    private void PCで開いて(Consumer<Page> 操作) {
        開いて(Playwright::chromium, 1280, 800, 操作);
    }

    private void 開いて(Function<Playwright, BrowserType> browserType, int width, int height, Consumer<Page> 操作) {
        new 仕訳入力の操作(port, PASSWORD).開いて(browserType, new ViewportSize(width, height), 操作);
    }

    private static Locator.FilterOptions 含む(String 文) {
        return new Locator.FilterOptions().setHasText(文);
    }

    private Integer 件数(String 表) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"" + 表 + "\"", Integer.class);
    }
}
