package com.example.accounting.journal.application;

import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で、仕訳を検索する。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳一覧の照会H2Test implements 仕訳一覧の照会の契約 {

    @Autowired
    private 下書きの保存 保存の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 仕訳の確定 確定の窓口;

    @Autowired
    private 仕訳一覧の照会 照会の窓口;

    @Autowired
    private 仕訳の準備 準備の窓口;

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
    public 仕訳一覧の照会 照会() {
        return 照会の窓口;
    }

    @Override
    public 仕訳の準備 準備() {
        return 準備の窓口;
    }
}
