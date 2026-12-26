package com.example.productionmanagement.identity.datasource;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

/** 監査ログだけが使う、小さな接続プール。業務の接続が足りないときも、監査ログを書けるようにする（NFR-A-21）。 */
@Configuration
public class 監査の接続の設定 {

    static final String 書き込み = "auditJdbcClient";

    private static final String プール = "auditDataSource";

    private static final int 接続の数 = 2;
    private static final long 待つ時間 = 3_000;

    /** 既定の候補から外し、業務の接続プールの自動設定を残す。 */
    @Bean(defaultCandidate = false)
    HikariDataSource auditDataSource(DataSourceProperties 接続先) {
        HikariDataSource 接続 = 接続先.initializeDataSourceBuilder().type(HikariDataSource.class).build();
        接続.setPoolName("audit");
        接続.setMaximumPoolSize(接続の数);
        接続.setMinimumIdle(0);
        接続.setConnectionTimeout(待つ時間);
        return 接続;
    }

    @Bean(defaultCandidate = false)
    JdbcClient auditJdbcClient(@Qualifier(プール) HikariDataSource 接続) {
        return JdbcClient.create(接続);
    }
}
