package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客が指定した納品の日。 */
@ValueObject
public record 納品指定日(LocalDate 値) {

    /** 画面で入力された文字列から作る。 */
    public static 納品指定日 読む(String 入力) {
        return new 納品指定日(new 入力の文字列("納品指定日", 入力).日付());
    }

    /** 登録する日より前の日は、指定できない。 */
    public LocalDate 納期にする(LocalDate 受注日) {
        if (値.isBefore(受注日)) {
            throw new 業務ルール違反("納品指定日には、今日以降の日付を入力してください");
        }
        return 値;
    }
}
