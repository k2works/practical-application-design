package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.販売単位;
import java.util.Optional;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 商品区分。選べる販売単位と温度帯を持つ（US-01）。
 */
@ValueObject
public enum 商品区分 {
    食肉("MEAT", "商品", true, Set.of(販売単位.計量売り, 販売単位.個数売り, 販売単位.仕様売り), Set.of(温度帯.冷蔵, 温度帯.冷凍)),
    加工品("PROC", "製品", true, Set.of(販売単位.個数売り), Set.of(温度帯.冷蔵, 温度帯.冷凍)),
    総菜("DELI", "製品", false, Set.of(販売単位.個数売り), Set.of(温度帯.常温)),
    半調理品("PREP", "製品", true, Set.of(販売単位.個数売り), Set.of(温度帯.冷蔵, 温度帯.冷凍)),
    ギフトセット("GIFT", "製品", true, Set.of(販売単位.個数売り), Set.of(温度帯.冷蔵, 温度帯.冷凍));

    private final String コード;
    private final String 会計上の区分;
    private final boolean 在庫の管理;
    private final Set<販売単位> 販売単位の候補;
    private final Set<温度帯> 温度帯の候補;

    商品区分(
            String コード,
            String 会計上の区分,
            boolean 在庫の管理,
            Set<販売単位> 販売単位の候補,
            Set<温度帯> 温度帯の候補) {
        this.コード = コード;
        this.会計上の区分 = 会計上の区分;
        this.在庫の管理 = 在庫の管理;
        this.販売単位の候補 = 販売単位の候補;
        this.温度帯の候補 = 温度帯の候補;
    }

    /** 商品分類マスタの階層 0 のコード。 */
    public String 分類コード() {
        return コード;
    }

    /** 食肉の仕入れ販売品は「商品」、自社で製造する品は「製品」。 */
    public String 会計区分() {
        return 会計上の区分;
    }

    /** 総菜は当日に売り切るため、在庫を管理しない。 */
    public boolean 在庫を管理する() {
        return 在庫の管理;
    }

    /** 画面の商品登録で選べる区分。ギフトセットは構成の画面で作る。 */
    public boolean 単品で登録する() {
        return this != ギフトセット;
    }

    /** 単品として登録できないときの理由。登録できるなら空。 */
    public Optional<String> 単品で登録できない理由() {
        return Optional.of(this)
                .filter(区分 -> !区分.単品で登録する())
                .map(区分 -> 区分.name() + "は単品として登録できません");
    }

    /** ギフトセットに詰められるのは、加工品と半調理品だけ（US-05）。 */
    public boolean 構成商品になれる() {
        return this == 加工品 || this == 半調理品;
    }

    /** ギフトセットの温度帯は、手で選ばず、構成商品から決める（US-05）。 */
    public boolean 温度帯は構成から決まる() {
        return this == ギフトセット;
    }

    public boolean 扱える(販売単位 単位) {
        return 販売単位の候補.contains(単位);
    }

    public boolean 扱える(温度帯 温度) {
        return 温度帯の候補.contains(温度);
    }
}
