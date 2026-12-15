package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 商品（集約ルート）。
 */
@AggregateRoot
public record 商品(@Identity 商品コード 商品コード, 商品の内容 内容, 販売条件の履歴 販売条件) {

    /** 店頭で売る内容。その日に販売できなければ無い。 */
    public Optional<店頭の商品> 店頭の商品(LocalDate 指定日) {
        税の扱い 税 = 内容.税();
        return 店頭の単価(指定日).map(単価 -> new 店頭の商品(
                商品コード, 内容.名称().名称(), 内容.扱い().販売単位(), 単価, 税.税区分(), 税.税率区分(), 税.丸め方()));
    }

    /** 店頭で売る単価。無ければ、その日は販売できない。 */
    public Optional<単価> 店頭の単価(LocalDate 指定日) {
        return 販売条件.有効な単価(販路.直営小売, 指定日);
    }
}
