package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 移行の後にそろっている初期データと制約。H2 と PostgreSQL の両方で確かめる。 */
abstract class InitialDataContract {

    protected abstract Connection connect() throws SQLException;

    @Test
    void 専務と店舗スタッフの利用者がそろっている() throws SQLException {
        assertThat(列("""
                SELECT u."ログインID" || ':' || r."役割"
                FROM "利用者マスタ" u JOIN "利用者役割" r ON r."利用者ID" = u."利用者ID"
                """))
                .containsExactlyInAnyOrder("senmu:経営", "senmu:管理者", "staff:店舗スタッフ");
    }

    @Test
    void 部門と社員がそろっている() throws SQLException {
        assertThat(列("SELECT \"部門コード\" FROM \"部門マスタ\"")).hasSize(21);
        assertThat(列("""
                SELECT e."社員コード" || ':' || d."部門名"
                FROM "社員マスタ" e
                JOIN "部門マスタ" d ON d."部門コード" = e."部門コード" AND d."開始日" = e."開始日"
                """))
                .containsExactlyInAnyOrder("EMP-001:本社", "EMP-002:直営小売店課");
    }

    @Test
    void 商品分類と消費税率がそろっている() throws SQLException {
        assertThat(列("SELECT \"商品分類パス\" FROM \"商品分類マスタ\""))
                .containsExactlyInAnyOrder(
                        "MEAT", "MEAT~BEEF", "MEAT~PORK", "MEAT~CHKN", "PROC", "DELI", "PREP", "GIFT");
        assertThat(列("SELECT \"税率区分\" || ':' || \"税率\" FROM \"消費税率マスタ\""))
                .containsExactlyInAnyOrder("標準税率:0.100", "軽減税率:0.080", "非課税:0.000");
    }

    @Test
    void Phase1の採番がそろっている() throws SQLException {
        assertThat(列("SELECT \"採番コード\" FROM \"採番マスタ\""))
                .contains("SALES", "RETAIL_SALE", "PROPOSAL", "NOTICE", "REDBLACK", "CONSUMER", "PRODUCT");
    }

    @Test
    void 部門のない社員は登録できない() {
        制約に違反する("""
                INSERT INTO "社員マスタ" ("社員コード", "社員名", "部門コード", "開始日", "作成者", "更新者")
                VALUES ('EMP-999', 'テスト', '999999', DATE '2027-01-01', 'test', 'test')""");
    }

    @Test
    void 電話番号も会員番号もない最終消費者は登録できない() throws SQLException {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            statement.executeUpdate("""
                    INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者")
                    VALUES ('CST-999999', 'テスト', '顧客', 'test', 'test')""");

            assertThatThrownBy(() -> statement.executeUpdate("""
                    INSERT INTO "顧客マスタ" ("取引先コード", "顧客枝番", "顧客区分", "顧客名", "作成者", "更新者")
                    VALUES ('CST-999999', '00', '最終消費者', 'テスト', 'test', 'test')"""))
                    .isInstanceOfSatisfying(SQLException.class,
                            e -> assertThat(e.getSQLState()).startsWith("23"));
            connection.rollback();
        }
    }

    private void 制約に違反する(String sql) {
        assertThatThrownBy(() -> {
            try (Connection connection = connect(); Statement statement = connection.createStatement()) {
                statement.executeUpdate(sql);
            }
        }).isInstanceOfSatisfying(SQLException.class, e -> assertThat(e.getSQLState()).startsWith("23"));
    }

    private List<String> 列(String sql) throws SQLException {
        List<String> values = new ArrayList<>();
        try (Connection connection = connect();
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(sql)) {
            while (rows.next()) {
                values.add(rows.getString(1));
            }
        }
        return values;
    }
}
