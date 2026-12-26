package com.example.salesmanagement.stock.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.stock.domain.引当;
import com.example.salesmanagement.stock.domain.引当番号;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** EC 注文へ在庫の引当を答える受け口。依頼の作り方（呼び出し元・数量）を確かめる。 */
class 在庫の引当の受け口Test {

    private final 引当の記録 記録 = mock(引当の記録.class);
    private final 在庫の引当の窓口 窓口 = new 在庫の引当の受け口(記録);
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
    void 取り消すと_引当番号で取り消す() {
        窓口.取り消す("AL-1");

        verify(記録).取り消す(new 引当番号("AL-1"));
    }
}
