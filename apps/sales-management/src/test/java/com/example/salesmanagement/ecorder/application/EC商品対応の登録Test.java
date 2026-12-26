package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 対応表に EC 商品を足すと、それだけで足りる保留の注文が取込済になる。 */
@SpringBootTest
@ActiveProfiles("dev")
class EC商品対応の登録Test {

    @Autowired
    private EC商品対応の登録 登録;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC注文リポジトリ 注文;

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

    private EC注文の内容 内容(String... EC商品) {
        List<EC注文明細> 明細 = Arrays.stream(EC商品).map(商品 -> EC注文明細.作る(商品, 1, 500)).toList();
        return EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る("山田 太郎", "taro@example.com", "090-1234-5678", true), 明細);
    }

    private EC注文の状態 状態(EC注文番号 番号) {
        return 注文.探す(番号).orElseThrow().状態();
    }

    @Test
    void 対応を登録すると_それだけで足りる保留の注文が取込済になる() {
        String 商品 = "SKU-" + UUID.randomUUID();
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        操作者として(() -> 取込.取り込む(番号, 内容(商品)));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.保留);

        int 件数 = 操作者として(() -> 登録.登録する(new EC商品コード(商品), new 商品コード("PD000001")));

        assertThat(件数).isGreaterThanOrEqualTo(1);
        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void まだ対応の無い商品が残る注文は_保留のまま() {
        String 登録する商品 = "SKU-" + UUID.randomUUID();
        String 残る商品 = "SKU-" + UUID.randomUUID();
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        操作者として(() -> 取込.取り込む(番号, 内容(登録する商品, 残る商品)));

        操作者として(() -> 登録.登録する(new EC商品コード(登録する商品), new 商品コード("PD000001")));

        assertThat(状態(番号)).isEqualTo(EC注文の状態.保留);
    }

    @Test
    void 保留でない注文は_対応の登録で変わらない() {
        String 商品 = "SKU-" + UUID.randomUUID();
        操作者として(() -> 登録.登録する(new EC商品コード(商品), new 商品コード("PD000001")));
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        操作者として(() -> 取込.取り込む(番号, 内容(商品)));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);

        操作者として(() -> 登録.登録する(new EC商品コード(商品), new 商品コード("PD000002")));

        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
    }
}
