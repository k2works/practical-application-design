package com.example.salesmanagement.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.time.Clock;
import java.time.LocalDate;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 専務が商品を探して開き、更新し、販売終了にする（US-03）。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 商品更新E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private Clock 時計;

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
    void 商品を探して更新し販売終了にする(Function<Playwright, BrowserType> browserType) {
        String 目印 = "更新の" + UUID.randomUUID().toString().substring(0, 8);
        LocalDate 終了日 = LocalDate.now(時計).plusDays(7);
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1280, 800))) {
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
            page.getByLabel("ログイン ID").fill("senmu");
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
            page.waitForURL("**/retail-sales");
            商品を登録する(page, 目印);

            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/products"));
            page.getByLabel("名称の一部").fill(目印);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("検索")).click();
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("開く")).first().click();

            page.getByLabel("商品名", new Page.GetByLabelOptions().setExact(true)).fill(目印 + "改");
            page.getByLabel("規格").fill("200g");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("商品を更新")).click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("更新しました");
            assertThat(page.getByRole(AriaRole.MAIN)).containsText(目印 + "改");

            page.getByLabel("販売終了日").fill(終了日.toString());
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("販売終了にする")).click();
            assertThat(page.getByRole(AriaRole.STATUS)).containsText("販売終了日を設定しました");
            assertThat(page.getByRole(AriaRole.MAIN)).containsText(終了日.toString());
        }
    }

    private void 商品を登録する(Page page, String 名称) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/products/new"));
        page.getByLabel("商品名", new Page.GetByLabelOptions().setExact(true)).fill(名称);
        page.getByLabel("商品名の読み").fill("よみ");
        page.getByLabel("直営小売の単価").fill("1200");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("登録する")).click();
        assertThat(page.getByRole(AriaRole.STATUS)).containsText("PD");
    }
}
