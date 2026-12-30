package com.example.productionmanagement.export.presentation;

import com.example.productionmanagement.export.domain.出力の依頼;
import com.example.productionmanagement.export.domain.出力の期間;
import com.example.productionmanagement.export.domain.出力の種類;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** 出力の画面の入力。 */
record 出力の入力(String kind, String from, String to) {

    出力の依頼 依頼() {
        return new 出力の依頼(出力の種類.選ぶ(kind), new 出力の期間(日付("開始日", from), 日付("終了日", to)));
    }

    private static LocalDate 日付(String 項目, String 文) {
        try {
            return LocalDate.parse(文);
        } catch (DateTimeParseException 例外) {
            throw (業務ルール違反) new 業務ルール違反(項目 + "を入力してください").initCause(例外);
        }
    }
}
