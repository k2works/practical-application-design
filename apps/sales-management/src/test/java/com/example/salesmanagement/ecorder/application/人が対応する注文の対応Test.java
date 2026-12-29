package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.売上の計上の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.必要な商品の一覧;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 出荷後にキャンセルが来た注文を、人が対応済みにする（G9）。追記だけで、対応済みの注文は一覧から外れる。 */
@SpringBootTest
@ActiveProfiles("dev")
class 人が対応する注文の対応Test {

    @Autowired
    private 人が対応する注文の対応 対応;

    @Autowired
    private 人が対応する注文の照会 照会;

    @Autowired
    private EC注文のキャンセル キャンセル;

    @Autowired
    private EC注文の引当 引当;

    @Autowired
    private EC出荷の記録 出荷;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @MockitoBean
    private 在庫の引当の窓口 窓口;

    @MockitoBean
    private 売上の計上の窓口 売上;

    @MockitoSpyBean
    private 監査の記録 監査;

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

    /** 出荷まで終えた注文に、EC 側のキャンセルが来た（人が対応する注文）。 */
    private EC注文番号 人が対応する注文() {
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString())).thenReturn(new 引当番号の一覧(List.of("AL-1")));
        String 商品 = "SKU-" + UUID.randomUUID();
        操作者として(() -> 対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001")));
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る("対応 太郎", "t-" + UUID.randomUUID() + "@example.com", 電話, true),
                List.of(EC注文明細.作る(商品, 2, 500)));
        操作者として(() -> 取込.取り込む(番号, 内容));
        String 既存の電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        var 顧客 = 操作者として(() -> 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(既存の電話), null)).顧客番号());
        操作者として実行(() -> 統合.統合する(番号, 顧客));
        操作者として(() -> 引当.引き当てる(番号));
        操作者として実行(() -> 引当.出荷を指示する(番号));
        操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-" + UUID.randomUUID().toString().substring(0, 8))));
        操作者として(() -> キャンセル.取り消す(番号));
        return 番号;
    }

    private boolean 一覧にある(EC注文番号 番号) {
        return 操作者として(() -> 照会.一覧().並び().stream().anyMatch(行 -> 行.番号().equals(番号)));
    }

    @Test
    void 対応済みにすると_人が対応する注文の一覧から外れる() {
        EC注文番号 番号 = 人が対応する注文();
        assertThat(一覧にある(番号)).isTrue();

        操作者として実行(() -> 対応.対応済みにする(番号));

        assertThat(一覧にある(番号)).isFalse();
    }

    @Test
    void 対応済みにするのを繰り返しても_何も起きず_監査も1回だけ() {
        EC注文番号 番号 = 人が対応する注文();
        clearInvocations(監査);

        操作者として実行(() -> 対応.対応済みにする(番号));
        操作者として実行(() -> 対応.対応済みにする(番号));

        ArgumentCaptor<記録の対象> 対象 = ArgumentCaptor.forClass(記録の対象.class);
        ArgumentCaptor<String> 備考 = ArgumentCaptor.forClass(String.class);
        verify(監査, times(1)).記録する(eq(監査操作.更新), 対象.capture(), 備考.capture());
        assertThat(対象.getValue().テーブル名()).isEqualTo("EC注文データ");
        assertThat(対象.getValue().レコードID()).isEqualTo(番号.値());
        assertThat(備考.getValue()).isEqualTo("出荷後キャンセルの注文に対応した").doesNotContain("対応 太郎").doesNotContain("東京都");
    }

    @Test
    void 出荷後キャンセルが来ていない注文は_対応済みにできない() {
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());

        assertThatThrownBy(() -> 操作者として実行(() -> 対応.対応済みにする(番号)))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("人が対応する注文ではありません");
    }
}
