package com.example.accounting.journal.application;

import com.example.accounting.ledger.application.総勘定元帳の照会;
import com.example.accounting.ledger.application.試算表の照会;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で、仕訳を訂正する。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳の訂正H2Test implements 仕訳の訂正の契約 {

    @Autowired
    private 下書きの保存 保存の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 仕訳の確定 確定の窓口;

    @Autowired
    private 仕訳の訂正 訂正の窓口;

    @Autowired
    private 仕訳の準備 準備;

    @Autowired
    private 試算表の照会 試算表の窓口;

    @Autowired
    private 総勘定元帳の照会 元帳の窓口;

    @BeforeEach
    void 用意する() {
        準備.用意する();
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbc);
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
    public 試算表の照会 試算表() {
        return 試算表の窓口;
    }

    @Override
    public 総勘定元帳の照会 元帳() {
        return 元帳の窓口;
    }
}
