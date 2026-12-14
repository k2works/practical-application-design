package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.販売単位;
import java.util.Set;

/**
 * 商品区分。選べる販売単位と温度帯を持つ（US-01）。
 */
public enum 商品区分 {
    食肉("MEAT", Set.of(販売単位.計量売り, 販売単位.個数売り, 販売単位.仕様売り), Set.of(温度帯.冷蔵, 温度帯.冷凍)),
    加工品("PROC", Set.of(販売単位.個数売り), Set.of(温度帯.冷蔵, 温度帯.冷凍)),
    総菜("DELI", Set.of(販売単位.個数売り), Set.of(温度帯.常温)),
    半調理品("PREP", Set.of(販売単位.個数売り), Set.of(温度帯.冷蔵, 温度帯.冷凍)),
    ギフトセット("GIFT", Set.of(販売単位.個数売り), Set.of(温度帯.冷蔵, 温度帯.冷凍));

    private final String コード;
    private final Set<販売単位> 販売単位の候補;
    private final Set<温度帯> 温度帯の候補;

    商品区分(String コード, Set<販売単位> 販売単位の候補, Set<温度帯> 温度帯の候補) {
        this.コード = コード;
        this.販売単位の候補 = 販売単位の候補;
        this.温度帯の候補 = 温度帯の候補;
    }

    /** 商品分類マスタの階層 0 のコード。 */
    public String 分類コード() {
        return コード;
    }

    public boolean 扱える(販売単位 単位) {
        return 販売単位の候補.contains(単位);
    }

    public boolean 扱える(温度帯 温度) {
        return 温度帯の候補.contains(温度);
    }
}
