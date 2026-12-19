package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.application.ギフトセットの内容;
import com.example.salesmanagement.product.application.ギフトセットの構成の変更;
import com.example.salesmanagement.product.application.ギフトセットの照会;
import com.example.salesmanagement.product.application.ギフトセットの登録;
import com.example.salesmanagement.product.application.商品の更新;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import java.util.List;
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
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

/** 本番と同じ PostgreSQL で、アプリケーション用の利用者がギフトセットを登録し、一覧で読める。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresGiftSetTest {

    private static final 税の扱い 税 = new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);

    @Autowired
    private 商品の登録 単品の登録;

    @Autowired
    private ギフトセットの登録 登録;

    @Autowired
    private ギフトセットの照会 照会;

    @Autowired
    private ギフトセットの構成の変更 変更;

    @Autowired
    private 商品の更新 更新;

    @Autowired
    private TransactionTemplate トランザクション;

    @Autowired
    private 商品リポジトリ 商品一覧;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("giftset");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void ギフトセットを構成と一緒に登録して一覧で読める() {
        商品 中身 = 単品の登録.登録する(
                new 商品の内容(
                        new 商品名("中身-" + UUID.randomUUID(), "なかみ"),
                        new 取扱区分(商品区分.半調理品, 販売単位.個数売り, 温度帯.冷凍), 税),
                new 単価(new 金額(500)));
        String 名称 = "セット-" + UUID.randomUUID();

        商品 ギフト = 登録.登録する(new ギフトセットの内容(new 商品名(名称, "せっと"), 税, new 単価(new 金額(3000)), 規格と原価.なし(),
                new 構成明細の一覧(List.of(new 構成明細(中身.商品コード(), 3)))));

        assertThat(照会.一覧する())
                .filteredOn(表示 -> 表示.商品().商品コード().equals(ギフト.商品コード()))
                .singleElement()
                .satisfies(表示 -> {
                    assertThat(表示.商品().内容().扱い().温度帯()).isEqualTo(温度帯.冷凍);
                    assertThat(表示.内訳()).containsExactly(中身.内容().名称().名称() + " × 3");
                });
    }

    @Test
    void 構成を変えて版を足し構成商品の温度帯の変更に追随する() {
        商品 前 = 中身(温度帯.冷蔵);
        商品 後 = 中身(温度帯.冷蔵);
        商品 ギフト = 登録.登録する(new ギフトセットの内容(
                new 商品名("版のセット-" + UUID.randomUUID(), "せっと"), 税, new 単価(new 金額(3000)), 規格と原価.なし(),
                new 構成明細の一覧(List.of(new 構成明細(前.商品コード(), 1)))));

        変更.変更する(ギフト.商品コード(), 1, new 構成明細の一覧(List.of(new 構成明細(後.商品コード(), 2))));
        更新.更新する(後.商品コード(), 後.内容().名称(), 規格と原価.なし(), 温度帯.冷凍);

        assertThat(照会.詳細(ギフト.商品コード())).hasValueSatisfying(詳細 -> {
            assertThat(詳細.版の一覧()).hasSize(2);
            assertThat(詳細.ギフト().内容().扱い().温度帯()).isEqualTo(温度帯.冷凍);
        });
    }

    @Test
    void 構成の変更と構成商品の温度帯の変更が同時でも温度帯がそろう() throws Exception {
        商品 前 = 中身(温度帯.冷蔵);
        商品 後 = 中身(温度帯.冷蔵);
        商品 ギフト = 登録.登録する(new ギフトセットの内容(
                new 商品名("同時のセット-" + UUID.randomUUID(), "せっと"), 税, new 単価(new 金額(3000)), 規格と原価.なし(),
                new 構成明細の一覧(List.of(new 構成明細(前.商品コード(), 1)))));
        CountDownLatch 版を足した = new CountDownLatch(1);
        CountDownLatch 温度を変えた = new CountDownLatch(1);
        SecurityContext 専務 = SecurityContextHolder.getContext();

        try (ExecutorService 別の端末 = Executors.newFixedThreadPool(2)) {
            Future<?> 構成の変更 = 別の端末.submit(new DelegatingSecurityContextRunnable(() ->
                    トランザクション.executeWithoutResult(状態 -> {
                        変更.変更する(ギフト.商品コード(), 1,
                                new 構成明細の一覧(List.of(new 構成明細(後.商品コード(), 1))));
                        版を足した.countDown();
                        待つ(温度を変えた);
                    }), 専務));
            待つ(版を足した);
            Future<?> 温度の変更 = 別の端末.submit(new DelegatingSecurityContextRunnable(() -> {
                更新.更新する(後.商品コード(), 後.内容().名称(), 規格と原価.なし(), 温度帯.冷凍);
                温度を変えた.countDown();
            }, 専務));
            構成の変更.get(30, TimeUnit.SECONDS);
            温度の変更.get(30, TimeUnit.SECONDS);
        }

        assertThat(照会.詳細(ギフト.商品コード()))
                .hasValueSatisfying(詳細 -> assertThat(詳細.ギフト().内容().扱い().温度帯()).isEqualTo(温度帯.冷凍));
    }

    /** 相手が止められていると時間切れになる。そのときは、こちらが先に確定する。 */
    private static void 待つ(CountDownLatch 合図) {
        try {
            if (!合図.await(3, TimeUnit.SECONDS)) {
                Thread.onSpinWait();
            }
        } catch (InterruptedException 中断) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(中断);
        }
    }

    @Test
    void 販売した日の版を読む() {
        商品 前 = 中身(温度帯.冷蔵);
        商品 ギフト = 登録.登録する(new ギフトセットの内容(
                new 商品名("版の日付-" + UUID.randomUUID(), "せっと"), 税, new 単価(new 金額(3000)), 規格と原価.なし(),
                new 構成明細の一覧(List.of(new 構成明細(前.商品コード(), 1)))));
        変更.変更する(ギフト.商品コード(), 1, new 構成明細の一覧(List.of(new 構成明細(前.商品コード(), 2))));

        assertThat(商品一覧.構成の版を探す(ギフト.商品コード(), LocalDate.of(2999, 1, 1))).contains(2);
        assertThat(商品一覧.構成の版を探す(ギフト.商品コード(), LocalDate.of(2000, 1, 1))).contains(1);
        assertThat(商品一覧.構成の版を探す(前.商品コード(), LocalDate.of(2999, 1, 1))).isEmpty();
    }

    private 商品 中身(温度帯 温度) {
        return 単品の登録.登録する(
                new 商品の内容(
                        new 商品名("中身-" + UUID.randomUUID(), "なかみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度), 税),
                new 単価(new 金額(500)));
    }
}
