package com.example.accounting.ledger.domain;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.金額;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 総勘定元帳。
 * 1 つの科目の、期間の明細と残高の推移。残高は、その科目の通常の側にあるときに正になる。
 */
@ValueObject
public record 総勘定元帳(金額 開始残高, 元帳の行の一覧 行) {

    public static 総勘定元帳 作る(勘定科目 科目, 科目の増減 期間より前, 元帳の動きの一覧 動き) {
        貸借区分 通常の側 = 科目.分類().要素().貸借区分();
        金額 開始残高 = 期間より前.差し引き(通常の側);
        List<金額> 増減 = 動き.値().stream()
                .map(一つ -> new 科目の増減(科目.コード(), 一つ.借方(), 一つ.貸方()).差し引き(通常の側))
                .toList();
        return new 総勘定元帳(開始残高, new 元帳の行の一覧(IntStream.range(0, 増減.size())
                .mapToObj(順 -> new 元帳の行(動き.値().get(順),
                        開始残高.足す(金額.合計(増減.subList(0, 順 + 1).stream()))))
                .toList()));
    }

    public 金額 終了残高() {
        return 行.値().isEmpty() ? 開始残高 : 行.値().getLast().残高();
    }
}
