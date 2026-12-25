package com.example.accounting.period.application;

import com.example.accounting.database.AccountingDatabase;
import com.example.accounting.testsupport.記録の初期化;
import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して、会計年度を作る。 */
@Tag("postgres")
@SpringBootTest
class 会計年度の作成PostgresTest implements 会計年度の作成の契約 {

    @Autowired
    private 会計年度の作成 作成の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void 接続先(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", AccountingDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> AccountingDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> AccountingDatabase.APP_PASSWORD);
    }

    /** アプリケーション用の利用者は年度を削除できないので、所有者で戻す。 */
    @AfterEach
    void 記録を戻す() throws SQLException {
        try (Connection owner = AccountingDatabase.connectAsOwner()) {
            記録の初期化.戻す(new JdbcTemplate(new SingleConnectionDataSource(owner, true)));
        }
    }

    @Override
    public 会計年度の作成 作成() {
        return 作成の窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }
}
