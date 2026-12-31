package com.example.accounting.statement.presentation;

import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.statement.application.比較の対象;
import com.example.accounting.statement.application.集計の範囲;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** 画面と印刷で示す財務諸表の指定。表と範囲が一覧にないときは貸借対照表と月次にし、一覧にない比較の対象は除く。 */
public record 財務諸表の指定(String to, String view, String span, String compare) {

    private static final String 損益計算書の指定 = "損益計算書";
    private static final List<String> 比較の名前 = Stream.of(比較の対象.values()).map(Enum::name).toList();

    public 財務諸表の指定 {
        to = Objects.requireNonNullElse(to, "");
        view = 損益計算書の指定.equals(view) ? 損益計算書の指定 : "貸借対照表";
        span = "累計".equals(span) ? "累計" : "月次";
        compare = Stream.of(Objects.requireNonNullElse(compare, "").split(",")).filter(比較の名前::contains)
                .collect(Collectors.joining(","));
    }

    List<比較の対象> 比較の対象を並べる() {
        return Stream.of(比較の対象.values()).filter(一つ -> List.of(compare.split(",")).contains(一つ.name())).toList();
    }

    集計の範囲 集計() {
        return 集計の範囲.valueOf(span);
    }

    boolean 損益計算書である() {
        return 損益計算書の指定.equals(view);
    }

    String 帳票() {
        return view;
    }

    /** 監査に残す指定。損益計算書は月次か累計かも、比べたときは対象も残す。 */
    String 指定() {
        try {
            LocalDate 末日 = LocalDate.parse(to);
            String 表の指定 = 損益計算書の指定.equals(view) ? 末日 + " " + span : 末日.toString();
            return compare.isEmpty() ? 表の指定 : 表の指定 + " 比較:" + compare;
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("期間は、一覧の月から選んでください。", e);
        }
    }
}
