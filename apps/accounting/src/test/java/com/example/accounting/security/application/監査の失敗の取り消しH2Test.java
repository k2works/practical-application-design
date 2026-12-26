package com.example.accounting.security.application;

import com.example.accounting.testsupport.記録の初期化;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境の H2 で確かめる。 */
@SpringBootTest
@ActiveProfiles("dev")
class 監査の失敗の取り消しH2Test extends 監査の失敗の取り消しの契約 {

    @Override
    void 記録を戻す(JdbcTemplate jdbc) {
        記録の初期化.戻す(jdbc);
    }
}
