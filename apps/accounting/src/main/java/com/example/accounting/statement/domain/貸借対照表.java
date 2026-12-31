package com.example.accounting.statement.domain;

import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.master.domain.中分類;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 貸借対照表。
 * 期首から期間末までの増減から作る。当期の利益は、締める前でも純資産に示す。
 */
@ValueObject
public record 貸借対照表(貸借対照表の部 資産の部, 貸借対照表の部 負債の部, 貸借対照表の部 純資産の部, 金額 当期の利益) {

    public static 貸借対照表 作る(勘定科目の一覧 科目, 科目の増減の一覧 期首から期間末まで) {
        return 作る(科目, 期首から期間末まで, Set.of());
    }

    /** 比較で行をそろえるために、残高がなくても示す科目を指定して作る。 */
    public static 貸借対照表 作る(勘定科目の一覧 科目, 科目の増減の一覧 期首から期間末まで, Set<勘定科目コード> 常に示す) {
        金額 利益 = 利益を求める(科目, 期首から期間末まで);
        貸借対照表の部 純資産 = 部を作る(取引要素区分.純資産, 科目, 期首から期間末まで, 常に示す)
                .足す(new 財務諸表の行("当期の利益", 利益, true, Optional.empty()));
        return new 貸借対照表(部を作る(取引要素区分.資産, 科目, 期首から期間末まで, 常に示す),
                部を作る(取引要素区分.負債, 科目, 期首から期間末まで, 常に示す), 純資産, 利益);
    }

    /** 部の順に並べた、すべての行。 */
    public Stream<財務諸表の行> すべての行() {
        return Stream.of(資産の部, 負債の部, 純資産の部).flatMap(部 -> 部.行().stream());
    }

    public 金額 資産の合計() {
        return 資産の部.合計();
    }

    public 金額 負債と純資産の合計() {
        return 負債の部.合計().足す(純資産の部.合計());
    }

    /** 違えば、残高の記録が壊れている。 */
    public boolean 貸借が一致する() {
        return 資産の合計().equals(負債と純資産の合計());
    }

    /** 収益から費用を引いた額。収益は貸方、費用は借方が正なので、貸方から借方を引いた合計になる。 */
    private static 金額 利益を求める(勘定科目の一覧 科目, 科目の増減の一覧 増減) {
        return 金額.合計(科目.値().stream()
                .filter(一つ -> 一つ.分類().要素() == 取引要素区分.収益 || 一つ.分類().要素() == 取引要素区分.費用)
                .map(一つ -> 増減.科目で探す(一つ.コード()))
                .map(一つ -> 一つ.貸方().引く(一つ.借方())));
    }

    /** 流動と固定の小計の下に科目を並べ、どちらでもない科目は後ろに並べる。残高のない科目は示さない。 */
    private static 貸借対照表の部 部を作る(取引要素区分 要素, 勘定科目の一覧 科目, 科目の増減の一覧 増減,
            Set<勘定科目コード> 常に示す) {
        List<残高のある科目> 対象 = 科目.値().stream()
                .filter(一つ -> 一つ.分類().要素() == 要素)
                .map(一つ -> 残高のある科目.作る(一つ, 増減))
                .filter(一つ -> !一つ.金額().ゼロである() || 常に示す.contains(一つ.コード()))
                .toList();
        List<財務諸表の行> 行 = new ArrayList<>();
        Stream.of(中分類.values()).filter(分類 -> 分類.取引要素() == 要素).forEach(分類 -> {
            List<残高のある科目> 中 = 対象.stream().filter(一つ -> 属する(一つ, 分類)).toList();
            行.add(財務諸表の行.小計(分類.name(), 金額.合計(中.stream().map(残高のある科目::金額))));
            中.forEach(一つ -> 行.add(一つ.行にする()));
        });
        対象.stream().filter(一つ -> 中分類.コードから求める(一つ.コード()).isEmpty())
                .forEach(一つ -> 行.add(一つ.行にする()));
        return new 貸借対照表の部(行);
    }

    private static boolean 属する(残高のある科目 対象, 中分類 分類) {
        return 中分類.コードから求める(対象.コード()).filter(分類::equals).isPresent();
    }
}
