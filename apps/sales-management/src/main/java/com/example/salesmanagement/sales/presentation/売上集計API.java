package com.example.salesmanagement.sales.presentation;

import com.example.salesmanagement.sales.application.売上の集計の照会;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 売上の集計 API（US-20）。単位（day・week・month）と日付、または開始と終了の日付で期間を指定する。
 */
@RestController
@RequestMapping("/api/v1/sales")
public class 売上集計API {

    private final 売上の集計の照会 照会;

    public 売上集計API(売上の集計の照会 照会) {
        this.照会 = 照会;
    }

    @GetMapping("/summary")
    public 集計の応答 集計する(
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        return 集計の応答.から(照会.照会する(期間(unit, date, from, to)));
    }

    private static 集計期間 期間(String unit, String date, String from, String to) {
        if (from != null || to != null) {
            return 集計期間.任意(日付(from), 日付(to));
        }
        LocalDate 日 = 日付(date);
        return switch (unit == null ? "" : unit) {
            case "day" -> 集計期間.日(日);
            case "week" -> 集計期間.週(日);
            case "month" -> 集計期間.月(日);
            default -> throw new 業務ルール違反("単位は day・week・month のいずれかです");
        };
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
