package com.example.salesmanagement.security.datasource;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.security.domain.監査記録;
import com.example.salesmanagement.security.domain.監査記録リポジトリ;
import com.example.salesmanagement.security.domain.記録の結果;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 監査の書き込みは、業務の接続のプールが枯れていても書ける（ADR-021）。 */
@SpringBootTest(properties = {
        "spring.datasource.hikari.maximum-pool-size=2",
        "spring.datasource.hikari.connection-timeout=1000"})
@ActiveProfiles("dev")
class 監査の接続Test {

    @Autowired
    private DataSource 業務のデータソース;

    @Autowired
    private 監査記録リポジトリ 保管庫;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 業務の接続を持ったままでも監査の記録が書ける() throws SQLException {
        String レコードID = UUID.randomUUID().toString();
        監査記録 記録 = new 監査記録("pool-actor", 監査操作.閲覧, 記録の結果.成功,
                new 記録の対象("顧客マスタ", レコードID), LocalDateTime.of(2030, 4, 1, 10, 0), null);

        try (Connection 一本目 = 業務のデータソース.getConnection();
                Connection 二本目 = 業務のデータソース.getConnection()) {
            // 業務のプール（2 本）は、この 2 本で空になっている。同じプールからは、もう取れない。
            assertThat(一本目.isValid(1)).isTrue();
            assertThat(二本目.isValid(1)).isTrue();
            保管庫.記録する(記録);
        }

        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"レコードID\" = ?", Integer.class, レコードID))
                .isEqualTo(1);
    }
}
