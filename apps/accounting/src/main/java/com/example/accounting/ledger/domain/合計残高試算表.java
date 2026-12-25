package com.example.accounting.ledger.domain;

import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.金額;
import java.util.List;
import java.util.function.Function;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 合計残高試算表。
 * 期間の中の、科目ごとの残高と増減。科目の表示順に並ぶ。
 */
@ValueObject
public record 合計残高試算表(List<試算表の行> 行) {

    public 合計残高試算表 {
        行 = List.copyOf(行);
    }

    /** 動きも残高もない科目は、行にしない。 */
    public static 合計残高試算表 作る(勘定科目の一覧 科目, 科目の増減の一覧 期間より前, 科目の増減の一覧 期間中) {
        return new 合計残高試算表(科目.値().stream()
                .map(一つ -> 試算表の行.作る(一つ, 期間より前.科目で探す(一つ.コード()), 期間中.科目で探す(一つ.コード())))
                .filter(試算表の行::示すものがある)
                .toList());
    }

    public 金額 借方の合計() {
        return 金額.合計(行.stream().map(一つ -> 一つ.期間中().借方()));
    }

    public 金額 貸方の合計() {
        return 金額.合計(行.stream().map(一つ -> 一つ.期間中().貸方()));
    }

    /** 増減の合計と、開始と終了の残高の、どれも借方と貸方で等しい。違えば、残高の記録が壊れている。 */
    public boolean 貸借が一致する() {
        return 借方の合計().equals(貸方の合計())
                && 両側が等しい(試算表の行::開始残高)
                && 両側が等しい(試算表の行::終了残高);
    }

    private boolean 両側が等しい(Function<試算表の行, 金額> 残高) {
        return 側の合計(貸借区分.借方, 残高).equals(側の合計(貸借区分.貸方, 残高));
    }

    private 金額 側の合計(貸借区分 側, Function<試算表の行, 金額> 残高) {
        return 金額.合計(行.stream().filter(一つ -> 一つ.残高の側() == 側).map(残高));
    }
}
