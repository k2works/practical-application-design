package com.example.accounting.security.application;

import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で、利用者を管理する。 */
@SpringBootTest
@ActiveProfiles("dev")
class 利用者の管理H2Test implements 利用者の管理の契約 {

    @Autowired
    private ログインの受付 窓口;

    @Autowired
    private 利用者の管理 管理の窓口;

    @Autowired
    private パスワードの設定 設定の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbc);
    }

    @Override
    public 利用者の管理 管理() {
        return 管理の窓口;
    }

    @Override
    public パスワードの設定 設定() {
        return 設定の窓口;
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
