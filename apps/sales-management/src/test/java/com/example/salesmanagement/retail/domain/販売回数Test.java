package com.example.salesmanagement.retail.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.商品コード;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** よく売れる順は、直近の販売件数が多い順で、同数は商品コード順（IT3 の Q2）。 */
class 販売回数Test {

    private static final 商品コード 一番 = new 商品コード("PD000001");
    private static final 商品コード 二番 = new 商品コード("PD000002");
    private static final 商品コード 三番 = new 商品コード("PD000003");

    @Test
    void 件数の多い順に並べる() {
        販売回数 回数 = new 販売回数(Map.of(一番, 1, 二番, 5, 三番, 3));

        assertThat(並べる(回数, 一番, 二番, 三番)).containsExactly(二番, 三番, 一番);
    }

    @Test
    void 同じ件数は商品コード順で売れていない商品は最後に置く() {
        販売回数 回数 = new 販売回数(Map.of(三番, 2, 二番, 2));

        assertThat(並べる(回数, 一番, 二番, 三番)).containsExactly(二番, 三番, 一番);
    }

    @Test
    void 販売の記録が無ければ商品コード順のまま() {
        assertThat(並べる(販売回数.なし(), 三番, 一番, 二番)).containsExactly(一番, 二番, 三番);
    }

    @Test
    void 回数を引くと無い商品は_0_件() {
        assertThat(new 販売回数(Map.of(一番, 4)).回数(二番)).isZero();
        assertThat(new 販売回数(Map.of(一番, 4)).回数(一番)).isEqualTo(4);
    }

    private static List<商品コード> 並べる(販売回数 回数, 商品コード... 商品) {
        return List.of(商品).stream().sorted(回数.よく売れる順()).toList();
    }
}
