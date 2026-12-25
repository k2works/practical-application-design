package com.example.accounting.master.application;

import com.example.accounting.database.AccountingDatabase;
import com.example.accounting.master.domain.勘定科目リポジトリ;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して、勘定科目を登録する。 */
@Tag("postgres")
@SpringBootTest
class 勘定科目の登録PostgresTest implements 勘定科目の登録の契約 {

    @Autowired
    private 勘定科目の登録 登録の窓口;

    @Autowired
    private 勘定科目リポジトリ リポジトリ;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void 接続先(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", AccountingDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> AccountingDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> AccountingDatabase.APP_PASSWORD);
    }

    @AfterEach
    void 記録を戻す() throws SQLException {
        AccountingDatabase.記録を戻す();
    }

    @Override
    public 勘定科目の登録 登録() {
        return 登録の窓口;
    }

    @Override
    public 勘定科目リポジトリ 科目の記録() {
        return リポジトリ;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }
}
