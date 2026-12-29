package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.ecorder.application.人が対応する注文の対応;
import com.example.salesmanagement.ecorder.application.人が対応する注文の照会;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセル;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセルリポジトリ;
import com.example.salesmanagement.testsupport.同時に実行する;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 本番と同じ PostgreSQL で、人が対応する注文の対応済み（G9）を確かめる。同じ注文を同時に対応済みにしても、
 * 対応の記録は 1 行だけで、一覧から外れる。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresEcHandledTest {

    @Autowired
    private 人が対応する注文の対応 対応;

    @Autowired
    private 人が対応する注文の照会 照会;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private 出荷後キャンセルリポジトリ キャンセル一覧;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("echandled");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    private <T> T 取引で(Supplier<T> 処理) {
        return new TransactionTemplate(取引管理).execute(状態 -> 処理.get());
    }

    private void 取引で実行(Runnable 処理) {
        取引で(() -> {
            処理.run();
            return true;
        });
    }

    private EC注文番号 人が対応する注文() {
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.of(2030, 4, 1, 10, 0), "東京都千代田区1-1",
                EC顧客.作る("山田 太郎", "taro@example.com", "09012345678", true),
                List.of(EC注文明細.作る("SKU-" + UUID.randomUUID(), 1, 500)));
        取引で実行(() -> {
            注文.取り込む(new EC注文(番号, 内容, EC注文の状態.出荷済));
            キャンセル一覧.記録する(new 出荷後キャンセル(番号, LocalDateTime.of(2030, 4, 2, 9, 0)));
        });
        return 番号;
    }

    private long 対応の行数(EC注文番号 番号) {
        Long 行数 = jdbc.queryForObject("""
                SELECT count(*) FROM "EC出荷後キャンセル対応データ" h
                JOIN "EC出荷後キャンセルデータ" c ON c."ID" = h."EC出荷後キャンセルID"
                JOIN "EC注文データ" o ON o."ID" = c."EC注文ID"
                WHERE o."EC注文番号" = ?""", Long.class, 番号.値());
        return Objects.requireNonNull(行数);
    }

    @Test
    void 取り消された出荷指示は_状態の履歴から導け_出荷指示の前のキャンセルは入らない() {
        EC注文番号 指示後 = new EC注文番号("EC-" + UUID.randomUUID());
        EC注文番号 指示前 = new EC注文番号("EC-" + UUID.randomUUID());
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.of(2030, 4, 1, 10, 0), "東京都千代田区1-1",
                EC顧客.作る("山田 太郎", "taro@example.com", "09012345678", true),
                List.of(EC注文明細.作る("SKU-" + UUID.randomUUID(), 1, 500)));
        取引で実行(() -> {
            注文.取り込む(new EC注文(指示後, 内容, EC注文の状態.取込済));
            注文.状態を記録する(指示後, EC注文の状態.引当済);
            注文.状態を記録する(指示後, EC注文の状態.出荷指示済);
            注文.状態を記録する(指示後, EC注文の状態.キャンセル);
            注文.取り込む(new EC注文(指示前, 内容, EC注文の状態.取込済));
            注文.状態を記録する(指示前, EC注文の状態.引当済);
            注文.状態を記録する(指示前, EC注文の状態.キャンセル);
        });

        var 取消 = 取引で(() -> 注文.取り消された出荷指示(20));

        assertThat(取消.並び()).extracting(c -> c.注文()).contains(指示後).doesNotContain(指示前);
    }

    @Test
    void 同じ注文を同時に対応済みにしても_対応の記録は1行だけで_一覧から外れる() throws InterruptedException {
        for (int i = 0; i < 5; i++) {
            EC注文番号 番号 = 人が対応する注文();

            同時に実行する.業務上の失敗だけを許して成功した数(6, () -> 取引で実行(() -> 対応.対応済みにする(番号)));

            assertThat(対応の行数(番号)).isEqualTo(1L);
            assertThat(取引で(() -> 照会.一覧().並び().stream().anyMatch(行 -> 行.番号().equals(番号)))).isFalse();
        }
    }
}
