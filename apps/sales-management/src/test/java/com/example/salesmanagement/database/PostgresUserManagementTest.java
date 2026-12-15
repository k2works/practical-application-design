package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.security.application.利用者の管理;
import com.example.salesmanagement.security.application.権限の変更;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者の内容;
import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.役割の集まり;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.security.domain.操作の集まり;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、アプリケーション用の利用者が利用者を登録・変更・停止できる。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresUserManagementTest {

    @Autowired
    private 利用者の管理 管理;

    @Autowired
    private 権限の変更 権限;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", SalesDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 登録して役割を変え停止できる() {
        ログインID ログインID = new ログインID("pg-" + UUID.randomUUID().toString().substring(0, 8));

        管理.登録する(内容(ログインID, 役割.経理));
        管理.変更する(内容(ログインID, 役割.店舗スタッフ));
        管理.停止する(ログインID);

        assertThat(管理.利用者を見る(ログインID).orElseThrow().停止中()).isTrue();
    }

    @Test
    void 役割に許す操作を変えて戻せる() {
        操作の集まり 変更前 = 権限.対応を見る().操作(役割.工場);

        権限.変える(役割.工場, 操作の集まり.of(操作.提案));
        assertThat(権限.対応を見る().操作(役割.工場)).isEqualTo(操作の集まり.of(操作.提案));
        権限.変える(役割.工場, 変更前);
    }

    private static 利用者の内容 内容(ログインID ログインID, 役割 役割) {
        return new 利用者の内容(ログインID, "PostgreSQL の利用者", "121000", 役割の集まり.of(役割));
    }
}
