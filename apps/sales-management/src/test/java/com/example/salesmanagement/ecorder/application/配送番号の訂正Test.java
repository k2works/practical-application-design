package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** 出荷を記録した注文の配送番号を、取り違えたときに訂正する（G13）。元の番号は消さず、訂正の記録を足す。 */
@SpringBootTest
@ActiveProfiles("dev")
class 配送番号の訂正Test {

    @Autowired
    private 配送番号の訂正 訂正;

    @Autowired
    private EC注文の引当 引当;

    @Autowired
    private EC出荷の記録 出荷;

    @Autowired
    private EC出荷リポジトリ 出荷一覧;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private JdbcTemplate jdbc;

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

    private EC注文番号 結んだ注文() {
        String 商品 = "SKU-" + UUID.randomUUID();
        操作者として(() -> 対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001")));
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        操作者として(() -> 取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る("訂正 太郎", "c-" + UUID.randomUUID() + "@example.com", 電話, true),
                List.of(EC注文明細.作る(商品, 2, 500)))));
        String 既存の電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        var 顧客 = 操作者として(() -> 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(既存の電話), null)).顧客番号());
        操作者として実行(() -> 統合.統合する(番号, 顧客));
        return 番号;
    }

    private void 在庫は足りる() {
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString())).thenReturn(new 引当番号の一覧(List.of("AL-1")));
    }

    /** 出荷を記録した注文（配送番号は、取り違えた「TRK-OLD」）。 */
    private EC注文番号 出荷済の注文() {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();
        操作者として(() -> 引当.引き当てる(番号));
        操作者として実行(() -> 引当.出荷を指示する(番号));
        操作者として実行(() -> 出荷.出荷する(番号, new 配送番号("TRK-OLD")));
        return 番号;
    }

    private String いまの配送番号(EC注文番号 番号) {
        return 操作者として(() -> 出荷一覧.探す(番号).orElseThrow().配送番号().値());
    }

    @Test
    void 訂正すると_いまの配送番号が変わり_元の番号は訂正の記録に残る() {
        EC注文番号 番号 = 出荷済の注文();

        操作者として実行(() -> 訂正.訂正する(番号, new 配送番号("TRK-NEW")));

        assertThat(いまの配送番号(番号)).isEqualTo("TRK-NEW");
        var 記録 = jdbc.queryForList("""
                SELECT t."元の配送番号" AS 元, t."訂正後の配送番号" AS 後
                FROM "EC配送番号訂正データ" t
                JOIN "EC出荷データ" s ON s."ID" = t."EC出荷ID"
                JOIN "EC注文データ" o ON o."ID" = s."EC注文ID"
                WHERE o."EC注文番号" = ?""", 番号.値());
        assertThat(記録).hasSize(1);
        assertThat(記録.get(0)).containsEntry("元", "TRK-OLD").containsEntry("後", "TRK-NEW");
    }

    @Test
    void 続けて訂正すると_いちばん新しい番号がいまの番号で_訂正のたびに元の番号が残る() {
        EC注文番号 番号 = 出荷済の注文();

        操作者として実行(() -> 訂正.訂正する(番号, new 配送番号("TRK-NEW")));
        操作者として実行(() -> 訂正.訂正する(番号, new 配送番号("TRK-NEWER")));

        assertThat(いまの配送番号(番号)).isEqualTo("TRK-NEWER");
        var 元 = jdbc.queryForList("""
                SELECT t."元の配送番号" FROM "EC配送番号訂正データ" t
                JOIN "EC出荷データ" s ON s."ID" = t."EC出荷ID"
                JOIN "EC注文データ" o ON o."ID" = s."EC注文ID"
                WHERE o."EC注文番号" = ?
                ORDER BY t."ID\"""", String.class, 番号.値());
        assertThat(元).containsExactly("TRK-OLD", "TRK-NEW");
    }

    @Test
    void いまと同じ番号への訂正は_断る() {
        EC注文番号 番号 = 出荷済の注文();

        assertThatThrownBy(() -> 操作者として実行(() -> 訂正.訂正する(番号, new 配送番号("TRK-OLD"))))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("同じ");
        assertThat(いまの配送番号(番号)).isEqualTo("TRK-OLD");
    }

    @Test
    void 出荷を記録していない注文は_訂正できない() {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();

        assertThatThrownBy(() -> 操作者として実行(() -> 訂正.訂正する(番号, new 配送番号("TRK-NEW"))))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("出荷を記録していない");
    }

    @Test
    void 訂正は_注文番号だけを監査に残し_配送番号を書かない() {
        EC注文番号 番号 = 出荷済の注文();
        clearInvocations(監査);

        操作者として実行(() -> 訂正.訂正する(番号, new 配送番号("TRK-NEW")));

        ArgumentCaptor<記録の対象> 対象 = ArgumentCaptor.forClass(記録の対象.class);
        ArgumentCaptor<String> 備考 = ArgumentCaptor.forClass(String.class);
        verify(監査, atLeastOnce()).記録する(eq(監査操作.更新), 対象.capture(), 備考.capture());
        assertThat(対象.getValue().レコードID()).isEqualTo(番号.値());
        assertThat(備考.getValue()).isEqualTo("EC 注文の配送番号を訂正した");
    }
}
