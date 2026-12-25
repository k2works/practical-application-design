package com.example.accounting.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.example.accounting.testsupport.記録の初期化;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 経理の PC とタブレットの寸法で、費用の科目を登録できる。費用の区分は、費用の科目だけで選べる。 */
@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class 勘定科目E2eTest {

    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("accounting.initial-passwords.keiri", () -> PASSWORD);
    }

    static Stream<Arguments> 端末() {
        return Stream.of(
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("Chromium", Playwright::chromium), 1280, 800),
                Arguments.of(Named.<Function<Playwright, BrowserType>>of("WebKit", Playwright::webkit), 1024, 768));
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @ParameterizedTest
    @MethodSource("端末")
    void 費用の科目を登録する(Function<Playwright, BrowserType> browserType, int width, int height) {
        try (Playwright playwright = Playwright.create();
                Browser browser = browserType.apply(playwright).launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(width, height))) {
            page.navigate("http://localhost:" + port + "/login");
            page.getByLabel("利用者 ID").fill("keiri");
            page.getByLabel("パスワード").fill(PASSWORD);
            ボタンを押す(page, "ログイン");
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("勘定科目")).click();

            区分を選ぶ(page, "資産");
            assertThat(page.getByLabel("費用の区分")).isDisabled();

            page.getByLabel("コード").fill("62100");
            page.getByLabel("名称").fill("広告宣伝費");
            区分を選ぶ(page, "費用");
            ボタンを押す(page, "登録");

            assertThat(page.getByText("費用の科目は、費用の区分（変動費・固定費・対象外）を選んでください。")).isVisible();
            assertThat(page.getByLabel("名称")).hasValue("広告宣伝費");

            page.getByLabel("費用の区分").selectOption("固定費");
            ボタンを押す(page, "登録");

            assertThat(page.getByRole(AriaRole.STATUS)).hasText("「広告宣伝費」を登録しました。");
            assertThat(page.getByRole(AriaRole.TABLE)).containsText("62100");
        }
    }

    private static void 区分を選ぶ(Page page, String 区分) {
        page.getByLabel("区分", new Page.GetByLabelOptions().setExact(true)).selectOption(区分);
    }

    private static void ボタンを押す(Page page, String 名前) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(名前).setExact(true)).click();
    }
}
