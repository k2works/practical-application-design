package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC引当リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.shared.出荷後の統合解除の権限;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.EC売上の行の一覧;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.売上の計上の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.必要な商品の一覧;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** EC 注文の出荷の記録（US-39）。配送番号を入れて、出庫・出荷の記録・出荷済にする。在庫の窓口は差し替える。 */
@SpringBootTest
@ActiveProfiles("dev")
class EC出荷の記録Test {

    @Autowired
    private EC注文の引当 引当;

    @Autowired
    private EC注文の一括引当 一括;

    @Autowired
    private EC注文のキャンセル キャンセル;

    @Autowired
    private EC出荷の記録 出荷;

    @Autowired
    private EC出荷リポジトリ 出荷一覧;

    @Autowired
    private 人が対応する注文の照会 人が対応;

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

    @MockitoBean
    private 売上の計上の窓口 売上;

    @MockitoBean
    private 出荷後の統合解除の権限 解除の権限;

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

    private EC注文番号 出荷指示済の注文() {
        在庫は足りる("AL-1");
        EC注文番号 番号 = 結んだ注文();
        操作者として(() -> 引当.引き当てる(番号));
        操作者として実行(() -> 引当.出荷を指示する(番号));
        return 番号;
    }

    @Test
    void 配送番号を入れて出荷を記録すると_出庫し_出荷を記録し_出荷済になる() {
        EC注文番号 番号 = 出荷指示済の注文();

        操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-001")));

        assertThat(状態(番号)).isEqualTo(EC注文の状態.出荷済);
        verify(窓口).出庫する("AL-1");
        verify(売上).出荷から計上する(eq(番号.値()), any(java.time.LocalDate.class), any(EC売上の行の一覧.class));
        var 記録 = 出荷一覧.探す(番号).orElseThrow();
        assertThat(記録.配送番号().値()).isEqualTo("TRK-001");
        assertThat(記録.配送方法()).isNotNull();
    }

    @Test
    void 出荷の記録は_注文番号だけを監査に残し_配送番号や個人情報を書かない() {
        EC注文番号 番号 = 出荷指示済の注文();
        clearInvocations(監査);

        操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-AUDIT")));

        ArgumentCaptor<記録の対象> 対象 = ArgumentCaptor.forClass(記録の対象.class);
        ArgumentCaptor<String> 備考 = ArgumentCaptor.forClass(String.class);
        verify(監査, atLeastOnce()).記録する(eq(監査操作.更新), 対象.capture(), 備考.capture());
        assertThat(対象.getAllValues()).anySatisfy(記録 -> {
            assertThat(記録.テーブル名()).isEqualTo("EC注文データ");
            assertThat(記録.レコードID()).isEqualTo(番号.値());
        });
        assertThat(備考.getAllValues()).contains("EC 注文の出荷を記録した");
        assertThat(備考.getAllValues())
                .noneMatch(文 -> 文.contains("TRK-AUDIT") || 文.contains("引当 太郎") || 文.contains("東京都"));
    }

    @Test
    void 出荷指示の前の注文は_出荷を記録できず_出庫もしない() {
        在庫は足りる("AL-1");
        EC注文番号 番号 = 結んだ注文();
        操作者として(() -> 引当.引き当てる(番号));

        assertThatThrownBy(() -> 操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-002"))))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("出荷指示済");

        assertThat(状態(番号)).isEqualTo(EC注文の状態.引当済);
        verify(窓口, never()).出庫する(anyString());
        assertThat(出荷一覧.探す(番号)).isEmpty();
    }

    @Test
    void 出荷済の注文を管理者が解除しても_出荷済のままで_再び引当も出荷もできない() {
        when(解除の権限.持つ()).thenReturn(true);
        EC注文番号 番号 = 出荷指示済の注文();
        操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-007")));
        顧客番号 別の顧客 = 顧客();

        操作者として実行(() -> 統合.解除する(番号, "取り違え"));
        操作者として実行(() -> 統合.統合する(番号, 別の顧客));

        assertThat(状態(番号)).isEqualTo(EC注文の状態.出荷済);
        assertThatThrownBy(() -> 操作者として(() -> 引当.引き当てる(番号))).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-008"))))
                .isInstanceOf(業務ルール違反.class);
        assertThat(出荷一覧.探す(番号).orElseThrow().配送番号().値()).isEqualTo("TRK-007");
        verify(窓口).出庫する("AL-1");
    }

    @Test
    void 出荷済の注文は_もう一度出荷を記録できない() {
        EC注文番号 番号 = 出荷指示済の注文();
        操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-003")));

        assertThatThrownBy(() -> 操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-004"))))
                .isInstanceOf(業務ルール違反.class);

        assertThat(出荷一覧.探す(番号).orElseThrow().配送番号().値()).isEqualTo("TRK-003");
    }

    @Test
    void 出荷済の注文にEC側のキャンセルが来ても_自動では反映せず_人が対応する注文として返す() {
        EC注文番号 番号 = 出荷指示済の注文();
        操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-005")));

        キャンセルの結果 結果 = 操作者として(() -> キャンセル.取り消す(番号));

        assertThat(結果).isEqualTo(キャンセルの結果.出荷済のため人が対応);
        assertThat(状態(番号)).isEqualTo(EC注文の状態.出荷済);
        verify(窓口, never()).取り消す(anyString());
    }

    @Test
    void 出荷済の注文にキャンセルが来たら_人が対応する注文として記録し_再送しても1行のまま() {
        EC注文番号 番号 = 出荷指示済の注文();
        操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-006")));

        操作者として(() -> キャンセル.取り消す(番号));
        操作者として(() -> キャンセル.取り消す(番号));

        assertThat(操作者として(() -> 人が対応.一覧()).並び().stream().filter(行 -> 行.番号().equals(番号)))
                .hasSize(1);
        assertThat(状態(番号)).isEqualTo(EC注文の状態.出荷済);
    }

    @Test
    void 出荷前のキャンセルは_人が対応する注文に載らない() {
        EC注文番号 番号 = 出荷指示済の注文();

        操作者として(() -> キャンセル.取り消す(番号));

        assertThat(操作者として(() -> 人が対応.一覧()).並び().stream().filter(行 -> 行.番号().equals(番号))).isEmpty();
    }
}
