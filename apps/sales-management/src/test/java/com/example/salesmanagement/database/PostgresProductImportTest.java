package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.application.取込のファイル;
import com.example.salesmanagement.product.application.取込の商品;
import com.example.salesmanagement.product.application.取込の商品一覧;
import com.example.salesmanagement.product.application.商品の一括登録;
import com.example.salesmanagement.product.application.登録の仕方;
import com.example.salesmanagement.product.application.行の誤り一覧;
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
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、上限の 1,000 件を 1 分以内に一括登録できる（NFR-P-09）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresProductImportTest {

    @Autowired
    private 商品の一括登録 一括登録;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("import");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 千件を一分以内に登録できる() {
        String 印 = UUID.randomUUID().toString();
        List<取込の商品> 商品 = IntStream.rangeClosed(1, 1000).mapToObj(番 -> new 取込の商品(番 + 1,
                new 商品の内容(
                        new 商品名("一括" + 番 + "-" + 印, "いっかつ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(500)))).toList();
        long 開始 = System.nanoTime();

        int 件数 = 一括登録.登録する(
                new 取込のファイル(new 取込の商品一覧(商品), new 行の誤り一覧(List.of())),
                登録の仕方.全部の行が正しいときだけ).登録件数();

        Duration 時間 = Duration.ofNanos(System.nanoTime() - 開始);
        assertThat(件数).isEqualTo(1000);
        assertThat(時間).isLessThan(Duration.ofMinutes(1));
    }
}
