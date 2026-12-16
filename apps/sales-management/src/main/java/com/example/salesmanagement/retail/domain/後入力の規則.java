package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.権限違反;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 後入力の規則。紙の控えの販売は、いまより前の日時で入力する。当日から 7 日前までは店舗スタッフ以上、
 * それより前は専務だけ（US-47）。7 日前は日付で数える。
 */
@ValueObject
public record 後入力の規則(LocalDateTime 今, boolean 七日より前も入力できる) {

    static final int 期間の日数 = 7;

    public void 確かめる(LocalDateTime 販売日時) {
        if (販売日時.isAfter(今)) {
            throw new 業務ルール違反("販売の日時は、いまより前を指定してください");
        }
        LocalDate 最も古い日 = 今.toLocalDate().minusDays(期間の日数);
        if (販売日時.toLocalDate().isBefore(最も古い日) && !七日より前も入力できる) {
            throw new 権限違反("7 日より前の販売の後入力は、専務だけができます");
        }
    }
}
