package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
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

/** 専務が商品区分を選んで商品を登録する。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 商品登録E2eTest {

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
    void 区分で選べる値だけを選んで登録する(Function<Playwright, BrowserType> browserType) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800))) {
            page.navigate("http://localhost:" + port + "/login");
            page.getByLabel("ログイン ID").fill("senmu");
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
            page.waitForURL("**/retail-sales");
            page.navigate("http://localhost:" + port + "/products/new");

            page.getByLabel("商品区分").selectOption("総菜");
            assertThat(page.getByLabel("温度帯")).hasValue("常温");
            assertThat(page.locator("option[value='冷蔵']")).isDisabled();
            assertThat(page.locator("option[value='計量売り']")).isDisabled();
            登録する(page);
            assertThat(page.getByRole(AriaRole.ALERT)).containsText("商品名を 100 文字以内で入力してください");

            page.getByLabel("商品名", new Page.GetByLabelOptions().setExact(true)).fill("コロッケ");
            page.getByLabel("商品名の読み").fill("ころっけ");
            page.getByLabel("直営小売の単価").fill("120");
            登録する(page);
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("登録しました");
        }
    }

    private static void 登録する(Page page) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("登録する")).click();
    }
}
