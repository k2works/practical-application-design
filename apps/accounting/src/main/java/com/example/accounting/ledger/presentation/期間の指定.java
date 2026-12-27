package com.example.accounting.ledger.presentation;

import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/** 画面の始まりと終わりの月を、照会する期間にする。 */
final class 期間の指定 {

    private 期間の指定() {
    }

    /** 指定しなければ、今日に近い月にする。 */
    static Optional<照会する期間> 決める(会計期間の一覧 一覧, String 開始日, String 終了日, LocalDate 今日) {
        if (開始日.isEmpty() && 終了日.isEmpty()) {
            return 照会する期間.初めに示す(一覧, 今日);
        }
        return Optional.of(照会する期間.選ぶ(一覧, 日付を読む(開始日), 日付を読む(終了日)));
    }

    private static LocalDate 日付を読む(String 文字) {
        try {
            return LocalDate.parse(文字);
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反(照会する期間.一覧にない().getMessage(), e);
        }
    }
}
