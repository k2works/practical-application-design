package com.example.salesmanagement.stock.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.product.domain.ギフトセット構成;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.必要な商品;
import com.example.salesmanagement.shared.必要な商品の一覧;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.stock.domain.引当;
import com.example.salesmanagement.stock.domain.引当の状態;
import com.example.salesmanagement.stock.domain.引当番号;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** EC 注文へ在庫の引当を答える受け口。依頼の作り方（呼び出し元・数量）を確かめる。 */
class 在庫の引当の受け口Test {

    private final 引当の記録 記録 = mock(引当の記録.class);
    private final 商品リポジトリ 商品一覧 = mock(商品リポジトリ.class);
    private final 在庫の引当の窓口 窓口 = new 在庫の引当の受け口(記録, 商品一覧);
    private final 商品コード 商品 = new 商品コード("PD000001");

    @Test
    void 引き当てると_呼び出し元をEC注文と注文番号にして_引当番号を返す() {
        引当 一件 = mock(引当.class);
        when(一件.番号()).thenReturn(new 引当番号("AL-1"));
        when(記録.引当を求める(any(引当の依頼.class))).thenReturn(new 引当の結果(List.of(一件)));

        引当番号の一覧 番号 = 窓口.引き当てる(商品, 3, "EC-1001");

        ArgumentCaptor<引当の依頼> 依頼 = ArgumentCaptor.forClass(引当の依頼.class);
        verify(記録).引当を求める(依頼.capture());
        assertThat(番号.番号の並び()).containsExactly("AL-1");
        assertThat(依頼.getValue().呼び出し元().種別()).isEqualTo("EC注文");
        assertThat(依頼.getValue().呼び出し元().番号()).isEqualTo("EC-1001");
        assertThat(依頼.getValue().数量()).isEqualTo(3);
        assertThat(依頼.getValue().商品コード()).isEqualTo(商品);
    }

    @Test
    void 取り消す時に_引当がすでに取消済なら_何もしない() {
        引当 取消済 = mock(引当.class);
        when(取消済.状態()).thenReturn(引当の状態.取消);
        when(記録.引当を探す(new 引当番号("AL-9"))).thenReturn(取消済);

        窓口.取り消す("AL-9");

        verify(記録, never()).取り消す(any(引当番号.class));
    }

    @Test
    void 取り消す時に_引当済みなら_取り消す() {
        引当 引当済み = mock(引当.class);
        when(引当済み.状態()).thenReturn(引当の状態.引当済み);
        when(記録.引当を探す(new 引当番号("AL-8"))).thenReturn(引当済み);

        窓口.取り消す("AL-8");

        verify(記録).取り消す(new 引当番号("AL-8"));
    }

    @Test
    void 足りるかは_ギフトセットを構成商品に展開し_同じ構成商品の行は合計で見る() {
        商品コード ギフト = new 商品コード("GIFT01");
        when(商品一覧.今の構成を探す(ギフト)).thenReturn(Optional.of(
                new ギフトセット構成(1, new 構成明細の一覧(List.of(new 構成明細(商品, 1))))));
        引当の見込み 足りない = mock(引当の見込み.class);
        when(足りない.確定できる()).thenReturn(false);
        when(記録.見込む(商品, 2)).thenReturn(足りない);
        引当の見込み 足りる = mock(引当の見込み.class);
        when(足りる.確定できる()).thenReturn(true);
        when(記録.見込む(商品, 1)).thenReturn(足りる);

        boolean 結果 = 窓口.足りる(new 必要な商品の一覧(List.of(new 必要な商品(ギフト, 1), new 必要な商品(商品, 1))));

        assertThat(結果).isFalse();
        verify(記録).見込む(商品, 2);
        assertThat(窓口.足りる(new 必要な商品の一覧(List.of(new 必要な商品(商品, 1))))).isTrue();
    }

    @Test
    void 出庫する時に_引当済みなら出庫し_出庫済なら何もしない() {
        引当 引当済み = mock(引当.class);
        when(引当済み.状態()).thenReturn(引当の状態.引当済み);
        when(記録.引当を探す(new 引当番号("AL-5"))).thenReturn(引当済み);
        引当 出庫済 = mock(引当.class);
        when(出庫済.状態()).thenReturn(引当の状態.出庫済);
        when(記録.引当を探す(new 引当番号("AL-6"))).thenReturn(出庫済);

        窓口.出庫する("AL-5");
        窓口.出庫する("AL-6");

        verify(記録).出庫する(new 引当番号("AL-5"));
        verify(記録, never()).出庫する(new 引当番号("AL-6"));
    }

    @Test
    void 取り消すと_引当番号で取り消す() {
        引当 引当済み = mock(引当.class);
        when(引当済み.状態()).thenReturn(引当の状態.引当済み);
        when(記録.引当を探す(new 引当番号("AL-1"))).thenReturn(引当済み);

        窓口.取り消す("AL-1");

        verify(記録).取り消す(new 引当番号("AL-1"));
    }
}
