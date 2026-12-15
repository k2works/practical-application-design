package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.security.application.利用者の管理;
import com.example.salesmanagement.security.application.権限の変更;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.利用者の内容;
import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.役割の集まり;
import com.example.salesmanagement.security.domain.操作;
import com.example.salesmanagement.security.domain.操作の集まり;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.concurrent.DelegatingSecurityContextRunnable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

/** 本番と同じ PostgreSQL で、アプリケーション用の利用者が利用者を登録・変更・停止できる。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresUserManagementTest {

    @Autowired
    private 利用者の管理 管理;

    @Autowired
    private 権限の変更 権限;

    @Autowired
    private TransactionTemplate 業務のトランザクション;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("user_management");
        registry.add("spring.datasource.url", () -> url);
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

    @Test
    void 同時に互いの管理者を外しても管理者は残る() throws Exception {
        ログインID 専務 = new ログインID("senmu");
        利用者の内容 専務の内容 = 管理.利用者を見る(専務).orElseThrow().内容();
        ログインID もう1人 = new ログインID("pg-" + UUID.randomUUID().toString().substring(0, 8));
        管理.登録する(内容(もう1人, 役割.管理者));
        CountDownLatch 外した = new CountDownLatch(1);
        Runnable 専務を外す = new DelegatingSecurityContextRunnable(() -> {
            外した.countDown();
            管理.変更する(new 利用者の内容(専務, 専務の内容.氏名(), 専務の内容.部門コード(), 役割の集まり.of(役割.経理)));
        });
        try (ExecutorService 別の操作者 = Executors.newSingleThreadExecutor()) {
            Future<?> 後の操作 = 業務のトランザクション.execute(状態 -> {
                管理.変更する(内容(もう1人, 役割.経理));
                Future<?> 始めた操作 = 別の操作者.submit(専務を外す);
                待つ(外した);
                return 始めた操作;
            });
            assertThatThrownBy(() -> 後の操作.get(10, TimeUnit.SECONDS)).hasCauseInstanceOf(業務ルール違反.class);
            assertThat(管理.利用者を見る(専務).orElseThrow().内容().役割().役割一覧()).contains(役割.管理者);
        } finally {
            管理.変更する(専務の内容);
            管理.停止する(もう1人);
        }
    }

    /** 後の操作がロックの待ちに入るまで、先の操作のコミットを遅らせる。 */
    private static void 待つ(CountDownLatch 始まった) {
        try {
            assertThat(始まった.await(10, TimeUnit.SECONDS)).isTrue();
            assertThat(new CountDownLatch(1).await(1, TimeUnit.SECONDS)).isFalse();
        } catch (InterruptedException 割り込み) {
            throw new IllegalStateException(割り込み);
        }
    }

    private static 利用者の内容 内容(ログインID ログインID, 役割 役割) {
        return new 利用者の内容(ログインID, "PostgreSQL の利用者", "121000", 役割の集まり.of(役割));
    }
}
