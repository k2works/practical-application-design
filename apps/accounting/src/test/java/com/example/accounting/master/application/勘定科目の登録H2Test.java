package com.example.accounting.master.application;

import com.example.accounting.master.domain.勘定科目リポジトリ;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で、勘定科目を登録する。 */
@SpringBootTest
@ActiveProfiles("dev")
class 勘定科目の登録H2Test implements 勘定科目の登録の契約 {

    @Autowired
    private 勘定科目の登録 登録の窓口;

    @Autowired
    private 勘定科目リポジトリ リポジトリ;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbc);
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
