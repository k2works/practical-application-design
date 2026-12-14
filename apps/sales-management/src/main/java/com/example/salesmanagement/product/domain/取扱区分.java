package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.販売単位;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 商品の扱い方。区分と販売単位と温度帯は、整合する組み合わせだけが作れる。
 */
@ValueObject
public record 取扱区分(商品区分 区分, 販売単位 販売単位, 温度帯 温度帯) {

    public 取扱区分 {
        if (!区分.扱える(販売単位)) {
            throw new 業務ルール違反(区分 + "では" + 販売単位 + "を選べません");
        }
        if (販売単位 == com.example.salesmanagement.shared.販売単位.仕様売り) {
            throw new 業務ルール違反("仕様売りはまだ使えません");
        }
        if (!区分.扱える(温度帯)) {
            throw new 業務ルール違反(区分 + "では" + 温度帯 + "を選べません");
        }
    }
}
