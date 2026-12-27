package com.example.accounting.master.application;

import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で、取引先を変える。 */
@SpringBootTest
@ActiveProfiles("dev")
class 取引先の変更H2Test implements 取引先の変更の契約 {

    @Autowired
    private 取引先の登録 登録の窓口;

    @Autowired
    private 取引先の変更 変更の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbc);
    }

    @Override
    public 取引先の登録 登録() {
        return 登録の窓口;
    }

    @Override
    public 取引先の変更 変更() {
        return 変更の窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }
}
