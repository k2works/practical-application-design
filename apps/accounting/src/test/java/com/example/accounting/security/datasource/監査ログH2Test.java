package com.example.accounting.security.datasource;

import com.example.accounting.shared.監査ログ;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

/** 開発環境の H2 で、監査ログを残す。 */
@SpringBootTest
@ActiveProfiles("dev")
class 監査ログH2Test implements 監査ログの契約 {

    @Autowired
    private 監査ログ 窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbc);
    }

    @Override
    public 監査ログ 監査() {
        return 窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }

    @Override
    public TransactionTemplate 取引() {
        return transactionTemplate;
    }
}
