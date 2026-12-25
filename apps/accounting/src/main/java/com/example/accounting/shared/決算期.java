package com.example.accounting.shared;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 決算期。
 * 会計年度を指す番号。開始日の西暦年。
 */
@ValueObject
public record 決算期(int 値) {

    private static final int 最小 = 1000;
    private static final int 最大 = 9999;

    public 決算期 {
        if (値 < 最小 || 値 > 最大) {
            throw new 業務ルール違反("年は 4 桁で入力してください。");
        }
    }

    public static 決算期 開始日から求める(LocalDate 開始日) {
        return new 決算期(開始日.getYear());
    }
}
