package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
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
import com.example.salesmanagement.shared.EC購買履歴の照会;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 顧客の EC 購買履歴（G5・決定 2）。名寄せでいま結んでいる、出荷済の注文だけ。解除したら別の人の履歴から外れる。 */
@SpringBootTest
@ActiveProfiles("dev")
class EC購買履歴の確認Test {

    private static final LocalDateTime 出荷日時 = LocalDateTime.parse("2030-04-01T10:00:00");

    @Autowired
    private EC購買履歴の照会 履歴;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @MockitoSpyBean
    private EC注文リポジトリ 注文;

    @MockitoSpyBean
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
    void 結んでいる出荷済の注文が_出荷日と商品名と数量と金額で出る() {
        顧客番号 顧客 = 顧客を登録する();
        出荷済に結んだ注文(顧客);

        var 記録 = 操作者として(() -> 履歴.照会する(顧客, 10)).記録();

        assertThat(記録).hasSize(1);
        assertThat(記録.get(0).販売日()).isEqualTo(出荷日時.toLocalDate());
        assertThat(記録.get(0).数量()).isEqualTo("2");
        assertThat(記録.get(0).金額()).isEqualTo(1080);
        assertThat(記録.get(0).商品名()).isNotBlank();
        assertThat(履歴.購買がある(顧客)).isTrue();
    }

    @Test
    void 解除すると_その顧客の履歴から外れ_別の顧客に結び直すとそちらに出る() {
        顧客番号 最初 = 顧客を登録する();
        顧客番号 次 = 顧客を登録する();
        EC注文番号 番号 = 出荷済に結んだ注文(最初);

        操作者として実行(() -> 統合.解除する(番号, "取り違え"));
        assertThat(操作者として(() -> 履歴.照会する(最初, 10)).記録()).isEmpty();
        assertThat(履歴.購買がある(最初)).isFalse();

        操作者として実行(() -> 統合.統合する(番号, 次));
        assertThat(操作者として(() -> 履歴.照会する(次, 10)).記録()).hasSize(1);
        assertThat(操作者として(() -> 履歴.照会する(最初, 10)).記録()).isEmpty();
    }

    @Test
    void 出荷していない注文は_履歴に出ない() {
        顧客番号 顧客 = 顧客を登録する();
        EC注文番号 番号 = 注文を取り込む();
        操作者として実行(() -> 統合.統合する(番号, 顧客));

        assertThat(操作者として(() -> 履歴.照会する(顧客, 10)).記録()).isEmpty();
        assertThat(履歴.購買がある(顧客)).isFalse();
    }

    @Test
    void 注文が増えても_注文と出荷は注文ごとに読まず_まとめて読む() {
        顧客番号 顧客 = 顧客を登録する();
        出荷済に結んだ注文(顧客);
        出荷済に結んだ注文(顧客);
        出荷済に結んだ注文(顧客);
        clearInvocations(注文, 出荷);

        var 記録 = 操作者として(() -> 履歴.照会する(顧客, 10)).記録();

        assertThat(記録).hasSize(3);
        verify(注文, never()).探す(any(EC注文番号.class));
        verify(出荷, never()).探す(any(EC注文番号.class));
        verify(注文, times(1)).まとめて探す(anyList());
        verify(出荷, times(1)).まとめて探す(anyList());
    }

    @Test
    void 統合している注文が無い顧客でも_履歴は空で返る() {
        顧客番号 顧客 = 顧客を登録する();

        assertThat(操作者として(() -> 履歴.照会する(顧客, 10)).記録()).isEmpty();
        assertThat(履歴.購買がある(顧客)).isFalse();
    }

    @Test
    void 件数で切る() {
        顧客番号 顧客 = 顧客を登録する();
        出荷済に結んだ注文(顧客);
        出荷済に結んだ注文(顧客);

        assertThat(操作者として(() -> 履歴.照会する(顧客, 1)).記録()).hasSize(1);
    }
}
