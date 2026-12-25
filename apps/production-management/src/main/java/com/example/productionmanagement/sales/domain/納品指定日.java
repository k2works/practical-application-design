package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 顧客が指定した納品の日。 */
@ValueObject
public record 納品指定日(LocalDate 値) {

    private static final Pattern 年月日 = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    /** 画面で入力された文字列から作る。 */
    public static 納品指定日 読む(String 入力) {
        if (!年月日.matcher(入力).matches()) {
            throw 読めない();
        }
        try {
            return new 納品指定日(LocalDate.parse(入力));
        } catch (DateTimeException 例外) {
            throw (業務ルール違反) 読めない().initCause(例外);
        }
    }

    /** 登録する日より前の日は、指定できない。 */
    public LocalDate 納期にする(LocalDate 受注日) {
        if (値.isBefore(受注日)) {
            throw new 業務ルール違反("納品指定日には、今日以降の日付を入力してください");
        }
        return 値;
    }

    private static 業務ルール違反 読めない() {
        return new 業務ルール違反("納品指定日を入力してください");
    }
}
