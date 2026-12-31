package com.example.accounting.journal.application;

import com.example.accounting.database.AccountingDatabase;
import com.example.accounting.testsupport.仕訳の準備;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して、取り込む。 */
@Tag("postgres")
@SpringBootTest
@Import(仕訳の準備.class)
class 仕訳の取込PostgresTest implements 仕訳の取込の契約 {

    @Autowired
    private 仕訳の取込 取込の窓口;

    @Autowired
    private 取込の管理 管理の窓口;

    @Autowired
    private 下書きの変更 変更の窓口;

    @Autowired
    private 仕訳の確定 確定の窓口;

    @Autowired
    private JdbcTemplate jdbc;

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

    @AfterEach
    void 記録を戻す() throws SQLException {
        AccountingDatabase.記録を戻す();
    }

    @Override
    public 仕訳の取込 取込() {
        return 取込の窓口;
    }

    @Override
    public 取込の管理 管理() {
        return 管理の窓口;
    }

    @Override
    public 下書きの変更 変更() {
        return 変更の窓口;
    }

    @Override
    public 仕訳の確定 確定() {
        return 確定の窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }
}
