package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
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
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.必要な商品の一覧;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/**
 * 配送依頼の出力（US-39、G11）の応用層の試験。画面を通さず、サービスを直接呼ぶ。
 * 共有の DB にほかのテストの注文があっても崩れないよう、いつも注文を指定して出す（指定の外の注文には触れない）。
 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 配送依頼の出力Test {

    private static final String 氏名 = "出力 太郎";

    @Autowired
    private 配送依頼の出力 出力;

    @Autowired
    private EC注文の引当 引当;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private 顧客の登録 顧客登録;

    @MockitoBean
    private 在庫の引当の窓口 窓口;

    @MockitoSpyBean
    private 監査の記録 監査;

    @BeforeEach
    void 在庫は足りる() {
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString()))
                .thenAnswer(呼び出し -> new 引当番号の一覧(List.of("AL-" + Integer.toHexString(呼び出し.getArgument(2).hashCode()))));
    }

    private EC注文番号 引当済の注文() {
        String 商品 = "SKU-" + UUID.randomUUID();
        対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001"));
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る(氏名, "o-" + UUID.randomUUID() + "@example.com", 電話, true),
                List.of(EC注文明細.作る(商品, 1, 500))));
        String 別の電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        統合.統合する(番号, 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(別の電話), null)).顧客番号());
        引当.引き当てる(番号);
        return 番号;
    }

    private EC注文番号 出荷指示済の注文() {
        EC注文番号 番号 = 引当済の注文();
        引当.出荷を指示する(番号);
        return 番号;
    }

    private static List<String> 番号の並び(配送依頼の一覧 一覧) {
        return 一覧.並び().stream().map(配送依頼の行::注文番号).toList();
    }

    @Test
    void 一度出した注文は_次の出力には入らない() {
        EC注文番号 甲 = 出荷指示済の注文();
        EC注文番号 乙 = 出荷指示済の注文();

        assertThat(番号の並び(出力.出力する(false, Set.of(甲, 乙)))).containsExactlyInAnyOrder(甲.値(), 乙.値());
        assertThat(番号の並び(出力.出力する(false, Set.of(甲, 乙)))).isEmpty();
        assertThat(出力.出力済みの注文()).contains(甲.値(), 乙.値());
    }

    @Test
    void 再出力は_出した注文も入る() {
        EC注文番号 番号 = 出荷指示済の注文();
        出力.出力する(false, Set.of(番号));

        assertThat(番号の並び(出力.出力する(true, Set.of(番号)))).containsExactly(番号.値());
    }

    @Test
    void 注文を指定した再出力は_指定の注文だけが入る() {
        EC注文番号 対象 = 出荷指示済の注文();
        EC注文番号 ほか = 出荷指示済の注文();
        出力.出力する(false, Set.of(対象, ほか));

        List<String> 出した = 番号の並び(出力.出力する(true, Set.of(対象)));

        assertThat(出した).containsExactly(対象.値());
    }

    @Test
    void 出荷指示済でない注文は_指定しても入らず_出力済みにもならない() {
        EC注文番号 引当済だけ = 引当済の注文();

        assertThat(番号の並び(出力.出力する(true, Set.of(引当済だけ)))).isEmpty();
        assertThat(出力.出力済みの注文()).doesNotContain(引当済だけ.値());
    }

    @Test
    void 出力の監査は_件数だけで_氏名も電話も注文番号も残さない() {
        EC注文番号 甲 = 出荷指示済の注文();
        EC注文番号 乙 = 出荷指示済の注文();

        出力.出力する(false, Set.of(甲, 乙));

        ArgumentCaptor<String> 備考 = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<記録の対象> 対象 = ArgumentCaptor.forClass(記録の対象.class);
        verify(監査, atLeastOnce()).記録する(any(監査操作.class), 対象.capture(), 備考.capture());
        String 出力の備考 = 備考.getAllValues().stream().filter(文 -> 文.startsWith("配送依頼のデータを")).findFirst().orElseThrow();
        assertThat(出力の備考).isEqualTo("配送依頼のデータを出力した（2 件）")
                .doesNotContain(氏名).doesNotContain(甲.値()).doesNotContain(乙.値()).doesNotContain("090");
        // 出力の監査の対象は、注文番号を指さず、固定の値「配送依頼」だけ（引数の対象と備考は、同じ順に取れる）
        int 出力の番号 = 備考.getAllValues().indexOf(出力の備考);
        記録の対象 出力の対象 = 対象.getAllValues().get(出力の番号);
        assertThat(出力の対象.レコードID()).isEqualTo("配送依頼");
        assertThat(出力の対象.toString()).doesNotContain(甲.値()).doesNotContain(乙.値());
    }

    @Test
    void 再出力の監査は_再出力したと残る() {
        EC注文番号 番号 = 出荷指示済の注文();
        出力.出力する(false, Set.of(番号));

        出力.出力する(true, Set.of(番号));

        ArgumentCaptor<String> 備考 = ArgumentCaptor.forClass(String.class);
        verify(監査, atLeastOnce()).記録する(any(監査操作.class), any(記録の対象.class), 備考.capture());
        assertThat(備考.getAllValues()).contains("配送依頼のデータを再出力した（1 件）");
    }
}
