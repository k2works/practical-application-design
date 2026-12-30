package com.example.productionmanagement.identity.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.productionmanagement.database.ProductionDatabase;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/** 役割ごとに、許した画面と操作だけを使える（US-38、NFR-S-10）。 */
@SpringBootTest
@AutoConfigureMockMvc
class 役割ごとの制限Test {

    private static final List<String> すべての役割 = List.of("営業", "生産管理課", "製造課", "品質管理課", "資材課",
            "設計課", "金型製作課", "社長", "管理者");
    private static final String 全員 = String.join(" ", すべての役割);

    /** 方式と URL の形ごとに、使える役割。 */
    private static final Map<String, String> 許可表 = Map.ofEntries(
            Map.entry("GET /", 全員),
            Map.entry("GET /password", 全員),
            Map.entry("POST /password", 全員),
            Map.entry("GET /login", 全員),
            Map.entry("GET /orders/new", "営業"),
            Map.entry("POST /orders", "営業"),
            Map.entry("GET /orders", "営業 生産管理課"),
            Map.entry("GET /orders/{number}/{line}", "営業 生産管理課"),
            Map.entry("GET /orders/{number}/{line}/change", "営業 生産管理課"),
            Map.entry("POST /orders/{number}/{line}/change", "営業 生産管理課"),
            Map.entry("POST /orders/{number}/{line}/cancel", "営業 生産管理課"),
            Map.entry("GET /order-balance", "生産管理課"),
            Map.entry("GET /order-balance/{product}", "生産管理課"),
            Map.entry("POST /order-balance/{product}/allocations", "生産管理課"),
            Map.entry("POST /order-balance/{product}/lots", "生産管理課"),
            Map.entry("POST /order-balance/{product}/releases", "生産管理課"),
            Map.entry("POST /production-lots", "生産管理課"),
            Map.entry("GET /production-plans", "生産管理課"),
            Map.entry("GET /production-plans/{week}", "生産管理課"),
            Map.entry("GET /production-plans/{week}/versions/{number}", "生産管理課"),
            Map.entry("POST /production-lots/{number}/schedule", "生産管理課"),
            Map.entry("POST /production-lots/{number}/cancel", "生産管理課"),
            Map.entry("POST /production-lots/{number}/remainder-cancel", "生産管理課"),
            Map.entry("POST /production-lots/{number}/remainder-split", "生産管理課"),
            Map.entry("POST /production-lots/{number}/remainder-continue", "生産管理課"),
            Map.entry("GET /dispositions", "生産管理課"),
            Map.entry("POST /production-lots/{number}/discard", "生産管理課"),
            Map.entry("POST /production-lots/{number}/rework", "生産管理課"),
            Map.entry("POST /production-plans/{week}/confirm", "生産管理課"),
            Map.entry("GET /setup-orders/{date}", "生産管理課"),
            Map.entry("POST /setup-orders/{date}", "生産管理課"),
            Map.entry("GET /work-instructions", "生産管理課 製造課 品質管理課"),
            Map.entry("GET /work-instructions/{date}", "生産管理課 製造課 品質管理課"),
            Map.entry("GET /work-instructions/{date}/print", "生産管理課 製造課 品質管理課"),
            Map.entry("GET /production-lots/{number}/results/{sequence}", "生産管理課 製造課"),
            Map.entry("POST /production-lots/{number}/results/{sequence}", "生産管理課 製造課"),
            Map.entry("POST /production-lots/{number}/results/{sequence}/start", "生産管理課 製造課"),
            Map.entry("POST /production-lots/{number}/results/{sequence}/start-cancel", "生産管理課 製造課"),
            Map.entry("GET /production-lots/{number}/results/{sequence}/corrections/{result}", "生産管理課 製造課"),
            Map.entry("POST /production-lots/{number}/results/{sequence}/corrections/{result}", "生産管理課 製造課"),
            Map.entry("GET /inspections", "品質管理課"),
            Map.entry("GET /production-lots/{number}/inspection", "品質管理課"),
            Map.entry("POST /production-lots/{number}/inspection", "品質管理課"),
            Map.entry("GET /stocks", "生産管理課"),
            Map.entry("GET /stocktakings", "生産管理課"),
            Map.entry("POST /stocktakings", "生産管理課"),
            Map.entry("GET /stocktakings/{number}", "生産管理課"),
            Map.entry("POST /stocktakings/{number}", "生産管理課"),
            Map.entry("GET /stocks/print", "生産管理課"),
            Map.entry("GET /shipping-instructions", "生産管理課"),
            Map.entry("GET /shipping-instructions/{order}/{line}", "生産管理課"),
            Map.entry("POST /shipping-instructions/{order}/{line}", "生産管理課"),
            Map.entry("GET /shipments/{number}/delivery-note", "生産管理課"),
            Map.entry("POST /shipments/{number}/cancel", "生産管理課"),
            Map.entry("GET /deliveries", "生産管理課"),
            Map.entry("GET /imports", "営業"),
            Map.entry("POST /imports", "営業"),
            Map.entry("POST /imports/check", "営業"),
            Map.entry("GET /progress", "生産管理課 社長"),
            Map.entry("GET /progress/daily-report", "生産管理課 社長"),
            Map.entry("GET /progress/lots/{number}", "生産管理課 社長"),
            Map.entry("GET /indicators", "生産管理課 社長"),
            Map.entry("POST /deliveries/{number}/delay-reason", "生産管理課"),
            Map.entry("GET /deliveries/{number}", "生産管理課"),
            Map.entry("POST /deliveries/{number}", "生産管理課"),
            Map.entry("GET /masters/products", "営業 生産管理課 管理者"),
            Map.entry("GET /masters/products/new", "生産管理課 管理者"),
            Map.entry("POST /masters/products", "生産管理課 管理者"),
            Map.entry("GET /masters/products/import", "生産管理課 管理者"),
            Map.entry("GET /stocks/opening", "生産管理課 管理者"),
            Map.entry("GET /orders/opening", "生産管理課 管理者"),
            Map.entry("POST /orders/opening", "生産管理課 管理者"),
            Map.entry("POST /stocks/opening", "生産管理課 管理者"),
            Map.entry("POST /masters/products/import", "生産管理課 管理者"),
            Map.entry("GET /masters/products/{code}/edit", "生産管理課 管理者"),
            Map.entry("GET /masters/products/{code}/routing", "生産管理課 管理者"),
            Map.entry("POST /masters/products/{code}/routing", "生産管理課 管理者"),
            Map.entry("POST /masters/products/{code}", "生産管理課 管理者"),
            Map.entry("POST /masters/products/{code}/stop", "生産管理課 管理者"),
            Map.entry("POST /masters/products/{code}/resume", "生産管理課 管理者"),
            Map.entry("GET /masters/processes", "生産管理課 管理者"),
            Map.entry("GET /masters/processes/new", "生産管理課 管理者"),
            Map.entry("POST /masters/processes", "生産管理課 管理者"),
            Map.entry("GET /masters/processes/{code}/edit", "生産管理課 管理者"),
            Map.entry("POST /masters/processes/{code}", "生産管理課 管理者"),
            Map.entry("GET /masters/machines", "生産管理課 管理者"),
            Map.entry("GET /masters/machines/new", "生産管理課 管理者"),
            Map.entry("POST /masters/machines", "生産管理課 管理者"),
            Map.entry("GET /masters/machines/{code}/edit", "生産管理課 管理者"),
            Map.entry("POST /masters/machines/{code}", "生産管理課 管理者"),
            Map.entry("POST /masters/machines/{code}/stop", "生産管理課 管理者"),
            Map.entry("POST /masters/machines/{code}/resume", "生産管理課 管理者"),
            Map.entry("GET /masters/customers", "営業 管理者"),
            Map.entry("GET /masters/customers/new", "営業 管理者"),
            Map.entry("POST /masters/customers", "営業 管理者"),
            Map.entry("GET /masters/customers/{code}/edit", "営業 管理者"),
            Map.entry("POST /masters/customers/{code}", "営業 管理者"),
            Map.entry("GET /masters/customers/{code}/destinations/new", "営業 管理者"),
            Map.entry("POST /masters/customers/{code}/destinations", "営業 管理者"),
            Map.entry("GET /masters/customers/{code}/destinations/{number}/edit", "営業 管理者"),
            Map.entry("POST /masters/customers/{code}/destinations/{number}", "営業 管理者"),
            Map.entry("GET /masters/customers/{code}/products", "営業 管理者"),
            Map.entry("POST /masters/customers/{code}/products", "営業 管理者"),
            Map.entry("POST /masters/customers/{code}/products/remove", "営業 管理者"),
            Map.entry("GET /materials", "生産管理課 資材課"),
            Map.entry("POST /materials", "生産管理課 資材課"),
            Map.entry("GET /materials/structures", "生産管理課 資材課"),
            Map.entry("POST /materials/structures/{code}", "生産管理課 資材課"),
            Map.entry("POST /materials/structures/{code}/remove", "生産管理課 資材課"),
            Map.entry("GET /materials/requirements", "生産管理課 資材課"),
            Map.entry("GET /materials/orders", "生産管理課 資材課"),
            Map.entry("POST /materials/orders", "生産管理課 資材課"),
            Map.entry("POST /materials/orders/{number}/cancel", "生産管理課 資材課"),
            Map.entry("GET /materials/orders/{number}/print", "生産管理課 資材課"),
            Map.entry("GET /materials/stocks", "生産管理課 資材課"),
            Map.entry("POST /materials/stocks/{code}", "生産管理課 資材課"),
            Map.entry("POST /materials/orders/{number}/receipts", "生産管理課 資材課"),
            Map.entry("GET /demand/forecasts", "営業"),
            Map.entry("POST /demand/forecasts", "営業"),
            Map.entry("GET /demand/plans", "生産管理課"),
            Map.entry("POST /demand/plans/{product}/{month}", "生産管理課"),
            Map.entry("GET /demand/capacity", "生産管理課"),
            Map.entry("GET /die-cases", "営業 生産管理課 品質管理課 設計課 金型製作課 社長"),
            Map.entry("POST /die-cases", "営業"),
            Map.entry("GET /die-cases/{number}", "営業 生産管理課 品質管理課 設計課 金型製作課 社長"),
            Map.entry("POST /die-cases/{number}/specification-start", "営業"),
            Map.entry("POST /die-cases/{number}/cancel", "営業"),
            Map.entry("POST /die-cases/{number}/specification", "営業 設計課"),
            Map.entry("POST /die-cases/{number}/changes", "設計課"),
            Map.entry("POST /die-cases/{number}/plans/{process}", "金型製作課"),
            Map.entry("POST /die-cases/{number}/results/{process}", "金型製作課"),
            Map.entry("POST /die-cases/{number}/results/{process}/cancel", "金型製作課"),
            Map.entry("POST /die-cases/{number}/design-result", "設計課 金型製作課"),
            Map.entry("POST /die-cases/{number}/design-result/cancel", "設計課 金型製作課"),
            Map.entry("POST /die-cases/{number}/trial", "品質管理課"),
            Map.entry("POST /die-cases/{number}/die", "金型製作課"),
            Map.entry("POST /die-cases/{number}/production", "生産管理課"),
            Map.entry("GET /ojt", "金型製作課 社長"),
            Map.entry("GET /ojt/{id}", "金型製作課 社長"),
            Map.entry("POST /ojt", "金型製作課"),
            Map.entry("POST /ojt/{id}/cancel", "金型製作課"),
            Map.entry("POST /ojt/{id}/records", "金型製作課"),
            Map.entry("POST /ojt/{id}/records/{record}/cancel", "金型製作課"),
            Map.entry("GET /skills", "金型製作課 社長"),
            Map.entry("GET /skills/{id}", "金型製作課 社長"),
            Map.entry("POST /skills", "金型製作課"),
            Map.entry("POST /skills/levels", "金型製作課"),
            Map.entry("POST /skills/{id}/standard", "金型製作課"),
            Map.entry("GET /defects", "生産管理課 品質管理課 社長"),
            Map.entry("POST /defects", "品質管理課"),
            Map.entry("GET /exports", "営業"),
            Map.entry("POST /exports", "営業"),
            Map.entry("GET /users", "管理者"),
            Map.entry("GET /users/new", "管理者"),
            Map.entry("POST /users", "管理者"),
            Map.entry("GET /users/{id}/edit", "管理者"),
            Map.entry("POST /users/{id}", "管理者"),
            Map.entry("POST /users/{id}/stop", "管理者"),
            Map.entry("POST /users/{id}/resume", "管理者"),
            Map.entry("POST /users/{id}/unlock", "管理者"),
            Map.entry("POST /users/{id}/password-reset", "管理者"));

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SecurityFilterChain 入口;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping 画面の一覧;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        ProductionDatabase.register(registry);
    }

    static Stream<Map.Entry<String, String>> 許可表の行() {
        return 許可表.entrySet().stream();
    }

    @ParameterizedTest
    @MethodSource("許可表の行")
    void 許可表のとおりに_使える役割だけが使える(Map.Entry<String, String> 行) {
        String[] 方式と場所 = 行.getKey().split(" ");
        String 場所 = 方式と場所[1].replaceAll("\\{\\w+}", "x");

        Set<String> 使える役割 = すべての役割.stream()
                .filter(役割 -> 使える(方式と場所[0], 場所,
                        new TestingAuthenticationToken("sato", "", "ROLE_" + 役割)))
                .collect(Collectors.toSet());

        assertThat(使える役割).containsExactlyInAnyOrder(行.getValue().split(" "));
    }

    /** 画面の処理は動かさず、認可の判定だけを確かめる。 */
    private boolean 使える(String 方式, String 場所, TestingAuthenticationToken 利用者) {
        return 入口.getFilters().stream()
                .filter(AuthorizationFilter.class::isInstance).map(AuthorizationFilter.class::cast)
                .map(判定 -> 判定.getAuthorizationManager()
                        .authorize(() -> 利用者, new MockHttpServletRequest(方式, 場所)))
                .allMatch(結果 -> 結果 != null && 結果.isGranted());
    }

    /** 画面を足したときに、役割を決め忘れない。 */
    @Tag("US-36-AC2")
    @Tag("US-38-AC1")
    @Test
    void すべての画面が_許可表に載っている() {
        Set<String> 作った画面 = 画面の一覧.getHandlerMethods().entrySet().stream()
                .filter(一つ -> 一つ.getValue().getBeanType().getPackageName().startsWith("com.example"))
                .flatMap(一つ -> 方式と場所(一つ.getKey()))
                .collect(Collectors.toSet());

        assertThat(作った画面).isEqualTo(許可表.keySet());
    }

    private static Stream<String> 方式と場所(RequestMappingInfo 画面) {
        return 画面.getMethodsCondition().getMethods().stream()
                .flatMap(方式 -> 画面.getPatternValues().stream().map(場所 -> 方式 + " " + 場所));
    }

    @ParameterizedTest
    @CsvSource({
        "営業, 受注登録 発注ファイル取込 受注一覧 原価データの出力 製品 顧客 販売予測の取込 金型製作の案件",
        "生産管理課, 受注一覧 受注残・不足数 生産計画 生産指示 製品在庫 出荷指示 納品実績 進捗ボード 不良の傾向 指標 製品 工程 設備 導入時の在庫の登録 "
                + "導入時の受注残の登録 資材 資材構成 資材所要 資材の発注 資材の在庫 需要計画 能力計画 金型製作の案件",
        "資材課, 資材 資材構成 資材所要 資材の発注 資材の在庫",
        "社長, 進捗ボード 不良の傾向 技能マップ 指標 金型製作の案件",
        "設計課, 金型製作の案件",
        "金型製作課, 技能マップ 金型製作の案件",
        "製造課, 生産指示",
        "品質管理課, 生産指示 検査 不良の傾向 金型製作の案件",
        "管理者, 製品 顧客 工程 設備 導入時の在庫の登録 導入時の受注残の登録 利用者"
    })
    void メニューには_使える画面だけが並ぶ(String 役割, String 項目) throws Exception {
        assertThat(メニュー(役割)).containsExactly(項目.split(" "));
    }

    @Test
    void 使える画面がない利用者には_そのことを伝える() throws Exception {
        mvc.perform(get("/").with(user("admin").roles()))
                .andExpect(content().string(containsString("使える画面は、まだありません")));
    }

    private List<String> メニュー(String 役割) throws Exception {
        String 画面 = mvc.perform(get("/").with(user("admin").roles(役割)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        Matcher 項目 = Pattern.compile("(?s)<nav.*</nav>").matcher(画面);
        assertThat(項目.find()).isTrue();
        return Pattern.compile("<a [^>]*>([^<]+)</a>").matcher(項目.group()).results()
                .map(一致 -> 一致.group(1)).toList();
    }

    @ParameterizedTest
    @CsvSource({
        "/masters/products, 営業, 製品を登録する, false",
        "/masters/products, 生産管理課, 製品を登録する, true",
        "/inspections, 品質管理課, 製品在庫を見る, false",
        "/inspections, 品質管理課 生産管理課, 製品在庫を見る, true"
    })
    void 画面の中のリンクも_使える画面だけに出す(String 画面, String 役割, String リンク, boolean 出る) throws Exception {
        String 本文 = mvc.perform(get(画面).with(user("admin").roles(役割.split(" "))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(本文.contains(リンク)).isEqualTo(出る);
    }

    @Test
    void 断った要求は_監査ログに残す() throws Exception {
        mvc.perform(get("/order-balance?secret=1").with(user("admin").roles("営業"))).andExpect(status().isForbidden());

        assertThat(最後の記録()).containsEntry("ログインID", "admin").containsEntry("操作", "拒否")
                .containsEntry("結果", "失敗").containsEntry("備考", "GET /order-balance");
    }

    @Test
    void 画面の期限切れは_拒否として残さない() throws Exception {
        Integer 前の件数 = 拒否の件数();

        mvc.perform(post("/orders").with(user("admin").roles("営業"))).andExpect(status().isForbidden());

        assertThat(拒否の件数()).isEqualTo(前の件数);
    }

    @ParameterizedTest
    @CsvSource({"製造課", "品質管理課"})
    void 共用利用者は_決めた後のパスワードを変えられない(String 役割) {
        TestingAuthenticationToken 共用 = new TestingAuthenticationToken(
                "field", "", "ROLE_" + 役割, "SHARED_TERMINAL");
        TestingAuthenticationToken 最初の共用 = new TestingAuthenticationToken(
                "field", "", "ROLE_" + 役割, "SHARED_TERMINAL", "TEMPORARY_PASSWORD");

        assertThat(List.of("GET", "POST")).allSatisfy(方式 -> {
            assertThat(使える(方式, "/password", 共用)).isFalse();
            assertThat(使える(方式, "/password", 最初の共用)).isTrue();
        });
    }

    private Map<String, Object> 最後の記録() {
        return jdbcTemplate.queryForMap("""
                SELECT "ログインID", CAST("操作" AS VARCHAR) AS "操作", "結果", "備考"
                FROM "監査ログデータ" ORDER BY "ID" DESC LIMIT 1""");
    }

    private Integer 拒否の件数() {
        return jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM "監査ログデータ" WHERE "操作" = '拒否'""", Integer.class);
    }
}
