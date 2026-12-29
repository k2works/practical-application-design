package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC引当リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の要約;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫不足;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.必要な商品の一覧;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** EC 注文の引当・出荷指示・キャンセル時の引当の戻し（US-38）。在庫の窓口は差し替える。 */
@SpringBootTest
@ActiveProfiles("dev")
class EC注文の引当Test {

    @Autowired
    private EC注文の引当 引当;

    @Autowired
    private EC注文の一括引当 一括;

    @Autowired
    private EC注文のキャンセル キャンセル;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private EC顧客統合の照会 照会;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private EC引当リポジトリ 引当一覧;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @MockitoBean
    private 在庫の引当の窓口 窓口;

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

    private <T> T 取引なしで操作者として(Supplier<T> 処理) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("senmu", null, List.of()));
        try {
            return 処理.get();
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

    private EC注文番号 取込済の注文() {
        String 商品 = "SKU-" + UUID.randomUUID();
        操作者として(() -> 対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001")));
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る("引当 太郎", "h-" + UUID.randomUUID() + "@example.com", 電話, true),
                List.of(EC注文明細.作る(商品, 2, 500)));
        操作者として(() -> 取込.取り込む(番号, 内容));
        return 番号;
    }

    private 顧客番号 顧客() {
        String 電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        return 操作者として(() -> 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(電話), null)).顧客番号());
    }

    private EC注文番号 結んだ注文() {
        EC注文番号 番号 = 取込済の注文();
        顧客番号 相手 = 顧客();
        操作者として実行(() -> 統合.統合する(番号, 相手));
        return 番号;
    }

    private void 在庫は足りる(String... 引当番号) {
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString())).thenReturn(new 引当番号の一覧(List.of(引当番号)));
    }

    private EC注文の状態 状態(EC注文番号 番号) {
        return 注文.探す(番号).orElseThrow().状態();
    }

    @Test
    void 顧客を結んだ注文を引き当てると_引当済になり_引当番号を持つ() {
        在庫は足りる("AL-1");
        EC注文番号 番号 = 結んだ注文();

        EC引当の結果 結果 = 操作者として(() -> 引当.引き当てる(番号));

        assertThat(結果).isEqualTo(EC引当の結果.引当済);
        assertThat(状態(番号)).isEqualTo(EC注文の状態.引当済);
        assertThat(引当一覧.持っている引当(番号).番号の並び()).containsExactly("AL-1");
        verify(窓口).引き当てる(new 商品コード("PD000001"), 2, 番号.値());
    }

    @Test
    void 顧客を結んでいない注文は_引き当てず_状態も変わらない() {
        在庫は足りる("AL-1");
        EC注文番号 番号 = 取込済の注文();

        assertThatThrownBy(() -> 操作者として(() -> 引当.引き当てる(番号)))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("顧客を結んでから");

        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
        verify(窓口, never()).引き当てる(any(商品コード.class), anyInt(), anyString());
    }

    @Test
    void 在庫が足りなければ_引当待ちになり_足りるようになってから再引当で引当済になる() {
        EC注文番号 番号 = 結んだ注文();
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(false);

        assertThat(操作者として(() -> 引当.引き当てる(番号))).isEqualTo(EC引当の結果.引当待ち);
        assertThat(操作者として(() -> 引当.引き当てる(番号))).isEqualTo(EC引当の結果.引当待ち);
        assertThat(状態(番号)).isEqualTo(EC注文の状態.引当待ち);
        verify(窓口, never()).引き当てる(any(商品コード.class), anyInt(), anyString());

        在庫は足りる("AL-2");
        assertThat(操作者として(() -> 引当.引き当てる(番号))).isEqualTo(EC引当の結果.引当済);
        assertThat(状態(番号)).isEqualTo(EC注文の状態.引当済);
    }

    @Test
    void 引き当てた注文を_もう一度引き当てることはできない() {
        在庫は足りる("AL-1");
        EC注文番号 番号 = 結んだ注文();
        操作者として(() -> 引当.引き当てる(番号));

        assertThatThrownBy(() -> 操作者として(() -> 引当.引き当てる(番号))).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 引当済の注文をキャンセルすると_引当を戻してからキャンセルになる() {
        在庫は足りる("AL-1");
        EC注文番号 番号 = 結んだ注文();
        操作者として(() -> 引当.引き当てる(番号));

        var 結果 = 操作者として(() -> キャンセル.取り消す(番号));

        assertThat(結果).isEqualTo(キャンセルの結果.キャンセル済み);
        assertThat(状態(番号)).isEqualTo(EC注文の状態.キャンセル);
        verify(窓口).取り消す("AL-1");
        assertThat(引当一覧.持っている引当(番号).番号の並び()).isEmpty();
    }

    @Test
    void 出荷指示済の注文をキャンセルしても_引当を戻す() {
        在庫は足りる("AL-1");
        EC注文番号 番号 = 結んだ注文();
        操作者として(() -> 引当.引き当てる(番号));
        操作者として実行(() -> 引当.出荷を指示する(番号));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.出荷指示済);

        操作者として(() -> キャンセル.取り消す(番号));

        verify(窓口).取り消す("AL-1");
        assertThat(状態(番号)).isEqualTo(EC注文の状態.キャンセル);
    }

    @Test
    void 引当待ちと取込済のキャンセルでは_在庫の窓口を呼ばない() {
        EC注文番号 取込済 = 取込済の注文();
        EC注文番号 待ち = 結んだ注文();
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(false);
        操作者として(() -> 引当.引き当てる(待ち));

        操作者として(() -> キャンセル.取り消す(取込済));
        操作者として(() -> キャンセル.取り消す(待ち));

        verify(窓口, never()).取り消す(anyString());
        assertThat(状態(待ち)).isEqualTo(EC注文の状態.キャンセル);
    }

    @Test
    void 出荷を指示できるのは_引当済の注文だけ() {
        EC注文番号 番号 = 結んだ注文();

        assertThatThrownBy(() -> 操作者として実行(() -> 引当.出荷を指示する(番号))).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 引当のあとで統合を解除しても_引当は保たれ_統合待ちに出て_結び直せる() {
        在庫は足りる("AL-1");
        EC注文番号 番号 = 結んだ注文();
        操作者として(() -> 引当.引き当てる(番号));

        操作者として実行(() -> 統合.解除する(番号));

        assertThat(状態(番号)).isEqualTo(EC注文の状態.引当済);
        assertThat(引当一覧.持っている引当(番号).番号の並び()).containsExactly("AL-1");
        assertThat(照会.一覧().待ち().要約().map(EC注文の要約::番号)).contains(番号);
        顧客番号 別の顧客 = 顧客();
        操作者として実行(() -> 統合.統合する(番号, 別の顧客));
        assertThat(状態(番号)).isEqualTo(EC注文の状態.引当済);
    }

    @Test
    void 一括引当は_1件が断られても_ほかの注文を引き当てる() {
        在庫は足りる("AL-1");
        EC注文番号 良い = 結んだ注文();
        EC注文番号 結んでいない = 取込済の注文();

        List<引当の行結果> 結果 = 取引なしで操作者として(() -> 一括.引き当てる(List.of(結んでいない, 良い)).結果().toList());

        assertThat(結果.get(0).結果()).startsWith("対象外：");
        assertThat(結果.get(1).結果()).isEqualTo("引当済");
        assertThat(状態(良い)).isEqualTo(EC注文の状態.引当済);
    }

    @Test
    void 引当と出荷指示は_注文番号だけを監査に残し_個人情報を書かない() {
        在庫は足りる("AL-1");
        EC注文番号 番号 = 結んだ注文();
        clearInvocations(監査);

        操作者として(() -> 引当.引き当てる(番号));
        操作者として実行(() -> 引当.出荷を指示する(番号));

        ArgumentCaptor<記録の対象> 対象 = ArgumentCaptor.forClass(記録の対象.class);
        ArgumentCaptor<String> 備考 = ArgumentCaptor.forClass(String.class);
        verify(監査, times(2)).記録する(eq(監査操作.更新), 対象.capture(), 備考.capture());
        assertThat(対象.getAllValues()).allSatisfy(記録 -> {
            assertThat(記録.テーブル名()).isEqualTo("EC注文データ");
            assertThat(記録.レコードID()).isEqualTo(番号.値());
        });
        assertThat(備考.getAllValues()).containsExactly("EC 注文を引き当てた", "EC 注文の出荷を指示した");
        assertThat(備考.getAllValues()).noneMatch(文 -> 文.contains("引当 太郎") || 文.contains("東京都"));
    }

    @Test
    void 在庫が足りず引当待ちになったときも_監査に残る() {
        EC注文番号 番号 = 結んだ注文();
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(false);
        clearInvocations(監査);

        操作者として(() -> 引当.引き当てる(番号));

        ArgumentCaptor<String> 備考 = ArgumentCaptor.forClass(String.class);
        verify(監査, times(1)).記録する(eq(監査操作.更新), any(記録の対象.class), 備考.capture());
        assertThat(備考.getValue()).isEqualTo("EC 注文は、在庫が足りず引当待ち");
    }

    @Test
    void 一括引当は_足りると見たあとで在庫が足りなくなった注文を_対象外でなく引当待ちにする() {
        EC注文番号 番号 = 結んだ注文();
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString())).thenThrow(new 在庫不足("在庫が足りません。不足は 1 です"));

        List<引当の行結果> 結果 = 取引なしで操作者として(() -> 一括.引き当てる(List.of(番号)).結果().toList());

        assertThat(結果.get(0).結果()).isEqualTo("引当待ち");
        assertThat(状態(番号)).isEqualTo(EC注文の状態.引当待ち);
    }

    @Test
    void 一括引当は_同時の操作で失敗した注文があっても_ほかの注文を引き当てる() {
        EC注文番号 失敗 = 結んだ注文();
        EC注文番号 良い = 結んだ注文();
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString()))
                .thenThrow(new CannotAcquireLockException("lock"))
                .thenReturn(new 引当番号の一覧(List.of("AL-9")));

        List<引当の行結果> 結果 = 取引なしで操作者として(() -> 一括.引き当てる(List.of(失敗, 良い)).結果().toList());

        assertThat(結果.get(0).結果()).startsWith("対象外：").contains("もう一度");
        assertThat(結果.get(1).結果()).isEqualTo("引当済");
        assertThat(状態(失敗)).isEqualTo(EC注文の状態.取込済);
        assertThat(状態(良い)).isEqualTo(EC注文の状態.引当済);
    }

    @Test
    void 一括引当は_引当待ちにする側で同時の操作と重なっても_ほかの注文を続ける() {
        EC注文番号 不足 = 結んだ注文();
        EC注文番号 良い = 結んだ注文();
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        // 1 件目は、足りると見たあとで足りなくなる（在庫不足）。2 件目は引き当てられる
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString()))
                .thenThrow(new com.example.salesmanagement.shared.在庫不足("足りない"))
                .thenReturn(new 引当番号の一覧(List.of("AL-8")));
        // 引当待ちにする取引が、同時の操作と重なる
        doThrow(new CannotAcquireLockException("lock")).when(監査)
                .記録する(any(), any(), eq("EC 注文は、在庫が足りず引当待ち"));

        List<引当の行結果> 結果 = 取引なしで操作者として(() -> 一括.引き当てる(List.of(不足, 良い)).結果().toList());

        assertThat(結果.get(0).結果()).startsWith("対象外：").contains("もう一度");
        assertThat(結果.get(1).結果()).isEqualTo("引当済");
        assertThat(状態(良い)).isEqualTo(EC注文の状態.引当済);
    }
}
