package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販路ごとの単価と適用期間。
 */
@ValueObject
public record 販路別販売条件(販路 販路, 単価 単価, 適用期間 期間) {

    /** 終了日のない期間で作る。 */
    public 販路別販売条件(販路 販路, 単価 単価, LocalDate 適用開始日) {
        this(販路, 単価, 適用期間.開始日から(適用開始日));
    }

    public LocalDate 適用開始日() {
        return 期間.開始日();
    }

    public boolean 有効(販路 対象の販路, LocalDate 指定日) {
        return 販路 == 対象の販路 && 期間.含む(指定日);
    }
}
