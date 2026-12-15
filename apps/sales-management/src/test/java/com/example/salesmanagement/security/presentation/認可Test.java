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
            new 要求("GET", "/retail-sales/cancel", "販売の取消"),
            new 要求("GET", "/customers", "顧客"),
            new 要求("GET", "/customers/new", "顧客"),
            new 要求("GET", "/proposals", "提案"),
            new 要求("GET", "/campaigns", "案内"),
            new 要求("GET", "/products/new", "商品の管理"),
            new 要求("POST", "/products", "商品の管理"),
            new 要求("GET", "/products", "商品の管理"),
            new 要求("GET", "/gift-sets", "商品の管理"),
            new 要求("GET", "/sales-dashboard", "売上の参照"),
            new 要求("GET", "/users", "利用者の管理"),
            new 要求("GET", "/permissions", "利用者の管理"),
            new 要求("GET", "/audit-logs", "監査ログの参照"));

    private static final List<String> すべての操作 = List.of(
            "店頭販売", "販売の取消", "顧客", "提案", "案内", "商品の管理", "売上の参照", "利用者の管理", "監査ログの参照");

    private static final java.util.Map<String, Set<String>> 初期の対応 = java.util.Map.of(
            "店舗スタッフ", Set.of("店頭販売", "販売の取消", "顧客", "提案", "案内"),
            "EC 担当", Set.of(),
            "卸売営業", Set.of(),
            "工場", Set.of(),
            "経理", Set.of(),
            "経営", Set.of("商品の管理", "売上の参照"),
            "管理者", Set.copyOf(すべての操作));

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void 役割ごとの利用者を用意する() {
        初期の対応.keySet().forEach(役割 -> 利用者を用意する(ログインID(役割), 役割, "有効"));
        利用者を用意する("authz-stopped", "管理者", "停止");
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
        return すべての要求.stream().limit(2);
    }

    private int 送る(String loginId, 要求 要求) throws Exception {
        return mvc.perform(request(HttpMethod.valueOf(要求.方式()), 要求.パス()).with(user(loginId)).with(csrf()))
                .andReturn().getResponse().getStatus();
    }

    private static String ログインID(String 役割) {
        return "authz-" + 役割.replace(" ", "");
    }

    private void 利用者を用意する(String loginId, String 役割, String 状態) {
        Integer 件数 = jdbc.queryForObject(
                "SELECT count(*) FROM \"利用者マスタ\" WHERE \"ログインID\" = ?", Integer.class, loginId);
        if (件数 != null && 件数 > 0) {
            return;
        }
        String 社員コード = "T" + Integer.toHexString(loginId.hashCode());
        社員コード = 社員コード.substring(0, Math.min(10, 社員コード.length()));
        jdbc.update("INSERT INTO \"社員マスタ\" (\"社員コード\", \"社員名\", \"部門コード\", \"開始日\", \"作成者\", \"更新者\")"
                + " VALUES (?, ?, '121000', DATE '2027-01-01', 'test', 'test')", 社員コード, loginId);
        jdbc.update("INSERT INTO \"利用者マスタ\" (\"ログインID\", \"社員コード\", \"パスワードハッシュ\", \"利用者状態\","
                + " \"初回設定済\", \"作成者\", \"更新者\") VALUES (?, ?, '{noop}x', ?, TRUE, 'test', 'test')",
                loginId, 社員コード, 状態);
        jdbc.update("INSERT INTO \"利用者役割\" (\"利用者ID\", \"役割\", \"作成者\", \"更新者\")"
                + " SELECT \"利用者ID\", ?, 'test', 'test' FROM \"利用者マスタ\" WHERE \"ログインID\" = ?", 役割, loginId);
    }

    record 要求(String 方式, String パス, String 操作) {
        @Override
        public String toString() {
            return 方式 + " " + パス;
        }
    }
}
