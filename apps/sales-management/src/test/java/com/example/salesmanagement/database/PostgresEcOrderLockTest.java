package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.application.EC出荷の記録;
import com.example.salesmanagement.ecorder.application.EC注文のキャンセル;
import com.example.salesmanagement.ecorder.application.EC注文の引当;
import com.example.salesmanagement.ecorder.application.EC顧客の統合;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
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
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 本番と同じ PostgreSQL で、EC 注文を変える操作（顧客の統合の解除・引当・出荷指示・出荷の記録・キャンセル）が、
 * 同じ注文の鍵を共有していることを確かめる（IT28 のレビュー。T126）。
 * 競合の結果は、どの順に並べても正しい最終の状態になり、最終の状態だけでは「鍵が無い」ことが見えない（解除と引当は、
 * どちらが先でも同じ状態に行き着く）。そこで、別の取引が注文の鍵を持っている間、その操作が待たされ、鍵が放されたあとで
 * 終わることを確かめる。操作の中の鍵（注文の排他）を外すと、待たずに終わるので赤になる（外して赤になることを確かめた。T120）。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresEcOrderLockTest {

    private static final long 待つ時間のミリ秒 = 1500;

    @Autowired
    private EC注文の引当 引当;

    @Autowired
    private EC注文のキャンセル キャンセル;

    @Autowired
    private EC出荷の記録 出荷;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private com.example.salesmanagement.ecorder.application.配送依頼の出力 出力;

    @Autowired
    private com.example.salesmanagement.ecorder.application.配送番号の訂正 訂正;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private EC商品対応リポジトリ 対応;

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
        String url = SalesDatabase.専用のDB("eclock");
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
                .thenAnswer(呼び出し -> new 引当番号の一覧(List.of("AL-" + Integer.toHexString(呼び出し.getArgument(2).hashCode()))));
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

    private EC注文番号 引当済の注文() {
        EC注文番号 番号 = 結んだ注文();
        取引で実行(() -> 引当.引き当てる(番号));
        return 番号;
    }

    private EC注文番号 出荷指示済の注文() {
        EC注文番号 番号 = 引当済の注文();
        取引で実行(() -> 引当.出荷を指示する(番号));
        return 番号;
    }

    /**
     * 別の取引が注文の鍵を持っている間、操作が待たされ、鍵が放されたあとで終わる（業務上の断りで終わってもよい）。
     */
    private void 鍵を持たれている間は待つ(EC注文番号 番号, Consumer<EC注文番号> 操作) throws Exception {
        鍵を持たれている間は待つ(() -> 注文.押さえる(番号), () -> 操作.accept(番号));
    }

    // 待ちが終わらないときも、shutdownNow で残さず止める（finally）。try-with-resources だと、終わりを待ってしまう
    @SuppressWarnings("PMD.CloseResource")
    private Throwable 鍵を持たれている間は待つ(Runnable 鍵を取る, Runnable 操作) throws Exception {
        var 認証 = SecurityContextHolder.getContext().getAuthentication();
        CountDownLatch 押さえた = new CountDownLatch(1);
        CountDownLatch 放す = new CountDownLatch(1);
        ExecutorService 実行者 = Executors.newFixedThreadPool(2);
        try {
            Future<?> 鍵の持ち主 = 実行者.submit(() -> 取引で実行(() -> {
                鍵を取る.run();
                押さえた.countDown();
                待つ(放す);
            }));
            assertThat(押さえた.await(10, TimeUnit.SECONDS)).as("鍵を取れた").isTrue();

            Future<?> 待たされる側 = 実行者.submit(() -> 認証つきで実行(認証, 操作));
            assertThatThrownBy(() -> 待たされる側.get(待つ時間のミリ秒, TimeUnit.MILLISECONDS))
                    .as("鍵を持たれている間は、操作が終わらない")
                    .isInstanceOf(TimeoutException.class);

            放す.countDown();
            鍵の持ち主.get(10, TimeUnit.SECONDS);
            return 終わるのを待つ(待たされる側);
        } finally {
            放す.countDown();
            実行者.shutdownNow();
        }
    }

    private void 認証つきで実行(org.springframework.security.core.Authentication 認証, Runnable 操作) {
        SecurityContextHolder.getContext().setAuthentication(認証);
        try {
            取引で実行(操作);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private static void 待つ(CountDownLatch 放す) {
        try {
            放す.await(20, TimeUnit.SECONDS);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }

    /** 待たされた側の結果。成功なら null、業務上の断りならその例外（それ以外の失敗は、ここで赤にする）。 */
    private static Throwable 終わるのを待つ(Future<?> 待たされる側) throws Exception {
        try {
            待たされる側.get(10, TimeUnit.SECONDS);
            return null;
        } catch (ExecutionException 失敗) {
            assertThat(失敗.getCause()).as("鍵が放されたあとの断りは、業務上のもの").isInstanceOf(業務ルール違反.class);
            return 失敗.getCause();
        }
    }

    /** 鍵を持つ取引が、鍵を持ったまま注文をキャンセルにする。 */
    private Runnable 鍵を持ってキャンセルにする(EC注文番号 番号) {
        var 認証 = SecurityContextHolder.getContext().getAuthentication();
        return () -> {
            // 別のスレッドで動くので、操作者の認証を渡す（状態の記録は、操作者を残す）
            SecurityContextHolder.getContext().setAuthentication(認証);
            try {
                注文.押さえる(番号);
                注文.状態を記録する(番号, EC注文の状態.キャンセル);
            } finally {
                SecurityContextHolder.clearContext();
            }
        };
    }

    private EC注文の状態 状態(EC注文番号 番号) {
        return 取引で(() -> 注文.探す(番号).orElseThrow().状態());
    }

    @Test
    void 引当は_待っている間にキャンセルされたら_状態を読み直して断られ_キャンセルのまま() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();

        Throwable 結果 = 鍵を持たれている間は待つ(鍵を持ってキャンセルにする(番号), () -> 引当.引き当てる(番号));

        assertThat(結果).as("キャンセル後の状態を読んで断られる").isInstanceOf(業務ルール違反.class);
        assertThat(状態(番号)).isEqualTo(EC注文の状態.キャンセル);
        verify(窓口, never()).引き当てる(any(商品コード.class), anyInt(), eq(番号.値()));
    }

    @Test
    void 出荷の記録は_待っている間にキャンセルされたら_状態を読み直して断られ_出庫もしない() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 出荷指示済の注文();

        Throwable 結果 = 鍵を持たれている間は待つ(鍵を持ってキャンセルにする(番号),
                () -> 出荷.出荷する(番号, new 配送番号("TRK-" + Integer.toHexString(UUID.randomUUID().hashCode()))));

        assertThat(結果).as("キャンセル後の状態を読んで断られる").isInstanceOf(業務ルール違反.class);
        assertThat(状態(番号)).isEqualTo(EC注文の状態.キャンセル);
        verify(窓口, never()).出庫する("AL-" + Integer.toHexString(番号.値().hashCode()));
    }

    @Test
    void 配送依頼の出力は_出力の鍵を待つ() throws Exception {
        鍵を持たれている間は待つ(() -> 注文.配送依頼の出力を押さえる(), () -> 出力.出力する());
    }

    @Test
    void 配送番号の訂正は_同じ注文の鍵を待つ() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 引当済の注文();

        鍵を持たれている間は待つ(番号, n -> 訂正.訂正する(n, new com.example.salesmanagement.ecorder.domain.配送番号("TRK-LOCK")));
    }

    @Test
    void 統合の解除は_同じ注文の鍵を待つ() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();

        鍵を持たれている間は待つ(番号, n -> 統合.解除する(n));
    }

    @Test
    void 引当は_同じ注文の鍵を待つ() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();

        鍵を持たれている間は待つ(番号, n -> 引当.引き当てる(n));
    }

    @Test
    void 出荷指示は_同じ注文の鍵を待つ() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 引当済の注文();

        鍵を持たれている間は待つ(番号, n -> 引当.出荷を指示する(n));
    }

    @Test
    void 出荷の記録は_同じ注文の鍵を待つ() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 出荷指示済の注文();

        鍵を持たれている間は待つ(番号, n -> 出荷.出荷する(n, new 配送番号("TRK-" + Integer.toHexString(UUID.randomUUID().hashCode()))));
    }

    @Test
    void キャンセルは_同じ注文の鍵を待つ() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 引当済の注文();

        鍵を持たれている間は待つ(番号, n -> キャンセル.取り消す(n));
    }
}
