package com.example.accounting.ledger.domain;

import com.example.accounting.journal.domain.内訳;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.金額;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 残高の増減。
 * 確定した仕訳が、月次の残高に足す額。残高は、いつでも仕訳から求め直せる。
 */
@ValueObject
public record 残高の増減(会計期間ID 期間, boolean 決算仕訳, 内訳の増減の一覧 内訳ごと) {

    public static 残高の増減 仕訳から求める(確定仕訳 仕訳) {
        return new 残高の増減(仕訳.期間(), 仕訳.分類().決算仕訳(), new 内訳の増減の一覧(仕訳.内容().明細().値().stream()
                .flatMap(仕訳明細::貸借明細)
                .collect(Collectors.groupingBy(残高の行の組::明細の組, () -> new TreeMap<>(残高の行の組.順),
                        Collectors.toList()))
                .entrySet().stream().map(組 -> 内訳の増減にする(組.getKey(), 組.getValue())).toList()));
    }

    private static 内訳の増減 内訳の増減にする(残高の行の組 組, List<仕訳貸借明細> 同じ組) {
        return new 内訳の増減(同じ組.getFirst().科目(), 組.内訳(),
                側の合計(同じ組, 貸借区分.借方), 側の合計(同じ組, 貸借区分.貸方));
    }

    private static 金額 側の合計(List<仕訳貸借明細> 明細, 貸借区分 側) {
        return 金額.合計(明細.stream().filter(一つ -> 一つ.側() == 側).map(一つ -> 一つ.金額().値()));
    }

    /** 残高の行を分ける組。指定のない取引先と製品は、先に並べる。 */
    private record 残高の行の組(String 科目, 内訳 内訳) {

        private static final Comparator<残高の行の組> 順 = Comparator.comparing(残高の行の組::科目)
                .thenComparing(組 -> 組.内訳().取引先().map(取引先コード::値).orElse(""))
                .thenComparing(組 -> 組.内訳().製品().map(製品コード::値).orElse(""));

        private static 残高の行の組 明細の組(仕訳貸借明細 明細) {
            return new 残高の行の組(明細.科目().値(), 明細.内訳());
        }
    }
}
