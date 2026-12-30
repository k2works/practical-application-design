package com.example.accounting.closing.application;

import com.example.accounting.journal.application.下書きの保存;

import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で、締めを申請する。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 締めの申請H2Test implements 締めの申請の契約 {

    @Autowired
    private 下書きの保存 保存の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 締めの申請 申請の窓口;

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
    public 締めの申請 申請() {
        return 申請の窓口;
    }
}
