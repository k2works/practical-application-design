package com.example.salesmanagement.product.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** EC 注文へ答える、商品の温度帯の窓口。 */
class 商品の温度帯の確認Test {

    private final 商品リポジトリ 商品一覧 = mock(商品リポジトリ.class);
    private final 商品の温度帯の確認 確認 = new 商品の温度帯の確認(商品一覧);

    @Test
    void 商品があれば_温度帯の名前を返し_なければ空() {
        商品 冷凍 = mock(商品.class, RETURNS_DEEP_STUBS);
        when(冷凍.内容().扱い().温度帯()).thenReturn(温度帯.冷凍);
        when(商品一覧.商品コードで探す(new 商品コード("P-1"))).thenReturn(Optional.of(冷凍));
        when(商品一覧.商品コードで探す(new 商品コード("P-2"))).thenReturn(Optional.empty());

        assertThat(確認.温度帯(new 商品コード("P-1"))).contains("冷凍");
        assertThat(確認.温度帯(new 商品コード("P-2"))).isEmpty();
    }
}
