package com.example.salesmanagement.product.presentation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.商品の更新;
import com.example.salesmanagement.product.application.商品の登録;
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
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** 商品の一覧（S-08）。販売終了した商品も出し、名称の一部で絞れる。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 商品一覧画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 登録;

    @Autowired
    private 商品の更新 更新;

    @Autowired
    private Clock 時計;

    @Test
    void 商品を名称の一部で絞って一覧し詳細へ進める() throws Exception {
        String 目印 = "一覧の目印" + UUID.randomUUID().toString().substring(0, 8);
        商品 商品 = 商品を登録する(目印);
        商品を登録する("別の" + UUID.randomUUID());

        mockMvc.perform(get("/products").param("q", 目印))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(目印)))
                .andExpect(content().string(Matchers.containsString("/products/" + 商品.商品コード().値())))
                .andExpect(content().string(Matchers.not(Matchers.containsString("別の"))));
    }

    @Test
    void 販売終了した商品も一覧に出て終了日が分かる() throws Exception {
        String 目印 = "終了の目印" + UUID.randomUUID().toString().substring(0, 8);
        商品 商品 = 商品を登録する(目印);
        LocalDate 終了日 = LocalDate.now(時計).plusDays(2);
        更新.販売終了にする(商品.商品コード(), 終了日);

        mockMvc.perform(get("/products").param("q", 目印))
                .andExpect(content().string(Matchers.containsString(目印)))
                .andExpect(content().string(Matchers.containsString(終了日.toString())));
    }

    @Test
    void 一覧に登録と削除の入口の区別がある() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("/products/new")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("削除"))));
    }

    @Test
    void 一覧の入口から更新を送る入力は無い() throws Exception {
        mockMvc.perform(post("/products/PD999999").with(csrf())).andExpect(status().is4xxClientError());
    }

    private 商品 商品を登録する(String 名称) {
        return 登録.登録する(
                new 商品の内容(
                        new 商品名(名称, "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(1200)));
    }
}
