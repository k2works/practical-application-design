package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.planning.domain.ロットの予定;
import com.example.productionmanagement.planning.domain.工程の予定;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

/** ロットの予定として、画面から送られた値。工程の順に並ぶ。 */
public record 予定の入力(String week, String version, List<String> date, List<String> machine, List<String> order) {

    public 予定の入力 {
        week = Objects.requireNonNullElse(week, "");
        version = Objects.requireNonNullElse(version, "");
        date = List.copyOf(Objects.requireNonNullElse(date, List.of()));
        machine = List.copyOf(Objects.requireNonNullElse(machine, List.of()));
        order = List.copyOf(Objects.requireNonNullElse(order, List.of()));
    }

    int 読んだバージョン() {
        return 整数にする(version, "画面を開き直して、もう一度入力してください");
    }

    ロットの予定 予定() {
        return new ロットの予定(IntStream.range(0, date.size()).mapToObj(this::工程の予定).toList());
    }

    /** 送られなかった項目は、空とみなす。 */
    static String 値(List<String> 項目, int 位置) {
        return 位置 < 項目.size() ? 項目.get(位置).strip() : "";
    }

    private 工程の予定 工程の予定(int 位置) {
        String 設備 = 値(machine, 位置);
        String 順番 = 値(order, 位置);
        return new 工程の予定(日付にする(値(date, 位置)), 設備.isEmpty() ? null : new 設備コード(設備),
                順番.isEmpty() ? null : 整数にする(順番, "段取順は 1〜999 の整数で入力してください"));
    }

    private static LocalDate 日付にする(String 入力) {
        try {
            return 入力.isEmpty() ? null : LocalDate.parse(入力);
        } catch (DateTimeParseException 例外) {
            throw (業務ルール違反) new 業務ルール違反("予定日は日付で入力してください").initCause(例外);
        }
    }

    private static int 整数にする(String 入力, String 理由) {
        try {
            return Integer.parseInt(入力);
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) new 業務ルール違反(理由).initCause(例外);
        }
    }
}
