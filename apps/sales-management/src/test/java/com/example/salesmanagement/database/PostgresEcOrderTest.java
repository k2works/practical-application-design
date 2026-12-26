package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.testsupport.同時に実行する;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 本番と同じ PostgreSQL で、アプリケーション用の利用者（追記だけの表に UPDATE を持たない）として、EC 注文を取り込めること、
 * 同じ注文番号を同時に受けても 1 件だけが取り込まれることを確かめる（US-36。Bolt 106-2）。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresEcOrderTest {

    private static final LocalDateTime 日時 = LocalDateTime.of(2030, 4, 1, 10, 0);

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private EC商品対応リポジトリ 対応;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("ecorder");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    private static EC注文 作る(String 番号, EC注文の状態 状態) {
        EC顧客 顧客 = EC顧客.作る("山田 太郎", "taro@example.com", "09012345678", true);
        EC注文の内容 内容 = EC注文の内容.作る(日時, "東京都千代田区1-1", 顧客,
                List.of(EC注文明細.作る("SKU-A", 2, 1000), EC注文明細.作る("SKU-B", 1, 500)));
        return new EC注文(new EC注文番号(番号), 内容, 状態);
    }

    private <T> T 取引で(java.util.function.Supplier<T> 処理) {
        return new TransactionTemplate(取引管理).execute(状態 -> 処理.get());
    }

    @Test
    void 取り込んだ注文を_そのまま読み戻せる() {
        String 番号 = "EC-" + UUID.randomUUID();

        boolean 取り込めた = 取引で(() -> 注文.取り込む(作る(番号, EC注文の状態.取込済)));

        assertThat(取り込めた).isTrue();
        EC注文 読んだ = 取引で(() -> 注文.探す(new EC注文番号(番号)).orElseThrow());
        assertThat(読んだ.状態()).isEqualTo(EC注文の状態.取込済);
        assertThat(読んだ.内容().明細().明細().count()).isEqualTo(2);
        assertThat(読んだ.内容().顧客().電話番号()).hasValueSatisfying(電話 -> assertThat(電話.値()).isEqualTo("09012345678"));
        assertThat(読んだ.内容().配送先()).isEqualTo("東京都千代田区1-1");
    }

    @Test
    void 同じ注文番号の二度目は_取り込まない() {
        String 番号 = "EC-" + UUID.randomUUID();
        取引で(() -> 注文.取り込む(作る(番号, EC注文の状態.取込済)));

        boolean 二度目 = 取引で(() -> 注文.取り込む(作る(番号, EC注文の状態.保留)));

        assertThat(二度目).isFalse();
        assertThat(取引で(() -> 注文.探す(new EC注文番号(番号)).orElseThrow().状態())).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 同じ注文番号を同時に受けても_取り込まれるのは_1_件だけ() throws InterruptedException {
        String 番号 = "EC-" + UUID.randomUUID();
        ConcurrentLinkedQueue<Boolean> 結果 = new ConcurrentLinkedQueue<>();

        同時に実行する.成功した数(6, () -> 結果.add(取引で(() -> 注文.取り込む(作る(番号, EC注文の状態.取込済)))));

        assertThat(結果).hasSize(6).containsOnlyOnce(true);
    }

    @Test
    void 別々の注文を_30_件同時に受けても_全部取り込まれる() throws InterruptedException {
        String 接頭 = "EC-" + UUID.randomUUID() + "-";
        java.util.concurrent.atomic.AtomicInteger 連番 = new java.util.concurrent.atomic.AtomicInteger();
        ConcurrentLinkedQueue<Boolean> 結果 = new ConcurrentLinkedQueue<>();

        long 成功 = 同時に実行する.成功した数(30,
                () -> 結果.add(取引で(() -> 注文.取り込む(作る(接頭 + 連番.incrementAndGet(), EC注文の状態.取込済)))));

        assertThat(成功).isEqualTo(30);
        assertThat(結果).hasSize(30).doesNotContain(false);
    }
    @Test
    void 状態は_履歴の最後の行から導く() {
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        取引で(() -> 注文.取り込む(作る(番号.値(), EC注文の状態.取込済)));

        取引で(() -> {
            注文.押さえる(番号);
            注文.状態を記録する(番号, EC注文の状態.顧客確定);
            return true;
        });
        取引で(() -> {
            注文.押さえる(番号);
            注文.状態を記録する(番号, EC注文の状態.取込済);
            return true;
        });

        assertThat(取引で(() -> 注文.探す(番号).orElseThrow().状態())).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 対応表は_新しい行が現在の対応になる() {
        String EC = "SKU-" + UUID.randomUUID();
        取引で(() -> {
            対応.対応を登録する(new EC商品コード(EC), new 商品コード("P-OLD"));
            return true;
        });
        取引で(() -> {
            対応.対応を登録する(new EC商品コード(EC), new 商品コード("P-NEW"));
            return true;
        });

        var 現在 = 取引で(() -> 対応.現在の対応());

        assertThat(現在.商品(new EC商品コード(EC))).contains(new 商品コード("P-NEW"));
    }
}
