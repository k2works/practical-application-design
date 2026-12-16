package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.権限違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 取消の規則。当日の販売は店舗スタッフ以上が取り消せ、前日以前は専務だけが取り消せる（US-14）。期間の上限は設けない。
 */
@ValueObject
public record 取消の規則(LocalDate 今日, boolean 前日以前を取り消せる) {

    public void 確かめる(LocalDate 販売日) {
        if (販売日.isBefore(今日) && !前日以前を取り消せる) {
            throw new 権限違反("前日以前の販売の取消は、専務だけができます");
        }
    }
}
