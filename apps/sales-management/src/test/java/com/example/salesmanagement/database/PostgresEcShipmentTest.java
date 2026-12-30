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
import com.example.salesmanagement.ecorder.application.EC出荷の記録;
import com.example.salesmanagement.ecorder.application.EC注文のキャンセル;
import com.example.salesmanagement.ecorder.application.EC注文の引当;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC出荷;
import com.example.salesmanagement.ecorder.domain.EC引当リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品の温度帯の照会;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.売上の計上の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.必要な商品の一覧;
import com.example.salesmanagement.testsupport.同時に実行する;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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
 * 本番と同じ PostgreSQL で、EC 注文の出荷の記録の競合を確かめる（US-39。Bolt 111-2）。在庫の窓口は数える。
 * 競合の組（T118）：キャンセル × 出荷の記録、出荷の記録 × 出荷の記録。どの組でも「キャンセルした注文を出庫しない」
 * 「出荷した注文の引当を戻さない」「同じ注文は 1 回しか出庫しない」を守る。
 * 注文の排他（押さえる）を外すと、これらが赤になることを、一度確かめてある（T120）。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresEcShipmentTest {

    private static final int 繰り返し = 12;

    @Autowired
    private EC注文の引当 引当;

    @Autowired
    private EC注文のキャンセル キャンセル;

    @Autowired
    private EC出荷の記録 出荷;

    @Autowired
    private EC出荷リポジトリ 出荷一覧;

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

    @MockitoBean
    private 売上の計上の窓口 売上;

    @MockitoBean
    private 商品の温度帯の照会 温度帯;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("ecshipment");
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
        when(温度帯.温度帯(any(商品コード.class))).thenReturn(Optional.of("常温"));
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

    private EC注文番号 出荷指示済の注文() {
        EC注文番号 番号 = 結んだ注文();
        引当済にする(番号);
        取引で実行(() -> 引当.出荷を指示する(番号));
        return 番号;
    }

    private static int 出庫の期待(EC注文の状態 状態) {
        return 状態 == EC注文の状態.出荷済 ? 1 : 0;
    }

    private static int 戻しの期待(EC注文の状態 状態) {
        return 状態 == EC注文の状態.キャンセル ? 1 : 0;
    }

    private static 配送番号 配送番号() {
        return new 配送番号("TRK-" + Integer.toHexString(UUID.randomUUID().hashCode()));
    }

    @Test
    void キャンセルと出荷の記録が同時に来ても_どちらか片方だけが通り_出庫と引当の戻しが食い違わない() throws InterruptedException {
        在庫は足りる();
        for (int i = 0; i < 繰り返し; i++) {
            EC注文番号 番号 = 出荷指示済の注文();

            同時に実行する.業務上の失敗だけを許して成功した数(2, 交互に(
                    () -> 取引で実行(() -> 出荷.出荷する(番号, 配送番号())),
                    () -> 取引で実行(() -> キャンセル.取り消す(番号))));

            EC注文の状態 状態 = 取引で(() -> 注文.探す(番号).orElseThrow().状態());
            assertThat(状態).isIn(EC注文の状態.出荷済, EC注文の状態.キャンセル);
            assertThat(回数(番号.値(), "出庫する")).isEqualTo(出庫の期待(状態));
            assertThat(回数(番号.値(), "取り消す")).isEqualTo(戻しの期待(状態));
        }
    }

    @Test
    void 同じ注文の出荷を同時に記録しても_出庫は1回だけ() throws InterruptedException {
        在庫は足りる();
        for (int i = 0; i < 繰り返し; i++) {
            EC注文番号 番号 = 出荷指示済の注文();

            long 成功 = 同時に実行する.業務上の失敗だけを許して成功した数(6, () -> 取引で実行(() -> 出荷.出荷する(番号, 配送番号())));

            assertThat(成功).isEqualTo(1L);
            assertThat(回数(番号.値(), "出庫する")).isEqualTo(1);
            assertThat(取引で(() -> 出荷一覧.探す(番号))).isPresent();
            assertThat(取引で(() -> 注文.探す(番号).orElseThrow().状態())).isEqualTo(EC注文の状態.出荷済);
        }
    }

    @Test
    void 検索は_直近の件数より前の出荷も探せ_特殊文字を文字として扱う() {
        在庫は足りる();
        EC注文番号 古い = 出荷指示済の注文();
        配送番号 古い配送 = new 配送番号("TRK-OLD_" + UUID.randomUUID().toString().substring(0, 8));
        取引で実行(() -> 出荷.出荷する(古い, 古い配送));
        for (int i = 0; i < 3; i++) {
            EC注文番号 新しい = 出荷指示済の注文();
            取引で実行(() -> 出荷.出荷する(新しい, 配送番号()));
        }

        assertThat(直近の出荷の注文(3)).hasSize(3).doesNotContain(古い);
        assertThat(検索の結果の注文(古い配送.値(), 3)).containsExactly(古い);
        assertThat(検索の結果の注文("TRK-OLD_", 50)).contains(古い);
        // 「_」は 1 文字のワイルドカードではなく、文字そのもの（「TRK-O_D_」は、「TRK-OLD_」に合わない）
        assertThat(検索の結果の注文("TRK-O_D_", 50)).isEmpty();
        assertThat(検索の結果の注文("%", 50)).isEmpty();
    }

    private List<EC注文番号> 直近の出荷の注文(int 件数) {
        return 取引で(() -> 出荷一覧.直近の出荷(件数)).stream().map(EC出荷::注文).toList();
    }

    private List<EC注文番号> 検索の結果の注文(String 検索語, int 件数) {
        return 取引で(() -> 出荷一覧.検索する(検索語, 件数)).stream().map(EC出荷::注文).toList();
    }

    @Test
    void 出荷済の注文にキャンセルが来ても_状態を変えず_引当も戻さない() {
        在庫は足りる();
        EC注文番号 番号 = 出荷指示済の注文();
        取引で実行(() -> 出荷.出荷する(番号, 配送番号()));

        取引で実行(() -> キャンセル.取り消す(番号));

        assertThat(取引で(() -> 注文.探す(番号).orElseThrow().状態())).isEqualTo(EC注文の状態.出荷済);
        assertThat(回数(番号.値(), "取り消す")).isZero();
    }
}
