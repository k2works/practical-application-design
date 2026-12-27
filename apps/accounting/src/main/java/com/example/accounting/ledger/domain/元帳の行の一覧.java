package com.example.accounting.ledger.domain;

import com.example.accounting.shared.金額;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 元帳の行の一覧。
 * 起票日、仕訳番号の順に並ぶ。
 */
@ValueObject
public record 元帳の行の一覧(List<元帳の行> 値) {

    public 元帳の行の一覧 {
        値 = List.copyOf(値);
    }

    public 金額 借方の合計() {
        return 金額.合計(値.stream().map(一つ -> 一つ.動き().借方()));
    }

    public 金額 貸方の合計() {
        return 金額.合計(値.stream().map(一つ -> 一つ.動き().貸方()));
    }
}
