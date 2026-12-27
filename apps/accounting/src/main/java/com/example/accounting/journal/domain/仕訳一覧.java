package com.example.accounting.journal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳一覧。
 */
@ValueObject
public record 仕訳一覧(List<一覧の仕訳> 値) {

    public 仕訳一覧 {
        値 = List.copyOf(値);
    }

    /** 指定した番号の仕訳だけを、一覧の順で返す。 */
    public 仕訳一覧 選んだもの(List<仕訳ID> 番号) {
        return new 仕訳一覧(値.stream().filter(仕訳 -> 番号.contains(仕訳.番号())).toList());
    }
}
