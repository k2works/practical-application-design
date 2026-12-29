package com.example.accounting.journal.application;


import com.example.accounting.database.AccountingDatabase;
import com.example.accounting.ledger.application.総勘定元帳の照会;
import com.example.accounting.ledger.application.試算表の照会;
import com.example.accounting.master.application.勘定科目の登録;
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

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して、期首残高を登録する。 */
@Tag("postgres")
@SpringBootTest
@Import(仕訳の準備.class)
class 期首残高の登録PostgresTest implements 期首残高の登録の契約 {

    @Autowired
    private 期首残高の登録 登録の窓口;

    @Autowired
    private 仕訳の訂正 訂正の窓口;

    @Autowired
    private 試算表の照会 試算表の窓口;

    @Autowired
    private 総勘定元帳の照会 元帳の窓口;

    @Autowired
    private 勘定科目の登録 科目の窓口;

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
    public 期首残高の登録 登録() {
        return 登録の窓口;
    }

    @Override
    public 仕訳の訂正 訂正() {
        return 訂正の窓口;
    }

    @Override
    public 試算表の照会 試算表() {
        return 試算表の窓口;
    }

    @Override
    public 総勘定元帳の照会 元帳() {
        return 元帳の窓口;
    }

    @Override
    public 勘定科目の登録 科目の登録() {
        return 科目の窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }
}
