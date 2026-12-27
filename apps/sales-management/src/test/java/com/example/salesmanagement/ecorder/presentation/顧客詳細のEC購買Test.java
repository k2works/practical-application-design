package com.example.salesmanagement.ecorder.presentation;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.application.EC商品対応の登録;
import com.example.salesmanagement.ecorder.application.EC注文の取込;
import com.example.salesmanagement.ecorder.application.EC顧客の統合;
import com.example.salesmanagement.ecorder.domain.EC出荷;
import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.ecorder.domain.配送方法;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 顧客の詳細（S-04）の購買履歴に、結んでいる出荷済の EC 注文が出て、解除すると外れる（G5・決定 2）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class 顧客詳細のEC購買Test {

    private static final LocalDateTime 出荷日時 = LocalDateTime.parse("2030-04-01T10:00:00");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private EC出荷リポジトリ 出荷;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private PlatformTransactionManager 取引管理;

    private <T> T 操作者として(Supplier<T> 処理) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("senmu", null, List.of()));
        try {
            return new TransactionTemplate(取引管理).execute(状態 -> 処理.get());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void 操作者として実行(Runnable 処理) {
        操作者として(() -> {
            処理.run();
            return true;
        });
    }

    private 顧客番号 顧客を登録する() {
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        return 操作者として(() -> 顧客登録.登録する(new 顧客名("履歴 顧客"), new 顧客識別(new 電話番号(電話), null)).顧客番号());
    }

    private EC注文番号 注文を取り込む() {
        String 商品 = "SKU-" + UUID.randomUUID();
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        String 電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        操作者として実行(() -> {
            対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001"));
            取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                    EC顧客.作る("履歴 太郎", "h-" + UUID.randomUUID() + "@example.com", 電話, true),
                    List.of(EC注文明細.作る(商品, 2, 1080))));
        });
        return 番号;
    }

    private EC注文番号 出荷済に結んだ注文(顧客番号 顧客) {
        EC注文番号 番号 = 注文を取り込む();
        操作者として実行(() -> {
            統合.統合する(番号, 顧客);
            注文.状態を記録する(番号, EC注文の状態.出荷済);
            出荷.記録する(new EC出荷(番号, 配送方法.常温便, new 配送番号("TRK-H"), 出荷日時));
        });
        return 番号;
    }

    @Test
    @WithMockUser("senmu")
    void 結んだ出荷済の注文は_顧客の詳細の購買履歴に出て_初回でなくなり_解除すると外れる() throws Exception {
        顧客番号 顧客 = 顧客を登録する();
        EC注文番号 番号 = 出荷済に結んだ注文(顧客);

        mockMvc.perform(get("/customers/" + 顧客.値())).andExpect(status().isOk())
                .andExpect(content().string(containsString("2030-04-01")))
                .andExpect(content().string(containsString("1,080 円")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("初回</p>"))));

        操作者として実行(() -> 統合.解除する(番号, "取り違え"));

        mockMvc.perform(get("/customers/" + 顧客.値()))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("1,080 円"))));
    }
}
