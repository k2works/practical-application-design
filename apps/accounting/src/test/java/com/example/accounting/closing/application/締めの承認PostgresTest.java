package com.example.accounting.closing.application;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.仕訳の訂正;
import com.example.accounting.journal.application.期首残高の登録;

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

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して、締めを承認する。 */
@Tag("postgres")
@SpringBootTest
@Import(仕訳の準備.class)
class 締めの承認PostgresTest implements 締めの承認の契約 {

    @Autowired
    private 下書きの保存 保存の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 締めの申請 申請の窓口;

    @Autowired
    private 締めの承認 承認の窓口;

    @Autowired
    private 仕訳の確定 確定の窓口;

    @Autowired
    private 仕訳の訂正 訂正の窓口;

    @Autowired
    private 期首残高の登録 期首の窓口;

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
    public 下書きの保存 保存() {
        return 保存の窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }

    @Override
    public 仕訳の確定 確定() {
        return 確定の窓口;
    }

    @Override
    public 仕訳の訂正 訂正() {
        return 訂正の窓口;
    }

    @Override
    public 期首残高の登録 期首残高() {
        return 期首の窓口;
    }

    @Override
    public 締めの承認 承認() {
        return 承認の窓口;
    }

    @Override
    public 締めの申請 申請() {
        return 申請の窓口;
    }
}
