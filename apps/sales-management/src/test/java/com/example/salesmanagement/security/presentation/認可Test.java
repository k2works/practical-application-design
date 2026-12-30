package com.example.salesmanagement.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 役割ごとに、すべての要求の可否を確かめる（テスト戦略 8）。
 * 対応表は、本体の定義を使わず、受入条件と決定（IT2 の Q1）から書き直している。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 認可Test {

    private static final List<要求> すべての要求 = List.of(
            new 要求("GET", "/retail-sales", "店頭販売"),
            new 要求("GET", "/api/v1/products?name=a", "店頭販売"),
            new 要求("POST", "/api/v1/retail-sales", "店頭販売"),
            new 要求("POST", "/api/v1/retail-sales/preview", "店頭販売"),
            new 要求("GET", "/retail-sales/backfill", "後入力"),
            new 要求("POST", "/api/v1/retail-sales/backfill", "後入力"),
            new 要求("POST", "/retail-sales/backfill", "後入力"),
            new 要求("POST", "/retail-sales/backfill/customer-check", "後入力"),
            new 要求("GET", "/retail-sales/cancel", "販売の取消"),
            new 要求("POST", "/retail-sales/cancel", "販売の取消"),
            new 要求("GET", "/customers", "顧客"),
            new 要求("GET", "/customers/new", "顧客"),
            new 要求("POST", "/customers", "顧客"),
            new 要求("GET", "/customers/CST000001", "顧客"),
            new 要求("POST", "/customers/CST000001/guidance", "顧客"),
            new 要求("GET", "/customers/CST000001/gifts", "顧客"),
            new 要求("POST", "/customers/CST000001/gifts", "顧客"),
            new 要求("POST", "/customers/CST000001/gifts/1", "顧客"),
            new 要求("POST", "/customers/CST000001/gifts/1/disable", "顧客"),
            new 要求("POST", "/customers/CST000001/gifts/1/enable", "顧客"),
            new 要求("GET", "/proposals", "提案"),
            new 要求("POST", "/proposals", "提案"),
            new 要求("POST", "/proposals/PR0/reactions", "提案"),
            new 要求("GET", "/api/v1/proposals?customer=CST000001", "提案"),
            new 要求("POST", "/api/v1/proposals", "提案"),
            new 要求("POST", "/api/v1/proposals/PR0/reactions", "提案"),
            new 要求("GET", "/campaigns", "案内"),
            new 要求("GET", "/campaigns/drafts", "案内"),
            new 要求("POST", "/campaigns/drafts", "案内"),
            new 要求("POST", "/campaigns/drafts/D0/discard", "案内"),
            new 要求("GET", "/campaigns/labels?category=PROC", "案内"),
            new 要求("GET", "/products/new", "商品の管理"),
            new 要求("POST", "/products", "商品の管理"),
            new 要求("GET", "/products", "商品の管理"),
            new 要求("GET", "/gift-sets", "商品の管理"),
            new 要求("POST", "/gift-sets", "商品の管理"),
            new 要求("POST", "/gift-sets/PD000001", "商品の管理"),
            new 要求("GET", "/stock/arrivals/new", "入荷の記録"),
            new 要求("POST", "/stock/arrivals", "入荷の記録"),
            new 要求("GET", "/stock/allocations/new", "引当と出庫"),
            new 要求("POST", "/stock/allocations/preview", "引当と出庫"),
            new 要求("POST", "/stock/allocations", "引当と出庫"),
            new 要求("GET", "/stock/allocations/ALLOC-1", "引当と出庫"),
            new 要求("POST", "/stock/allocations/ALLOC-1/ship", "引当と出庫"),
            new 要求("POST", "/stock/allocations/ALLOC-1/cancel", "引当と出庫"),
            new 要求("GET", "/stock/productions/new", "補充入庫"),
            new 要求("POST", "/stock/productions", "補充入庫"),
            new 要求("GET", "/stock/inventory", "在庫照会"),
            new 要求("GET", "/stock/expiry-alerts", "期限の通知"),
            new 要求("POST", "/stock/expiry-alerts/1/read", "期限の通知"),
            new 要求("GET", "/stock/expiry-thresholds", "期限閾値の設定"),
            new 要求("POST", "/stock/expiry-thresholds", "期限閾値の設定"),
            new 要求("GET", "/product-plans", "商品企画"),
            new 要求("POST", "/product-plans", "商品企画"),
            new 要求("GET", "/product-plans/PLAN-1", "商品企画"),
            new 要求("POST", "/product-plans/PLAN-1/adopt", "商品企画"),
            new 要求("POST", "/product-plans/PLAN-1/reject", "商品企画"),
            new 要求("POST", "/product-plans/PLAN-1/store-evaluation", "商品企画"),
            new 要求("GET", "/product-plans/lot-link?product=PD1&lot=L1", "商品企画"),
            new 要求("POST", "/product-plans/PLAN-1/lots", "商品企画"),
            new 要求("POST", "/product-plans/PLAN-1/product", "商品企画"),
            new 要求("POST", "/product-plans/PLAN-1/gift-set", "商品企画"),
            new 要求("GET", "/product-plans/PLAN-1/photos/1", "商品企画"),
        new 要求("GET", "/sales-responses", "販売反応"),
        new 要求("GET", "/sales-responses/PLAN-1", "販売反応"),
        new 要求("POST", "/sales-responses/PLAN-1/decision", "販売反応"),
            new 要求("GET", "/ec-orders", "EC注文"),
            new 要求("GET", "/ec-product-mappings", "EC注文"),
            new 要求("POST", "/ec-product-mappings", "EC注文"),
            new 要求("GET", "/ec-customers", "顧客統合"),
            new 要求("GET", "/ec-customers/EC-1", "顧客統合"),
            new 要求("POST", "/ec-customers/EC-1/match", "顧客統合"),
            new 要求("POST", "/ec-customers/EC-1/preview", "顧客統合"),
            new 要求("POST", "/ec-customers/EC-1/new", "顧客統合"),
            new 要求("POST", "/ec-customers/EC-1/unmatch", "顧客統合"),
            new 要求("GET", "/ec-shipments", "EC出荷"),
            new 要求("POST", "/ec-shipments/allocate", "EC出荷"),
            new 要求("POST", "/ec-shipments/EC-1/instruct", "EC出荷"),
            new 要求("POST", "/ec-shipments/EC-1/handled", "EC出荷"),
            new 要求("GET", "/ec-deliveries", "EC出荷"),
            new 要求("POST", "/ec-deliveries/requests.csv", "EC出荷"),
            new 要求("POST", "/ec-deliveries/EC-1/ship", "EC出荷"),
            new 要求("POST", "/ec-deliveries/EC-1/confirm", "EC出荷"),
            new 要求("POST", "/ec-deliveries/EC-1/correct", "EC出荷"),
            new 要求("GET", "/prototypes", "試作の記録"),
            new 要求("POST", "/prototypes/PLAN-1", "試作の記録"),
            new 要求("GET", "/stock/stocktakes/new", "棚卸"),
            new 要求("POST", "/stock/stocktakes", "棚卸"),
            new 要求("GET", "/stock/stocktakes/ST-1", "棚卸"),
            new 要求("POST", "/stock/stocktakes/ST-1/confirm", "棚卸"),
            new 要求("GET", "/sales-dashboard", "売上の参照"),
            new 要求("GET", "/api/v1/sales/summary?unit=day&date=2030-04-01", "売上の参照"),
            new 要求("GET", "/api/v1/sales/sale-details.csv?from=2030-04-01&to=2030-04-01", "売上の参照"),
            new 要求("GET", "/users", "利用者の管理"),
            new 要求("GET", "/permissions", "利用者の管理"),
            new 要求("POST", "/permissions", "利用者の管理"),
            new 要求("POST", "/users", "利用者の管理"),
            new 要求("GET", "/users/new", "利用者の管理"),
            new 要求("GET", "/users/registered", "利用者の管理"),
            new 要求("GET", "/users/authz-nobody", "利用者の管理"),
            new 要求("POST", "/users/authz-nobody", "利用者の管理"),
            new 要求("POST", "/users/authz-nobody/stop", "利用者の管理"),
            new 要求("POST", "/users/authz-nobody/unlock", "利用者の管理"),
            new 要求("GET", "/audit-logs", "監査ログの参照"),
            new 要求("GET", "/api/v1/audit-logs?from=2030-04-01&to=2030-04-01", "監査ログの参照"),
            new 要求("GET", "/api/v1/audit-logs/export.csv?from=2030-04-01&to=2030-04-01", "監査ログの参照"));

    private static final List<String> すべての操作 = List.of(
            "店頭販売", "後入力", "販売の取消", "顧客", "提案", "案内", "商品の管理", "売上の参照", "利用者の管理", "監査ログの参照", "入荷の記録",
            "引当と出庫", "補充入庫", "棚卸", "在庫照会", "期限の通知", "期限閾値の設定", "商品企画", "試作の記録", "販売反応", "EC注文", "顧客統合", "EC出荷");

    private static final java.util.Map<String, Set<String>> 初期の対応 = java.util.Map.of(
            "店舗スタッフ", Set.of("店頭販売", "後入力", "販売の取消", "顧客", "提案", "案内"),
            "EC 担当", Set.of("EC注文", "顧客統合", "EC出荷"),
            "卸売営業", Set.of(),
            "工場", Set.of("入荷の記録", "引当と出庫", "補充入庫", "棚卸", "在庫照会", "期限の通知", "試作の記録"),
            "経理", Set.of(),
            "経営", Set.of("商品の管理", "売上の参照", "入荷の記録", "引当と出庫", "補充入庫", "棚卸", "在庫照会", "期限の通知",
                    "期限閾値の設定", "商品企画", "試作の記録", "販売反応", "EC注文"),
            "管理者", Set.copyOf(すべての操作));

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void 役割ごとの利用者を用意する() {
        初期の対応.keySet().forEach(役割 -> 利用者の準備.用意する(jdbc, ログインID(役割), "有効", 役割));
        利用者の準備.用意する(jdbc, "authz-stopped", "停止", "管理者");
    }

    static Stream<Arguments> 役割と要求() {
        return 初期の対応.keySet().stream().sorted()
                .flatMap(役割 -> すべての要求.stream().map(要求 -> Arguments.of(役割, 要求)));
    }

    @ParameterizedTest(name = "{0} {1}")
    @MethodSource("役割と要求")
    void 許されていない要求は_403(String 役割, 要求 要求) throws Exception {
        boolean 許可 = 初期の対応.get(役割).contains(要求.操作());

        int 応答 = 送る(ログインID(役割), 要求);

        assertThat(応答 == 403).as("%s の %s は拒否されるか（応答 %s）", 役割, 要求, 応答).isEqualTo(!許可);
    }

    @ParameterizedTest
    @MethodSource("要求の一覧")
    void 停止した利用者はログインしたままでも_403(要求 要求) throws Exception {
        assertThat(送る("authz-stopped", 要求)).isEqualTo(403);
    }

    static Stream<要求> 要求の一覧() {
        return すべての要求.stream();
    }

    static List<要求> すべての要求の一覧() {
        return すべての要求;
    }

    private int 送る(String loginId, 要求 要求) throws Exception {
        return mvc.perform(request(HttpMethod.valueOf(要求.方式()), 要求.パス()).with(user(loginId)).with(csrf()))
                .andReturn().getResponse().getStatus();
    }

    private static String ログインID(String 役割) {
        return "authz-" + 役割.replace(" ", "");
    }

    record 要求(String 方式, String パス, String 操作) {
        @Override
        public String toString() {
            return 方式 + " " + パス;
        }
    }
}
