package com.example.accounting.security.application;

import com.example.accounting.database.AccountingDatabase;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して、ログインを受け付ける。 */
@Tag("postgres")
@SpringBootTest
class ログインの受付PostgresTest implements ログインの受付の契約 {

    @Autowired
    private ログインの受付 窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void 接続先(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", AccountingDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> AccountingDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> AccountingDatabase.APP_PASSWORD);
    }

    @BeforeEach
    @AfterEach
    void 記録を戻す() throws SQLException {
        AccountingDatabase.記録を戻す();
    }

    @BeforeEach
    void パスワードを設定する() {
        jdbc.update("UPDATE \"利用者マスタ\" SET \"パスワードハッシュ\" = '{noop}x' WHERE \"ログインID\" = 'keiri'");
    }

    @AfterEach
    void パスワードを未設定に戻す() {
        jdbc.update("UPDATE \"利用者マスタ\" SET \"パスワードハッシュ\" = '!' WHERE \"ログインID\" = 'keiri'");
    }

    @Override
    public ログインの受付 受付() {
        return 窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }
}
