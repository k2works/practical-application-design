package com.example.accounting.closing.application;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.仕訳の訂正;
import com.example.accounting.journal.application.期首残高の登録;

import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で、締めを承認する。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 締めの承認H2Test implements 締めの承認の契約 {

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
