package com.example.salesmanagement;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境は、Docker を使わず、Java だけで動く（ADR-010）。 */
@SpringBootTest
@ActiveProfiles("dev")
class DevelopmentEnvironmentTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void H2に移行を適用して起動する() {
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM \"変更履歴データ\"", Integer.class))
                .isZero();
    }
}
