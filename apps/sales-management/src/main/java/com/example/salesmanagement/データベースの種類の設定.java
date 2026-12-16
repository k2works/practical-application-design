package com.example.salesmanagement;

import java.util.Properties;
import org.apache.ibatis.mapping.DatabaseIdProvider;
import org.apache.ibatis.mapping.VendorDatabaseIdProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis に、接続しているデータベースの種類を教える。本番は PostgreSQL、開発とテストの既定は H2。
 * 書き方が違う SQL（競合時に何もしない INSERT など）を、種類ごとに書き分けるために使う。
 */
@Configuration
class データベースの種類の設定 {

    @Bean
    DatabaseIdProvider databaseIdProvider() {
        VendorDatabaseIdProvider 提供者 = new VendorDatabaseIdProvider();
        Properties 対応 = new Properties();
        対応.setProperty("PostgreSQL", "postgresql");
        対応.setProperty("H2", "h2");
        提供者.setProperties(対応);
        return 提供者;
    }
}
