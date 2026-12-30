package com.example.accounting.statement.domain;

import com.example.accounting.shared.金額;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 貸借対照表の部（資産、負債、純資産）。 */
@ValueObject
public record 貸借対照表の部(List<財務諸表の行> 行) {

    public 貸借対照表の部 {
        行 = List.copyOf(行);
    }

    /** 小計の行は数えず、科目の行を合計する。 */
    public 金額 合計() {
        return 金額.合計(行.stream().filter(財務諸表の行::科目の行).map(財務諸表の行::金額));
    }

    /** 科目の残高でない行（当期の利益）を、部の最後に足す。 */
    貸借対照表の部 足す(財務諸表の行 追加) {
        return new 貸借対照表の部(Stream.concat(行.stream(), Stream.of(追加)).toList());
    }
}
