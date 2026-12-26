package com.example.accounting.security.application;

import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で、ログインを受け付ける。 */
@SpringBootTest
@ActiveProfiles("dev")
class ログインの受付H2Test implements ログインの受付の契約 {

    @Autowired
    private ログインの受付 窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbc);
    }

    @Override
    public ログインの受付 受付() {
        return 窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }
}
