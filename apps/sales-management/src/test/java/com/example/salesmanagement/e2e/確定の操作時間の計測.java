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
import com.google.gson.JsonObject;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.CDPSession;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * 販売の確定までの時間を、遅い回線（遅延 150 ms・下り 1.6 Mbps 相当）とタブレットの画面で計る。
 * 人の操作時間は含まない。`./gradlew measureSale` で実行し、結果を標準出力に出す。
 */
@Tag("measure")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "sales.test.database=measure-sale")
@ActiveProfiles("dev")
class 確定の操作時間の計測 {

    private static final Logger LOG = LoggerFactory.getLogger(確定の操作時間の計測.class);
    private static final int 回数 = 5;
    private static final String PASSWORD = UUID.randomUUID().toString();

    @LocalServerPort
    private int port;

    @Autowired
    private 商品の登録 商品登録;

    @DynamicPropertySource
    static void initialPassword(DynamicPropertyRegistry registry) {
        registry.add("sales.initial-passwords.staff", () -> PASSWORD);
    }

    @Test
    void 遅い回線で確定までの時間を計る() {
        String 商品名 = 商品を登録する();
        List<Long> 画面を開く = new ArrayList<>();
        List<Long> 確定まで = new ArrayList<>();
        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch();
                BrowserContext context = browser.newContext(new Browser.NewContextOptions()
                        .setViewportSize(1024, 768).setHasTouch(true));
                Page page = context.newPage()) {
            ログインする(page);
            回線を絞る(context, page);
            for (int i = 0; i < 回数; i++) {
                long[] 時刻 = 一回販売する(page, 商品名);
                画面を開く.add(時刻[1]);
                確定まで.add(時刻[2]);
            }
        }
        LOG.info("計測（遅延 150 ms・下り 1.6 Mbps、1024x768 タッチ、{} 回）", 回数);
        long 開く中央値 = 中央値(画面を開く);
        long 確定中央値 = 中央値(確定まで);
        LOG.info("画面を開くまで(ms): {} 中央値 {}", 画面を開く, 開く中央値);
        LOG.info("商品を探して確定の表示まで(ms): {} 中央値 {}", 確定まで, 確定中央値);
        assertThat(確定まで).hasSize(回数);
    }

    /** 画面を開き、商品を 2 個加えて確定する。開くまでと、確定の表示までの時間（ms）を返す。 */
    private long[] 一回販売する(Page page, String 商品名) {
        long 開始 = System.nanoTime();
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/retail-sales"));
        page.getByLabel("商品を探す").waitFor();
        long 開いた = System.nanoTime();
        page.getByLabel("商品を探す").fill(商品名);
        page.locator("#candidates button").filter(new Locator.FilterOptions().setHasText(商品名)).tap();
        page.getByLabel("個数").fill("2");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("明細に加える")).tap();
        page.locator("#lines").filter(new Locator.FilterOptions().setHasText(商品名)).waitFor();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("確定する")).tap();
        page.locator("#completed").filter(new Locator.FilterOptions().setHasText("販売を記録しました")).waitFor();
        long 終わり = System.nanoTime();
        return new long[] {開始, (開いた - 開始) / 1_000_000, (終わり - 開始) / 1_000_000};
    }

    private static long 中央値(List<Long> 値) {
        return 値.stream().sorted().toList().get(値.size() / 2);
    }

    private void ログインする(Page page) {
        Objects.requireNonNull(page.navigate("http://localhost:" + port + "/login"));
        page.getByLabel("ログイン ID").fill("staff");
        page.getByLabel("パスワード").fill(PASSWORD);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("ログイン").setExact(true)).click();
        page.waitForLoadState();
    }

    private void 回線を絞る(BrowserContext context, Page page) {
        CDPSession cdp = context.newCDPSession(page);
        JsonObject 条件 = new JsonObject();
        条件.addProperty("offline", false);
        条件.addProperty("latency", 150);
        条件.addProperty("downloadThroughput", 1_600_000 / 8);
        条件.addProperty("uploadThroughput", 750_000 / 8);
        cdp.send("Network.enable");
        cdp.send("Network.emulateNetworkConditions", 条件);
    }

    private String 商品を登録する() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("senmu", "n/a", List.of()));
        try {
            String 名前 = "計測ハム" + UUID.randomUUID().toString().substring(0, 6);
            商品登録.登録する(
                    new 商品の内容(
                            new 商品名(名前, "よみ"),
                            new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                            new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                    new 単価(new 金額(800)));
            return 名前;
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
