package com.example.salesmanagement.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** デモ環境（demo プロファイル）に、業務を再現した架空のマスタが入っている。 */
@SpringBootTest
@ActiveProfiles("demo")
class デモ用シードTest {

    @Autowired
    private JdbcTemplate jdbc;

    private int 件数(String sql) {
        return Objects.requireNonNull(jdbc.queryForObject(sql, Integer.class));
    }

    @Test
    void 顧客が最終消費者と事業者の両方で入っている() {
        assertThat(件数("SELECT COUNT(*) FROM \"顧客マスタ\" WHERE \"顧客区分\" = '最終消費者'")).isGreaterThanOrEqualTo(10);
        assertThat(件数("SELECT COUNT(*) FROM \"顧客マスタ\" WHERE \"顧客区分\" = '事業者'")).isGreaterThanOrEqualTo(2);
    }

    @Test
    void 仕入先が入っている() {
        assertThat(件数("SELECT COUNT(*) FROM \"取引先マスタ\" WHERE \"取引先区分\" = '仕入先'")).isGreaterThanOrEqualTo(3);
    }

    @Test
    void 商品は価格つきで増えていて_直営小売で今日売れる() {
        assertThat(件数("SELECT COUNT(*) FROM \"商品マスタ\"")).isGreaterThanOrEqualTo(14);
        assertThat(件数("SELECT COUNT(*) FROM \"商品マスタ\" p WHERE NOT EXISTS ("
                + "SELECT 1 FROM \"販路別販売単価\" t WHERE t.\"商品コード\" = p.\"商品コード\" "
                + "AND t.\"販路\" = '直営小売' AND t.\"適用開始日\" <= CURRENT_DATE)")).isZero();
    }

    @Test
    void 同じ電話番号の別人の組があり_重複の候補をデモできる() {
        assertThat(件数("SELECT COUNT(*) FROM (SELECT \"電話番号\" FROM \"顧客マスタ\" WHERE \"電話番号\" IS NOT NULL "
                + "GROUP BY \"電話番号\" HAVING COUNT(*) >= 2) d")).isGreaterThanOrEqualTo(1);
    }

    @Test
    void 次に登録する番号は_シードと重ならない() {
        assertThat(件数("SELECT \"現在値\" FROM \"採番マスタ\" WHERE \"採番コード\" = 'PRODUCT'"))
                .isEqualTo(件数("SELECT COUNT(*) FROM \"商品マスタ\""));
        assertThat(件数("SELECT \"現在値\" FROM \"採番マスタ\" WHERE \"採番コード\" = 'CONSUMER'"))
                .isGreaterThanOrEqualTo(件数("SELECT COUNT(*) FROM \"顧客マスタ\" WHERE \"顧客区分\" = '最終消費者'"));
    }
}
