package com.example.accounting.security.application;

import com.example.accounting.database.AccountingDatabase;
import java.sql.SQLException;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して確かめる。 */
@Tag("postgres")
@SpringBootTest
class 監査の失敗の取り消しPostgresTest extends 監査の失敗の取り消しの契約 {

    @DynamicPropertySource
    static void 接続先(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", AccountingDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> AccountingDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> AccountingDatabase.APP_PASSWORD);
    }

    @Override
    void 記録を戻す(JdbcTemplate jdbc) throws SQLException {
        AccountingDatabase.記録を戻す();
    }
}
