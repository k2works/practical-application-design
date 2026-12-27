package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 名寄せの 1 行（追記のみ）。どの注文を、どの顧客に、統合したか・解除したか。解除には理由を添えられる。 */
@ValueObject
public record 名寄せの行(EC注文番号 注文, 顧客番号 顧客, 名寄せの種類 種類, Optional<解除の理由> 理由) {

    public 名寄せの行(EC注文番号 注文, 顧客番号 顧客, 名寄せの種類 種類) {
        this(注文, 顧客, 種類, Optional.empty());
    }
}
