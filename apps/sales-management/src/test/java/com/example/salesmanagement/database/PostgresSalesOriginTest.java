package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.retail.application.店頭販売の後入力;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.retail.domain.後入力の内容;
import com.example.salesmanagement.retail.domain.後入力の明細;
import com.example.salesmanagement.retail.domain.後入力の行;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、売上が発生元の伝票（種別と番号）を持ち、同じ発生元から二重に作れない（ADR-016）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresSalesOriginTest {

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 店頭販売の後入力 後入力;

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("salesoriginapp");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 店頭販売から起こした売上は_種別が店頭販売で_発生元の番号は店頭販売番号() {
        記録した販売 販売 = 入力する();

        assertThat(jdbc.queryForObject(
                "SELECT CAST(\"発生元の伝票種別\" AS VARCHAR) || ':' || \"発生元の伝票番号\" FROM \"売上データ\""
                        + " WHERE \"発生元の伝票番号\" = ?", String.class, 販売.番号().値()))
                .isEqualTo("店頭販売:" + 販売.番号().値());
    }

    @Test
    void 取消の赤伝は_発生元を持たず_元の売上の番号だけで元をたどる() {
        記録した販売 販売 = 入力する();
        売上.打ち消す(発生元の伝票.店頭販売(販売.番号().値()), LocalDateTime.now(時計).toLocalDate(), "EMP-002");

        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"売上データ\" r JOIN \"売上データ\" o ON o.\"売上番号\" = r.\"元伝票番号\""
                        + " WHERE r.\"伝票区分\" = CAST('赤伝' AS \"伝票区分\") AND r.\"発生元の伝票種別\" IS NULL"
                        + " AND r.\"発生元の伝票番号\" IS NULL AND o.\"発生元の伝票番号\" = ?",
                Long.class, 販売.番号().値())).isEqualTo(1L);
    }

    @Test
    void 同じ発生元の売上は_データベースの一意制約で二重に作れない() {
        記録した販売 販売 = 入力する();

        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO \"売上データ\" (\"売上番号\", \"売上日\", \"販路\", \"伝票区分\", \"発生元の伝票種別\","
                        + " \"発生元の伝票番号\", \"担当者コード\", \"売上金額\", \"消費税額\", \"売上合計\","
                        + " \"ステータス\", \"作成者\", \"更新者\")"
                        + " SELECT ?, \"売上日\", \"販路\", \"伝票区分\", \"発生元の伝票種別\", \"発生元の伝票番号\","
                        + " \"担当者コード\", \"売上金額\", \"消費税額\", \"売上合計\", \"ステータス\", 't', 't'"
                        + " FROM \"売上データ\" WHERE \"発生元の伝票番号\" = ?",
                "S-DUP-" + UUID.randomUUID().toString().substring(0, 8), 販売.番号().値()))
                .hasMessageContaining("duplicate");
    }

    private 記録した販売 入力する() {
        String 商品 = 商品登録.登録する(
                new 商品の内容(
                        new 商品名("発生元の PG テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(899))).商品コード().値();
        return 後入力.後入力する(new 後入力の内容(
                UUID.randomUUID(), LocalDateTime.now(時計).minusHours(3),
                "R-" + UUID.randomUUID().toString().substring(0, 8),
                new 後入力の明細(List.of(new 後入力の行(new 商品コード(商品), 253, new 金額(1000)))),
                会計の付帯.なし, false, null));
    }
}
