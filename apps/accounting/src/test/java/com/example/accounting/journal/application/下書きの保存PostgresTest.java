package com.example.accounting.journal.application;

import com.example.accounting.database.AccountingDatabase;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して、下書きを保存する。 */
@Tag("postgres")
@SpringBootTest
@Import(仕訳の準備.class)
class 下書きの保存PostgresTest implements 下書きの保存の契約 {

    @Autowired
    private 下書きの保存 保存の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock clock;

    @Autowired
    private 仕訳の準備 準備;

    @BeforeEach
    void 用意する() {
        準備.用意する();
    }

    @DynamicPropertySource
    static void 接続先(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", AccountingDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> AccountingDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> AccountingDatabase.APP_PASSWORD);
    }

    /** アプリケーション用の利用者は会計期間を削除できないので、所有者で戻す。 */
    @AfterEach
    void 記録を戻す() throws SQLException {
        try (Connection owner = AccountingDatabase.connectAsOwner()) {
            記録の初期化.戻す(new JdbcTemplate(new SingleConnectionDataSource(owner, true)));
        }
    }

    @Override
    public 下書きの保存 保存() {
        return 保存の窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }

    @Override
    public Clock 時計() {
        return clock;
    }
}
