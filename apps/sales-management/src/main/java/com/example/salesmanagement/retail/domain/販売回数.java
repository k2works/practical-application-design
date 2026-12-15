package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.商品コード;
import java.util.Comparator;
import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 直近に確定した販売に含まれた件数を、商品ごとに持つ。売れていない商品の件数は 0。
 * よく売れる順は、件数の多い順で、同数は商品コード順（IT3 の Q2）。
 */
@ValueObject
public record 販売回数(Map<商品コード, Integer> 件数) {

    public 販売回数 {
        件数 = Map.copyOf(件数);
    }

    public static 販売回数 なし() {
        return new 販売回数(Map.of());
    }

    public int 回数(商品コード 商品) {
        return 件数.getOrDefault(商品, 0);
    }

    public Comparator<商品コード> よく売れる順() {
        return Comparator.<商品コード>comparingInt(this::回数).reversed().thenComparing(商品コード::値);
    }
}
