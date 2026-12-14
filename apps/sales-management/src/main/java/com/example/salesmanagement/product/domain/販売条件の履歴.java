package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販路別販売条件の集まり。指定日に有効な条件があることが「販売できる」を表す。
 */
@ValueObject
public record 販売条件の履歴(List<販路別販売条件> 条件) {

    public 販売条件の履歴 {
        条件 = List.copyOf(条件);
    }

    public 販売条件の履歴(販路別販売条件 最初の条件) {
        this(List.of(最初の条件));
    }

    public Optional<単価> 有効な単価(販路 販路, LocalDate 指定日) {
        return 条件.stream()
                .filter(候補 -> 候補.販路() == 販路 && !候補.適用開始日().isAfter(指定日))
                .max(Comparator.comparing(販路別販売条件::適用開始日))
                .map(販路別販売条件::単価);
    }
}
