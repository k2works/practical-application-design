package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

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
import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.concurrent.DelegatingSecurityContextExecutorService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、アプリケーション用の利用者が登録から確定まで行える。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresRetailSaleTest {

    @Autowired
    private 商品の登録 登録;

    @Autowired
    private 店頭販売の確定 確定;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", SalesDatabase::jdbcUrl);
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
