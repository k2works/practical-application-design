package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 価格が適用される期間。開始日と終了日の両端を含む。終了日がなければ、次の価格が決まるまで続く。
 */
@ValueObject
public record 適用期間(LocalDate 開始日, LocalDate 終了日) {

    public 適用期間 {
        if (終了日 != null && 開始日.isAfter(終了日)) {
            throw new 業務ルール違反("適用期間の開始日は終了日以前にしてください");
        }
    }

    public static 適用期間 開始日から(LocalDate 開始日) {
        return new 適用期間(開始日, null);
    }

    public boolean 含む(LocalDate 指定日) {
        return !指定日.isBefore(開始日) && (終了日 == null || !指定日.isAfter(終了日));
    }

    public boolean 重なる(適用期間 他) {
        return 終了日の後でない(他.開始日, 終了日) && 終了日の後でない(開始日, 他.終了日);
    }

    public boolean 終了日がない() {
        return 終了日 == null;
    }

    /** 終了日を、指定した日にする。 */
    public 適用期間 閉じる(LocalDate 新しい終了日) {
        return new 適用期間(開始日, 新しい終了日);
    }

    private static boolean 終了日の後でない(LocalDate 日, LocalDate 終了日) {
        return 終了日 == null || !日.isAfter(終了日);
    }
}
