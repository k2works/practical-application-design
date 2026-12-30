package com.example.accounting.closing.presentation;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;
import java.util.Map;
import java.util.Optional;

/** 住所で指定された、決算期と月度。 */
public record 期間の指定(int fiscalYear, int month) {

    /** 住所の形は、数字だけに絞ってある。 */
    static 期間の指定 住所から作る(Map<String, String> 住所) {
        return new 期間の指定(Integer.parseInt(住所.get("fiscalYear")), Integer.parseInt(住所.get("month")));
    }

    会計期間ID 番号() {
        return new 会計期間ID(new 決算期(fiscalYear), new 月度(month));
    }

    /** 決算期と月度にならない指定は、期間がないものとして扱う。 */
    Optional<会計期間ID> 番号があれば() {
        try {
            return Optional.of(番号());
        } catch (業務ルール違反 _) {
            return Optional.empty();
        }
    }
}
