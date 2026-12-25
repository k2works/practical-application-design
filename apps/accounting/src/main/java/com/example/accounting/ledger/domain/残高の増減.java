package com.example.accounting.ledger.domain;

import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.金額;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 残高の増減。
 * 確定した仕訳が、月次の残高に足す額。残高は、いつでも仕訳から求め直せる。
 */
@ValueObject
public record 残高の増減(会計期間ID 期間, 科目の増減の一覧 科目ごと) {

    public static 残高の増減 仕訳から求める(確定仕訳 仕訳) {
        return new 残高の増減(仕訳.期間(), new 科目の増減の一覧(仕訳.内容().明細().値().stream()
                .flatMap(仕訳明細::貸借明細)
                .collect(Collectors.groupingBy(明細 -> 明細.科目().値(), TreeMap::new, Collectors.toList()))
                .values().stream().map(残高の増減::科目の増減にする).toList()));
    }

    private static 科目の増減 科目の増減にする(List<仕訳貸借明細> 同じ科目) {
        return new 科目の増減(同じ科目.getFirst().科目(),
                側の合計(同じ科目, 貸借区分.借方), 側の合計(同じ科目, 貸借区分.貸方));
    }

    private static 金額 側の合計(List<仕訳貸借明細> 明細, 貸借区分 側) {
        return 金額.合計(明細.stream().filter(一つ -> 一つ.側() == 側).map(一つ -> 一つ.金額().値()));
    }
}
