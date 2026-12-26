package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.application.EC顧客の統合;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.ecorder.domain.名寄せリポジトリ;
import com.example.salesmanagement.shared.顧客番号;
import com.example.salesmanagement.testsupport.同時に実行する;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 本番と同じ PostgreSQL で、アプリケーション用の利用者（追記だけの表に UPDATE を持たない）として、EC 顧客を統合・解除できること、
 * 同じ注文を同時に統合しても、統合の行は 1 件だけになることを確かめる（US-37。Bolt 107-2）。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresEcCustomerMatchTest {

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private 名寄せリポジトリ 名寄せ;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("ecmatch");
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

    private EC注文番号 取込済の注文() {
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.of(2030, 4, 1, 10, 0), "東京都千代田区1-1",
                EC顧客.作る("山田 太郎", "taro@example.com", "09012345678", true), List.of(EC注文明細.作る("SKU-A", 1, 500)));
        取引で(() -> 注文.取り込む(new EC注文(番号, 内容, EC注文の状態.取込済)));
        return 番号;
    }

    private 顧客番号 顧客を登録する() {
        String 電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        return 取引で(() -> 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(電話), null)).顧客番号());
    }

    @Test
    void 統合して解除すると_行が追記され_いまの統合先が導かれる() {
        EC注文番号 番号 = 取込済の注文();
        顧客番号 顧客 = 顧客を登録する();

        取引で実行(() -> 統合.統合する(番号, 顧客));
        assertThat(取引で(() -> 名寄せ.履歴(番号).現在の統合先())).contains(顧客);
        assertThat(取引で(() -> 注文.探す(番号).orElseThrow().状態())).isEqualTo(EC注文の状態.顧客確定);

        取引で実行(() -> 統合.解除する(番号));
        assertThat(取引で(() -> 名寄せ.履歴(番号).現在の統合先())).isEmpty();
        assertThat(取引で(() -> 名寄せ.履歴(番号).行())).hasSize(2);
        assertThat(取引で(() -> 注文.探す(番号).orElseThrow().状態())).isEqualTo(EC注文の状態.取込済);
    }

    @Test
    void 同じ注文を同時に統合しても_統合の行は_1_件だけ() throws InterruptedException {
        EC注文番号 番号 = 取込済の注文();
        顧客番号 顧客 = 顧客を登録する();

        long 成功 = 同時に実行する.業務上の失敗だけを許して成功した数(6, () -> 取引で実行(() -> 統合.統合する(番号, 顧客)));

        assertThat(成功).isEqualTo(1L);
        assertThat(取引で(() -> 名寄せ.履歴(番号).行())).hasSize(1);
    }
}
