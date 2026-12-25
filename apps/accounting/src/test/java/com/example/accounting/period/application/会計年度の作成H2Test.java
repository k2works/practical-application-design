package com.example.accounting.period.application;

import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で、会計年度を作る。 */
@SpringBootTest
@ActiveProfiles("dev")
class 会計年度の作成H2Test implements 会計年度の作成の契約 {

    @Autowired
    private 会計年度の作成 作成の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbc);
    }

    @Override
    public 会計年度の作成 作成() {
        return 作成の窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }
}
