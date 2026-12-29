package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.testsupport.状態履歴の件数SQL;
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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 本番と同じ PostgreSQL で、運用タスク（gulp db:history-count）の SQL を確かめる（G14）。読み取りだけで、
 * EC 注文の状態履歴を、注文ごとに数えた分布が返る。H2 でも同じ SQL を試している（状態履歴の件数SQLTest）。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresEcStatusHistoryCountTest {

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("echistorycount");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 状態履歴の件数を_注文ごとに数えた分布が返る() {
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.of(2030, 4, 1, 10, 0), "東京都千代田区1-1",
                EC顧客.作る("山田 太郎", "taro@example.com", "09012345678", true),
                List.of(EC注文明細.作る("SKU-" + UUID.randomUUID(), 1, 500)));
        new TransactionTemplate(取引管理).executeWithoutResult(状態 -> {
            注文.取り込む(new EC注文(番号, 内容, EC注文の状態.取込済));
            注文.状態を記録する(番号, EC注文の状態.引当済);
            注文.状態を記録する(番号, EC注文の状態.出荷指示済);
        });
        Long 件数 = jdbc.queryForObject("""
                SELECT count(*) FROM "EC注文状態履歴データ" s
                JOIN "EC注文データ" o ON o."ID" = s."EC注文ID"
                WHERE o."EC注文番号" = ?""", Long.class, 番号.値());

        var 分布 = 状態履歴の件数SQL.分布(jdbc);

        assertThat(分布.get(件数.intValue())).isGreaterThanOrEqualTo(1L);
        Long 注文の合計 = jdbc.queryForObject("SELECT count(DISTINCT \"EC注文ID\") FROM \"EC注文状態履歴データ\"", Long.class);
        assertThat(分布.values().stream().mapToLong(Long::longValue).sum()).isEqualTo(注文の合計);
    }

    @Test
    void 運用のSQLは_読み取りだけで_表を書き換える文を含まない() {
        String 文 = 状態履歴の件数SQL.読む().toUpperCase(java.util.Locale.ROOT);

        assertThat(文).contains("SELECT").doesNotContain("INSERT ").doesNotContain("UPDATE ").doesNotContain("DELETE ")
                .doesNotContain("DROP ").doesNotContain("ALTER ").doesNotContain("TRUNCATE ").doesNotContain("CREATE ");
    }
}
