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
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.同時に実行する;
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

/** 本番と同じ PostgreSQL で、紙の控えの後入力が紙の金額で記録され、二重に入らない（US-47）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresBackfillTest {

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 店頭販売の後入力 後入力;

    @Autowired
    private Clock 時計;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("backfill");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 紙の金額で記録され_印が付き_売上は指定した日に紙の金額で計上される() {
        String 控え = "R-" + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime 日時 = LocalDateTime.now(時計).minusDays(2).withHour(11).withMinute(5).withSecond(0).withNano(0);

        記録した販売 販売 = 入力する(控え, 日時, 2455);

        assertThat(販売.金額().税込().円()).isEqualTo(2455);
        assertThat(販売.金額().消費税().円()).isEqualTo(181);
        assertThat(jdbc.queryForObject("SELECT \"後入力\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?",
                Boolean.class, 販売.番号().値())).isTrue();
        assertThat(jdbc.queryForObject("SELECT CAST(u.\"売上合計\" AS BIGINT) || '@' || CAST(u.\"売上日\" AS VARCHAR)"
                + " FROM \"売上データ\" u JOIN \"店頭販売データ\" s ON s.\"店頭販売番号\" = u.\"発生元の伝票番号\""
                + " WHERE s.\"店頭販売番号\" = ?", String.class, 販売.番号().値()))
                .isEqualTo("2455@" + 日時.toLocalDate());
    }

    @Test
    void 同じ控え番号は_データベースの一意制約でも二重に入らない() {
        String 控え = "R-" + UUID.randomUUID().toString().substring(0, 8);
        入力する(控え, LocalDateTime.now(時計).minusHours(3), 1000);

        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO \"店頭販売データ\" (\"店頭販売番号\", \"販売日\", \"販売日時\", \"担当者コード\", \"販売金額\","
                        + " \"消費税額\", \"販売合計\", \"確定要求ID\", \"後入力\", \"外部システム\", \"外部伝票番号\","
                        + " \"作成者\", \"更新者\") VALUES (?, CURRENT_DATE, CURRENT_TIMESTAMP, 'EMP-002', 1, 0, 1,"
                        + " ?, TRUE, '紙の控え', ?, 't', 't')",
                "TS-" + UUID.randomUUID().toString().substring(0, 15), UUID.randomUUID(), 控え))
                .hasMessageContaining("duplicate");
    }

    @Test
    void 同じ控え番号を同時に入力しても_1件だけ入り_もう一方は業務ルール違反になる() throws InterruptedException {
        String 控え = "R-" + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime 日時 = LocalDateTime.now(時計).minusHours(5);

        long 成功 = 同時に実行する.業務上の失敗だけを許して成功した数(2, () -> 入力する(控え, 日時, 1500));

        assertThat(成功).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM \"店頭販売データ\" WHERE \"外部伝票番号\" = ?",
                Integer.class, 控え)).isEqualTo(1);
    }

    private 記録した販売 入力する(String 控え, LocalDateTime 日時, long 紙の金額) {
        String 商品 = 商品登録.登録する(
                new 商品の内容(
                        new 商品名("後入力の PG テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(899))).商品コード().値();
        return 後入力.後入力する(new 後入力の内容(
                UUID.randomUUID(), 日時, 控え,
                new 後入力の明細(List.of(new 後入力の行(new 商品コード(商品), 253, new 金額(紙の金額)))),
                会計の付帯.なし, false, null));
    }
}
