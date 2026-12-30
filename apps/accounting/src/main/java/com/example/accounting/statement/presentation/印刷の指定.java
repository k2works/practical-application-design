package com.example.accounting.statement.presentation;

import com.example.accounting.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/** 印刷する財務諸表の指定。表と範囲が一覧にないときは、画面と同じく貸借対照表と月次にする。 */
public record 印刷の指定(String to, String view, String span) {

    private static final String 損益計算書の指定 = "損益計算書";

    public 印刷の指定 {
        to = Objects.requireNonNullElse(to, "");
        view = 損益計算書の指定.equals(view) ? 損益計算書の指定 : "貸借対照表";
        span = "累計".equals(span) ? "累計" : "月次";
    }

    String 帳票() {
        return view;
    }

    /** 監査に残す指定。損益計算書は、月次か累計かも残す。 */
    String 指定() {
        try {
            LocalDate 末日 = LocalDate.parse(to);
            return 損益計算書の指定.equals(view) ? 末日 + " " + span : 末日.toString();
        } catch (DateTimeParseException e) {
            throw new 業務ルール違反("期間は、一覧の月から選んでください。", e);
        }
    }
}
