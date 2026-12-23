package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.FilePayload;
import com.microsoft.playwright.options.AriaRole;
import java.nio.charset.StandardCharsets;
import java.util.Map;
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

/** 専務が CSV ファイルを選んで商品を一括登録する（US-06）。ファイルの送信と大きさの上限は、実際のサーバーで確かめる。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 商品取込E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    private static final String PUSH_TWICE = """
            () => {
              const form = document.querySelector('form[enctype]');
              const button = form.querySelector('button');
              let submits = 0;
              form.addEventListener('submit', (event) => { submits += 1; event.preventDefault(); });
              button.click();
              button.click();
              return { disabled: button.disabled, hidden: document.getElementById('busy').hidden, submits };
            }
            """;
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
    void ファイルを選んで登録し大きいファイルは理由を出す(Function<Playwright, BrowserType> browserType) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800))) {
            ログインして一括登録を開く(page);

            読み込む(page, "商品名,読み,商品区分,販売単位,温度帯,価格,税区分,税率区分,円未満の丸め,規格,原価\n"
                    + "一括ハム" + UUID.randomUUID() + ",はむ,加工品,個数売り,冷蔵,1200,外税,軽減税率,切り捨て,,\n");
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("1 件を登録しました");

            読み込む(page, "a".repeat(1024 * 1024 + 1));
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("ファイルは 1 MB までです");

            読み込む(page, "a".repeat(5 * 1024 * 1024));
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("ファイルは 1 MB までです");
        }
    }

    @ParameterizedTest
    @MethodSource("browsers")
    void 読み込み中はボタンを押せず大きいファイルは押せるままにする(Function<Playwright, BrowserType> browserType) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800))) {
            ログインして一括登録を開く(page);

            読み込む(page, "a".repeat(1024 * 1024 + 1));
            assertThat(page.locator("form[enctype] button")).isEnabled();

            ファイルを選ぶ(page, "商品名,読み,商品区分,販売単位,温度帯,価格,税区分,税率区分,円未満の丸め,規格,原価\n"
                    + "二度押しハム" + UUID.randomUUID() + ",はむ,加工品,個数売り,冷蔵,1200,外税,軽減税率,切り捨て,,\n");
            // 画面の送信は、画面側の処理のあとで止める。実際の送信を待たずに、押した直後の画面を読める
            var 押した直後 = (Map<?, ?>) page.evaluate(PUSH_TWICE);
            assertEquals(true, 押した直後.get("disabled"), "押した後はボタンが押せない");
            assertEquals(false, 押した直後.get("hidden"), "読み込み中の案内が出る");
            assertEquals(1, ((Number) 押した直後.get("submits")).intValue(), "2 回押しても送信は 1 回");
        }
    }

    private void ログインして一括登録を開く(Page page) {
        page.navigate("http://localhost:" + port + "/login");
        page.getByLabel("ログイン ID").fill("senmu");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForURL("**/retail-sales");
        page.navigate("http://localhost:" + port + "/products");
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("CSV で一括登録する")).click();
    }

    private static void ファイルを選ぶ(Page page, String 中身) {
        page.getByLabel("CSV ファイル").setInputFiles(
                new FilePayload("products.csv", "text/csv", 中身.getBytes(StandardCharsets.UTF_8)));
    }

    private static void 読み込む(Page page, String 中身) {
        ファイルを選ぶ(page, 中身);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("読み込んで登録する")).click();
    }
}
