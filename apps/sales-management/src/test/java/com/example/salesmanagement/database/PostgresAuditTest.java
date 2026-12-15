package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、アプリケーション用の利用者が監査ログを追記できる。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresAuditTest {

    @Autowired
    private 監査の記録 記録;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", SalesDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 監査ログを追記できる() {
        String レコードID = UUID.randomUUID().toString();

        記録.記録する(監査操作.閲覧, new 記録の対象("顧客マスタ", レコードID), null);

        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"監査ログデータ\" WHERE \"レコードID\" = ?", Integer.class, レコードID))
                .isEqualTo(1);
    }
}
