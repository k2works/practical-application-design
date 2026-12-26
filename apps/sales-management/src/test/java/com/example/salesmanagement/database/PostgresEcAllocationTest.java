package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.application.EC顧客の統合;
import com.example.salesmanagement.ecorder.application.EC注文のキャンセル;
import com.example.salesmanagement.ecorder.application.EC注文の引当;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC引当リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.必要な商品の一覧;
import com.example.salesmanagement.testsupport.同時に実行する;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 本番と同じ PostgreSQL で、EC 注文の引当の競合を確かめる（US-38。Bolt 110-3）。在庫の窓口は数える。
 * 競合の組（T118）：キャンセル × 引当、キャンセル × 出荷指示、引当 × 引当。どの組でも「キャンセルした注文が引当を
 * 持ち続けない（引いた数と戻した数が合う）」「同じ注文は 1 回しか引き当てない」を守る。
 * 注文の排他（押さえる）を外すと、これらが赤になることを、一度確かめてある（T120）。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresEcAllocationTest {

    private static final int 繰り返し = 12;

    @Autowired
    private EC注文の引当 引当;

    @Autowired
    private EC注文のキャンセル キャンセル;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private EC商品対応リポジトリ 対応;

    @Autowired
    private EC引当リポジトリ 引当一覧;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @MockitoBean
    private 在庫の引当の窓口 窓口;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("ecallocation");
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

    private void 在庫は足りる() {
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString()))
                .thenAnswer(呼び出し -> new 引当番号の一覧(List.of(引当番号(呼び出し.getArgument(2)))));
    }

    /** 顧客を結んだ、引き当てられる注文。 */
    private EC注文番号 結んだ注文() {
        String 商品 = "SKU-" + UUID.randomUUID();
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.of(2030, 4, 1, 10, 0), "東京都千代田区1-1",
                EC顧客.作る("山田 太郎", "taro@example.com", "09012345678", true),
                List.of(EC注文明細.作る(商品, 1, 500)));
        取引で実行(() -> {
            対応.対応を登録する(new EC商品コード(商品), new 商品コード("PD000001"));
            注文.取り込む(new EC注文(番号, 内容, EC注文の状態.取込済));
        });
        String 電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        var 顧客 = 取引で(() -> 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(電話), null)).顧客番号());
        取引で実行(() -> 統合.統合する(番号, 顧客));
        return 番号;
    }

    /** 呼ばれるたびに、一方と他方を交互に実行する処理。2 本を同時に走らせて、組の競合を作る。 */
    private static Runnable 交互に(Runnable 一方, Runnable 他方) {
        AtomicInteger 順 = new AtomicInteger();
        return () -> {
            if (順.getAndIncrement() % 2 == 0) {
                一方.run();
            } else {
                他方.run();
            }
        };
    }

    private void 引当済にする(EC注文番号 番号) {
        取引で実行(() -> 引当.引き当てる(番号));
    }

    /** 注文ごとに決まる、短い引当番号（表の列に収まる長さ）。 */
    private static String 引当番号(String 注文番号) {
        return "AL-" + Integer.toHexString(注文番号.hashCode());
    }

    private int 回数(String 注文番号, String 操作) {
        String 引数 = "引き当てる".equals(操作) ? 注文番号 : 引当番号(注文番号);
        return (int) mockingDetails(窓口).getInvocations().stream()
                .filter(呼び出し -> 呼び出し.getMethod().getName().equals(操作))
                .filter(呼び出し -> 呼び出し.getArguments()[呼び出し.getArguments().length - 1].equals(引数))
                .count();
    }

    private void キャンセルした注文は引当を持たない(EC注文番号 番号) {
        assertThat(取引で(() -> 注文.探す(番号).orElseThrow().状態())).isEqualTo(EC注文の状態.キャンセル);
        assertThat(取引で(() -> 引当一覧.持っている引当(番号).番号の並び().toList())).isEmpty();
        assertThat(回数(番号.値(), "取り消す")).isEqualTo(回数(番号.値(), "引き当てる"));
    }

    @Test
    void キャンセルと引当が同時に来ても_キャンセルした注文が引当を持ち続けない() throws InterruptedException {
        在庫は足りる();
        for (int i = 0; i < 繰り返し; i++) {
            EC注文番号 番号 = 結んだ注文();

            同時に実行する.業務上の失敗だけを許して成功した数(2, 交互に(
                    () -> 取引で実行(() -> 引当.引き当てる(番号)), () -> 取引で実行(() -> キャンセル.取り消す(番号))));

            キャンセルした注文は引当を持たない(番号);
        }
    }

    @Test
    void キャンセルと出荷指示が同時に来ても_キャンセルした注文が引当を持ち続けない() throws InterruptedException {
        在庫は足りる();
        for (int i = 0; i < 繰り返し; i++) {
            EC注文番号 番号 = 結んだ注文();
            引当済にする(番号);

            同時に実行する.業務上の失敗だけを許して成功した数(2, 交互に(
                    () -> 取引で実行(() -> 引当.出荷を指示する(番号)), () -> 取引で実行(() -> キャンセル.取り消す(番号))));

            キャンセルした注文は引当を持たない(番号);
        }
    }

    @Test
    void 同じ注文を同時に引き当てても_引当は1回だけ() throws InterruptedException {
        在庫は足りる();
        for (int i = 0; i < 繰り返し; i++) {
            EC注文番号 番号 = 結んだ注文();

            long 成功 = 同時に実行する.業務上の失敗だけを許して成功した数(6, () -> 取引で実行(() -> 引当.引き当てる(番号)));

            assertThat(成功).isEqualTo(1L);
            assertThat(回数(番号.値(), "引き当てる")).isEqualTo(1);
            assertThat(取引で(() -> 注文.探す(番号).orElseThrow().状態())).isEqualTo(EC注文の状態.引当済);
        }
    }
}
