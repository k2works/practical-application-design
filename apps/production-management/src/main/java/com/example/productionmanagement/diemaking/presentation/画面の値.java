package com.example.productionmanagement.diemaking.presentation;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** 画面で入力した文字を、値にする。 */
final class 画面の値 {

    private static final Pattern 日数の形 = Pattern.compile("\\d{1,3}");

    private 画面の値() {
    }

    static LocalDate 日付(String 項目, String 文) {
        try {
            return LocalDate.parse(文);
        } catch (DateTimeParseException 例外) {
            throw (業務ルール違反) new 業務ルール違反(項目 + "を入力してください").initCause(例外);
        }
    }

    static Integer 追加日数(String 文) {
        if (!日数の形.matcher(文.strip()).matches()) {
            throw new 業務ルール違反("追加日数は、0〜999 の整数で入力してください");
        }
        return Integer.valueOf(文.strip());
    }
}
