package com.example.salesmanagement.product.datasource;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.application.商品の照会;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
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
import java.time.Clock;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 商品データソースTest {

    @Autowired
    private 商品の登録 登録;

    @Autowired
    private 商品の照会 照会;

    @Autowired
    private Clock 時計;

    @Test
    void 登録した商品は採番されて名称の一部で見つかる() {
        商品 登録した = 登録.登録する(加工品("熟成ボンレスハム"), new 単価(new 金額(1200)));
        商品 次 = 登録.登録する(加工品("厚切りベーコン"), new 単価(new 金額(800)));

        assertThat(登録した.商品コード().値()).matches("PD\\d{6}");
        assertThat(次.商品コード()).isNotEqualTo(登録した.商品コード());
        assertThat(照会.店頭で販売できる商品を探す("ボンレス", LocalDate.now(時計)))
                .containsExactly(登録した);
        assertThat(照会.商品コードで探す(登録した.商品コード())).contains(登録した);
    }

    private static 商品の内容 加工品(String 名称) {
        return new 商品の内容(
                new 商品名(名称, "よみ"),
                new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て));
    }
}
