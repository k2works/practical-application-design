package com.example.accounting.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** 開発環境は、Docker を使わず、H2 に移行を適用して起動する（ADR-009）。 */
@SpringBootTest
@ActiveProfiles("dev")
class H2MigrationTest implements 変更ログの表の契約, 初期データと制約の契約 {

    @Autowired
    private DataSource dataSource;

    @Override
    public Connection 接続する() throws SQLException {
        return dataSource.getConnection();
    }

    @Test
    void 開発環境はH2で動く() throws SQLException {
        try (Connection connection = 接続する()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("H2");
        }
    }
}
