package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.stock.domain.移動区分;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * 移動区分の CHECK 制約が、移行のあとに、本当に 1 本だけ効いているかを確かめる（IT24 レビューの 12）。
 * `DROP CONSTRAINT IF EXISTS` は、名前が違うと黙って成功し、古い制約を残したり、新しい制約を欠いたりする。
 * 移動区分に値を足したのに、移行を書き忘れたときも、ここで落ちる。
 */
@Tag("postgres")
@SpringBootTest
class PostgresStockMovementCheckTest {

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("stockmovementcheck");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 移動区分の制約は1本だけで_移動区分の全ての値を許す() {
        List<String> 定義 = jdbc.queryForList(
                "SELECT pg_get_constraintdef(c.oid) FROM pg_constraint c "
                        + "WHERE c.conrelid = '\"入出庫履歴データ\"'::regclass AND c.contype = 'c' "
                        + "AND pg_get_constraintdef(c.oid) LIKE '%移動区分%'",
                String.class);

        assertThat(定義).as("移動区分の CHECK 制約は 1 本だけ").hasSize(1);
        for (移動区分 区分 : 移動区分.values()) {
            assertThat(定義.getFirst()).as("制約が %s を許す", 区分.name()).contains("'" + 区分.name() + "'");
        }
    }
}
