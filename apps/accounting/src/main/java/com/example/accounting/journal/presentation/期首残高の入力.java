package com.example.accounting.journal.presentation;

import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.journal.domain.明細の誤り;
import com.example.accounting.journal.application.期首残高の指示;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.科目の残高;
import com.example.accounting.journal.domain.行番号;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * 期首残高の入力。
 * 科目と側と金額の行。税区分は、対象外に決まっている。totals は、取引先別の内訳を持つ科目の残高。
 */
public record 期首残高の入力(String requestId, Integer replaces, List<明細の入力> totals, List<明細の入力> lines) {

    private static final String 対象外 = "99";

    public 期首残高の入力 {
        totals = List.copyOf(空の行を埋める(totals));
        lines = List.copyOf(空の行を埋める(lines));
    }

    期首残高の指示 指示にする() {
        return new 期首残高の指示(new 保存要求ID(requestId), 明細にする(), 科目の残高にする(),
                Optional.ofNullable(replaces).map(仕訳ID::new));
    }

    private 仕訳明細の集まり 明細にする() {
        return new 仕訳明細の集まり(IntStream.range(0, lines.size())
                .mapToObj(順 -> 対象外にする(lines.get(順)).明細にする(new 行番号(順 + 1)))
                .toList());
    }

    private List<科目の残高> 科目の残高にする() {
        return IntStream.range(0, totals.size()).mapToObj(順 -> {
            仕訳貸借明細 一件 = 残高の明細(順);
            return new 科目の残高(一件.科目(), 一件.側(), 一件.金額().値());
        }).toList();
    }

    /** 科目の残高の欄の誤りは、内訳の行の番号と混ざらないように、行番号を持たない誤りにする。 */
    private 仕訳貸借明細 残高の明細(int 順) {
        try {
            return 対象外にする(totals.get(順)).明細にする(new 行番号(順 + 1)).貸借明細().findFirst().orElseThrow();
        } catch (明細の誤り e) {
            throw new 業務ルール違反("科目の残高の欄：" + e.getMessage(), e);
        }
    }

    private static 明細の入力 対象外にする(明細の入力 行) {
        return new 明細の入力(行.side(), 行.accountCode(), 行.amount(), 対象外, 行.partnerCode(), null);
    }

    private static List<明細の入力> 空の行を埋める(List<明細の入力> 行の一覧) {
        return Stream.ofNullable(行の一覧).flatMap(List::stream)
                .map(行 -> 行 == null ? 明細の入力.空() : 行).toList();
    }
}
