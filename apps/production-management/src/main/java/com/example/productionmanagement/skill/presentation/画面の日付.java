package com.example.productionmanagement.skill.presentation;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** 画面で入力した日付。 */
final class 画面の日付 {

    private 画面の日付() {
    }

    static LocalDate 読む(String 項目, String 文) {
        try {
            return LocalDate.parse(文);
        } catch (DateTimeParseException 例外) {
            throw (業務ルール違反) new 業務ルール違反(項目 + "を入力してください").initCause(例外);
        }
    }
}
