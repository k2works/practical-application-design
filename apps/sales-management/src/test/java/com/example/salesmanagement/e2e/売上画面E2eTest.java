package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.io.IOException;
import java.nio.file.Files;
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

/** 専務が、売上の画面で期間を切り替えて集計を見て、明細の CSV を開ける（US-20）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 売上画面E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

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
    void 期間を切り替えて集計を見て_明細のリンクを持つ(Function<Playwright, BrowserType> browserType) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            ログインする(page);

            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/sales-dashboard"));
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("売上（直営小売）")))
                    .isVisible();
            assertThat(page.getByText("内訳の合計は、売上の合計と一致しています")).isVisible();

            page.getByLabel("期間の単位").selectOption("month");
            page.getByLabel("日付（日・週・月）").fill("2042-07-09");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("表示する")).click();

            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("2042-07-01 〜 2042-07-31")))
                    .isVisible();
            assertThat(page.getByRole(AriaRole.LINK,
                    new Page.GetByRoleOptions().setName("明細を CSV で出力する").setExact(true)))
                    .hasAttribute("href", java.util.regex.Pattern.compile(
                            ".*/api/v1/sales/details\\.csv\\?unit=month&date=2042-07-09"));
            assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("販売ごとの明細を CSV で出力する")))
                    .hasAttribute("href", java.util.regex.Pattern.compile(
                            ".*/api/v1/sales/sale-details\\.csv\\?from=2042-07-01&to=2042-07-31"));
        }
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 販売ごとの明細の_CSV_を画面から取り出せる(Function<Playwright, BrowserType> browserType) throws IOException {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            ログインする(page);
            Objects.requireNonNull(page.navigate("http://localhost:" + port
                    + "/sales-dashboard?unit=month&date=2042-07-09"));

            Download ダウンロード = page.waitForDownload(() -> page.getByRole(AriaRole.LINK,
                    new Page.GetByRoleOptions().setName("販売ごとの明細を CSV で出力する")).click());

            assertEquals("sale-details_2042-07-01_2042-07-31.csv", ダウンロード.suggestedFilename(), "ファイル名は期間を含む");
            String 内容 = Files.readString(ダウンロード.path());
            assertTrue(内容.contains("販売番号,控え番号,販売日時,種別,後入力,行,商品コード,商品名,数量または重量,単位,金額（税込）"),
                    "見出しに控え番号の列がある");
        }
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 任意の期間が正しくなければ理由を示す(Function<Playwright, BrowserType> browserType) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            ログインする(page);

            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/sales-dashboard"));
            page.getByLabel("期間の単位").selectOption("range");
            page.getByLabel("開始（任意の期間）").fill("2042-07-05");
            page.getByLabel("終了（任意の期間）").fill("2042-07-03");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("表示する")).click();

            assertThat(page.getByRole(AriaRole.ALERT)).containsText("期間の開始は、終了の日以前にしてください");
            assertThat(page.getByLabel("開始（任意の期間）")).hasValue("2042-07-05");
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
