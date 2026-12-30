package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.摘要;
import com.example.accounting.journal.domain.行番号;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * 下書きの入力。
 * 保存の API が受け取る内容。業務の値に直し、直せないときは理由を示す。
 */
public record 下書きの入力(
        String requestId, String entryDate, String type, String description, List<明細の入力> lines, Integer version) {

    private static final String 通常 = "通常";
    private static final String 決算整理 = "決算整理";
    private static final Pattern 日付の形式 = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    public 下書きの入力 {
        version = Objects.requireNonNullElse(version, 0);
        lines = List.copyOf(Stream.ofNullable(lines).flatMap(List::stream)
                .map(行 -> 行 == null ? 明細の入力.空() : 行).toList());
    }

    保存要求ID 要求() {
        return new 保存要求ID(requestId);
    }

    private static final int 明細の行数の上限 = 200;

    仕訳の内容 内容にする() {
        if (lines.size() > 明細の行数の上限) {
            throw new 業務ルール違反("明細は %d 行以内にしてください。".formatted(明細の行数の上限));
        }
        if (!通常.equals(type) && !決算整理.equals(type)) {
            throw new 業務ルール違反("仕訳の区分は「通常」か「決算整理」を選んでください。");
        }
        if (lines.isEmpty()) {
            throw new 業務ルール違反("明細を 1 行以上入力してください。");
        }
        return new 仕訳の内容(
                起票日を読む(entryDate), new 摘要(description), new 仕訳明細の集まり(明細にする()), 決算整理.equals(type));
    }

    static 起票日 起票日を読む(String entryDate) {
        String 理由 = "起票日を入力してください。";
        if (entryDate == null || !日付の形式.matcher(entryDate).matches()) {
            throw new 起票日の誤り(理由);
        }
        try {
            return new 起票日(LocalDate.parse(entryDate));
        } catch (DateTimeParseException e) {
            throw new 起票日の誤り(理由, e);
        }
    }

    private List<仕訳明細> 明細にする() {
        return IntStream.range(0, lines.size()).mapToObj(順 -> lines.get(順).明細にする(new 行番号(順 + 1))).toList();
    }
}
