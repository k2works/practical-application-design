package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.product.domain.温度帯;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 在庫の行。ロットごとの、保管場所・温度帯・在庫区分・期限・今の残数（履歴から導いたもの）。残日数は、今日から導く。
 */
@ValueObject
public record 在庫の行(ロットの鍵 ロット, 保管場所 場所, 温度帯 温度帯, 在庫区分 区分, 期限 期限, int 残数) {

    /** 期限の日までの日数。期限の日は 0、切れていれば負。 */
    public long 残日数(LocalDate 今日) {
        return ChronoUnit.DAYS.between(今日, 期限.日());
    }

    public boolean 期限切れ(LocalDate 今日) {
        return 期限.切れている(今日);
    }
}
