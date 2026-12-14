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

    /** 店頭で売る単価。無ければ、その日は販売できない。 */
    public Optional<単価> 店頭の単価(LocalDate 指定日) {
        return 販売条件.有効な単価(販路.直営小売, 指定日);
    }
}
