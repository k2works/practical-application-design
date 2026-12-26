package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.ecorder.application.EC商品対応の登録;
import com.example.salesmanagement.ecorder.application.EC注文の取込;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.同時に実行する;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * 対応表の登録と、その EC 商品を含む注文の取込が同時に来ても、注文が保留のまま取り残されないこと
 * （取込は対応表を読み、登録は保留の注文を探すため、排他が無いと互いに見落とす）。US-36。IT27 のレビュー対応。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresEcMappingRaceTest {

    private static final int 回数 = 12;

    @Autowired
    private EC商品対応の登録 登録;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private 商品の登録 商品登録;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("ecmaprace");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 対応の登録と注文の取込が同時でも_注文は取込済になる() {
        商品コード 商品 = 商品を用意する();

        assertThat(IntStream.range(0, 回数).mapToObj(回 -> 一度競わせる(商品))).containsOnly(EC注文の状態.取込済);
    }

    private EC注文の状態 一度競わせる(商品コード 商品) {
        String EC商品 = "SKU-RACE-" + UUID.randomUUID();
        EC注文番号 番号 = new EC注文番号("EC-RACE-" + UUID.randomUUID());
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.of(2030, 4, 1, 10, 0), "東京都千代田区1-1",
                EC顧客.作る("競合 検査", "race@example.com", "09011112222", true),
                List.of(EC注文明細.作る(EC商品, 1, 500)));
        AtomicInteger 順 = new AtomicInteger();
        try {
            long 成功 = 同時に実行する.成功した数(2, () -> 登録か取込(順, EC商品, 商品, 番号, 内容));
            assertThat(成功).isEqualTo(2);
        } catch (InterruptedException 中断) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(中断);
        }
        return 注文.探す(番号).orElseThrow().状態();
    }

    private void 登録か取込(AtomicInteger 順, String EC商品, 商品コード 商品, EC注文番号 番号, EC注文の内容 内容) {
        if (順.getAndIncrement() == 0) {
            登録.登録する(new EC商品コード(EC商品), 商品);
        } else {
            取込.取り込む(番号, 内容);
        }
    }

    private 商品コード 商品を用意する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("対応表の競合の検査-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード();
    }
}
