package com.example.salesmanagement.e2e;

import static org.assertj.core.api.Assertions.assertThat;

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
import com.example.salesmanagement.testsupport.販売の仕込み;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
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

/**
 * マニュアルの画面キャプチャを撮る（creating-manual）。`./gradlew manualCapture` で実行する。
 * 専用の H2 とダミーの商品・販売だけを使う。実在の顧客や本番には触れない。
 * 既定の検証には入れない（画像を勝手に上書きしないため）。
 */
@Tag("manual")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "sales.test.database=manual-capture")
@ActiveProfiles("dev")
class マニュアルのキャプチャ {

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
        registry.add("sales.initial-passwords.senmu", () -> PASSWORD);
    }

    @Test
    void 店舗スタッフの画面を撮る() throws Exception {
        販売の仕込み.仕込む(jdbc, 商品を登録する("ベーコン（見本）"), LocalDateTime.now(時計));
        撮る("staff", page -> {
            撮影(page, "/retail-sales", "04-retail-sales.png");
            撮影(page, "/retail-sales/cancel", "05-cancel-list.png");
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("選ぶ")).first().click();
            page.getByLabel("取消の理由").waitFor();
            page.screenshot(new Page.ScreenshotOptions().setPath(出力先("05-cancel-select.png")).setFullPage(true));
            撮影(page, "/customers", "03-customers.png");
        });
        撮れている("04-retail-sales.png", "05-cancel-list.png", "05-cancel-select.png", "03-customers.png");
    }

    @Test
    void 専務の画面を撮る() throws Exception {
        商品を登録する("ハム（見本）");
        撮る("senmu", page -> {
            撮影(page, "/products", "02-products.png");
            撮影(page, "/users", "06-users.png");
        });
        撮れている("02-products.png", "06-users.png");
    }

    private void 撮れている(String... ファイル名) throws java.io.IOException {
        for (String 名前 : ファイル名) {
            assertThat(Files.size(出力先(名前))).as(名前).isPositive();
        }
    }

    private void 撮影(Page page, String パス, String ファイル名) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + パス));
        page.waitForLoadState();
        page.screenshot(new Page.ScreenshotOptions().setPath(出力先(ファイル名)).setFullPage(true));
    }

    private Path 出力先(String ファイル名) {
        return Path.of(System.getProperty("manual.assets", "build/manual-assets")).resolve(ファイル名);
    }

    private void 撮る(String ログインID, java.util.function.Consumer<Page> 撮影) throws Exception {
        Files.createDirectories(Objects.requireNonNull(出力先("x").getParent()));
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                Page page = browser.newPage(new Browser.NewPageOptions().setViewportSize(1024, 768))) {
            Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
            page.getByLabel("ログイン ID").fill(ログインID);
            page.getByLabel("パスワード").fill(PASSWORD);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
            page.waitForLoadState();
            撮影.accept(page);
        }
    }

    private String 商品を登録する(String 名前) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            return 商品登録.登録する(
                    new 商品の内容(
                            new 商品名(名前, "よみ"),
                            new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                            new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                    new 単価(new 金額(800))).商品コード().値();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
