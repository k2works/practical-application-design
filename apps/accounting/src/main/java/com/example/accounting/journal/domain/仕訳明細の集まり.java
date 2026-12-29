package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.金額;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳明細の集まり。
 * 合計と差額を答える。行番号は重ならない。
 */
@ValueObject
public record 仕訳明細の集まり(List<仕訳明細> 値) {

    private static final int 行数の上限 = 1000;

    public 仕訳明細の集まり {
        値 = List.copyOf(値);
        if (値.size() > 行数の上限) {
            throw new 業務ルール違反("明細は %d 行以内にしてください。".formatted(行数の上限));
        }
        if (値.stream().map(仕訳明細::番号).distinct().count() != 値.size()) {
            throw new 業務ルール違反("行番号が重なっています。");
        }
    }

    public 金額 借方の合計() {
        return 側の合計(貸借区分.借方);
    }

    public 金額 貸方の合計() {
        return 側の合計(貸借区分.貸方);
    }

    public 貸借差額 差額() {
        return new 貸借差額(借方の合計().引く(貸方の合計()));
    }

    public long 貸借明細の件数() {
        return 値.stream().flatMap(仕訳明細::貸借明細).count();
    }

    private 金額 側の合計(貸借区分 側) {
        return 金額.合計(値.stream().map(明細 -> 明細.金額の合計(側)));
    }
}
