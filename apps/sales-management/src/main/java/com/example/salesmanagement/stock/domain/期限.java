package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期限。その日を含めて有効で、翌日から切れる。
 */
@ValueObject
public record 期限(LocalDate 日) {

    public 期限 {
        if (日 == null) {
            throw new 業務ルール違反("期限がありません");
        }
    }

    public boolean 切れている(LocalDate 今日) {
        return 日.isBefore(今日);
    }
}
