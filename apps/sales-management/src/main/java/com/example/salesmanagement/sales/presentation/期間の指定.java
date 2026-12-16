package com.example.salesmanagement.sales.presentation;

import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * 売上を見る期間の指定。単位（day・week・month）と日付、または開始と終了の日付（単位は range）。
 * 画面と API で同じ読み方をする。
 */
public record 期間の指定(String unit, String date, String from, String to) {

    /** 画面のフォームは、空欄を空の文字で送る。空欄は、指定なしとして扱う。 */
    public 期間の指定 {
        unit = 空なら無し(unit);
        date = 空なら無し(date);
        from = 空なら無し(from);
        to = 空なら無し(to);
    }

    private static String 空なら無し(String 値) {
        return 値 == null || 値.isBlank() ? null : 値;
    }

    public 集計期間 期間() {
        if (from != null || to != null) {
            return 集計期間.任意(日付(from), 日付(to));
        }
        return switch (unit == null ? "" : unit) {
            case "day" -> 集計期間.日(日付(date));
            case "week" -> 集計期間.週(日付(date));
            case "month" -> 集計期間.月(日付(date));
            case "range" -> 集計期間.任意(null, null);
            default -> throw new 業務ルール違反("単位は day・week・month のいずれかです");
        };
    }

    public boolean 空() {
        return unit == null && date == null && from == null && to == null;
    }

    private static LocalDate 日付(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(値);
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("日付は yyyy-MM-dd で指定してください", e);
        }
    }
}
