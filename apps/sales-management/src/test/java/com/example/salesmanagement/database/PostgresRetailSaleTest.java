package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doAnswer;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.retail.application.店頭販売の確定;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.支払手段;
import com.example.salesmanagement.retail.domain.確定要求の内容違い;
import com.example.salesmanagement.shared.購買履歴の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/** 本番と同じ PostgreSQL で、アプリケーション用の利用者が登録から確定まで行える。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresRetailSaleTest {

    @Autowired
    private 商品の登録 登録;

    @Autowired
    private 店頭販売の確定 確定;

    @MockitoSpyBean
    private 店頭販売リポジトリ 販売一覧;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 購買履歴の照会 履歴;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        // 商品と販売を増やすので、初期データを確かめるテストに影響しないよう DB を分ける（T10）。
        String url = SalesDatabase.専用のDB("retail_sale");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 商品を登録して販売を確定できる() {
        商品 ハム = 登録する("PostgreSQL のハム");

        記録した販売 販売 = 確定.確定する(
                UUID.randomUUID(), new 下書き(List.of(new 下書きの行(ハム.商品コード(), 2))));

        assertThat(販売.番号().値()).startsWith("TS-");
        assertThat(販売.金額().税込()).isEqualTo(new 金額(2592));
    }

    @Test
    void 顧客と支払手段つきで確定でき_再送は同じ記録を返し_履歴に出て_顧客違いの再送は断られる() {
        商品 ハム = 登録する("顧客つきのハム");
        顧客番号 顧客 = 顧客登録.登録する(new 顧客名("紐づけ PG"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
        UUID 確定要求ID = UUID.randomUUID();
        下書き 内容 = new 下書き(List.of(new 下書きの行(ハム.商品コード(), 1)));
        会計の付帯 付帯 = new 会計の付帯(顧客, 支払手段.キャッシュレス);

        記録した販売 最初 = 確定.確定する(確定要求ID, 内容, 付帯);
        記録した販売 再送 = 確定.確定する(確定要求ID, 内容, 付帯);

        assertThat(再送).isEqualTo(最初);
        assertThat(履歴.照会する(顧客, 10).初回である()).isFalse();
        assertThat(jdbc.queryForObject(
                "SELECT CAST(\"支払手段\" AS VARCHAR) || ':' || \"顧客枝番\" FROM \"店頭販売データ\""
                        + " WHERE \"確定要求ID\" = CAST(? AS UUID)",
                String.class, 確定要求ID.toString())).isEqualTo("キャッシュレス:00");
        assertThatThrownBy(() -> 確定.確定する(確定要求ID, 内容, 会計の付帯.なし)).isInstanceOf(確定要求の内容違い.class);
    }

    @Test
    void 存在しない顧客は断られ外部キーの例外にならない() {
        商品 ハム = 登録する("顧客なしのハム");

        下書き 内容 = new 下書き(List.of(new 下書きの行(ハム.商品コード(), 1)));
        会計の付帯 付帯 = new 会計の付帯(new 顧客番号("CST999997"), null);
        UUID 確定要求ID = UUID.randomUUID();

        assertThatThrownBy(() -> 確定.確定する(確定要求ID, 内容, 付帯))
                .isInstanceOf(業務ルール違反.class).hasMessage("顧客が見つかりません");
    }

    @Test
    void 計量売りの253gを確定すると重量とg単位が記録され売上の本体は2274円() {
        商品 豚ロース = 登録.登録する(
                new 商品の内容(
                        new 商品名("PostgreSQL の豚ロース", "ぶたろーす"),
                        new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(899)));
        UUID 確定要求ID = UUID.randomUUID();

        記録した販売 販売 = 確定.確定する(確定要求ID, new 下書き(List.of(new 下書きの行(豚ロース.商品コード(), 253))));

        assertThat(販売.金額().本体()).isEqualTo(new 金額(2274));
        assertThat(販売.金額().税込()).isEqualTo(new 金額(2455));
        assertThat(jdbc.queryForList(
                "SELECT CAST(d.\"数量\" AS INTEGER) || d.\"単位\" FROM \"店頭販売明細\" d"
                        + " JOIN \"店頭販売データ\" r ON r.\"ID\" = d.\"店頭販売ID\""
                        + " WHERE r.\"確定要求ID\" = CAST(? AS UUID)",
                String.class, 確定要求ID.toString())).containsExactly("253g");
        assertThat(jdbc.queryForObject(
                "SELECT s.\"売上金額\" FROM \"売上データ\" s JOIN \"店頭販売データ\" r ON s.\"店頭販売ID\" = r.\"ID\""
                        + " WHERE r.\"確定要求ID\" = CAST(? AS UUID)",
                Long.class, 確定要求ID.toString())).isEqualTo(2274L);
    }

    /** 2 つの要求がどちらも「未記録」を読んでから記録に進ませ、必ず競合させる。 */
    @Test
    void 同時に記録して競合した要求は先に記録した販売を返す() throws Exception {
        商品 ハム = 登録する("競合して売るハム");
        下書き 内容 = new 下書き(List.of(new 下書きの行(ハム.商品コード(), 1)));
        UUID 確定要求ID = UUID.randomUUID();
        // 2 回目までの読み取りが両方そろうまで待つ。3 回目以降は待たない。
        CountDownLatch 両方が読むまで = new CountDownLatch(2);
        AtomicInteger 読んだ回数 = new AtomicInteger();
        doAnswer(呼び出し -> {
            Object 結果 = 呼び出し.callRealMethod();
            読んだ回数.incrementAndGet();
            両方が読むまで.countDown();
            assertThat(両方が読むまで.await(10, TimeUnit.SECONDS)).isTrue();
            return 結果;
        }).when(販売一覧).探す(確定要求ID);
        Callable<記録した販売> 要求 = () -> 確定.確定する(確定要求ID, 内容);

        try (ExecutorService 並行 =
                new DelegatingSecurityContextExecutorService(Executors.newFixedThreadPool(2))) {
            List<Future<記録した販売>> 応答 = 並行.invokeAll(List.of(要求, 要求));

            assertThat(応答.get(0).get()).isEqualTo(応答.get(1).get());
        }
        // 最初の 2 回に加えて、競合した側が記録済みを読み直す。
        assertThat(読んだ回数).hasValue(3);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM \"店頭販売データ\" WHERE \"確定要求ID\" = CAST(? AS UUID)",
                Integer.class, 確定要求ID.toString())).isEqualTo(1);
    }

    private 商品 登録する(String 名称) {
        return 登録.登録する(
                new 商品の内容(
                        new 商品名(名称, "はむ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(1200)));
    }

    /** 応答が遅くて、端末が同じ要求を重ねて送った場合。 */
    @Test
    void 同じ確定要求が同時に届いても記録は1件() throws Exception {
        商品 ハム = 登録する("同時に売るハム");
        下書き 内容 = new 下書き(List.of(new 下書きの行(ハム.商品コード(), 1)));
        try (ExecutorService 並行 =
                new DelegatingSecurityContextExecutorService(Executors.newFixedThreadPool(2))) {
            for (int 回 = 0; 回 < 10; 回++) {
                UUID 確定要求ID = UUID.randomUUID();
                Callable<記録した販売> 要求 = () -> 確定.確定する(確定要求ID, 内容);

                List<Future<記録した販売>> 応答 = 並行.invokeAll(List.of(要求, 要求));

                assertThat(応答.get(0).get()).isEqualTo(応答.get(1).get());
            }
        }
    }
}
