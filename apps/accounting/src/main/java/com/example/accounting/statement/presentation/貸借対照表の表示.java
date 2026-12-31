package com.example.accounting.statement.presentation;

import com.example.accounting.shared.金額;
import com.example.accounting.statement.application.比較の列;
import com.example.accounting.statement.application.貸借対照表の照会結果;
import com.example.accounting.statement.domain.貸借対照表;
import com.example.accounting.statement.domain.貸借対照表の部;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;

/**
 * 貸借対照表の表示。財務諸表のマイナスは「△」で表す。
 */
public record 貸借対照表の表示(
        String asOf,
        LocalDate from,
        boolean provisional,
        List<String> compared,
        List<部の表示> parts,
        行の表示 liabilitiesAndEquity,
        boolean balanced) {

    public 貸借対照表の表示 {
        compared = List.copyOf(compared);
        parts = List.copyOf(parts);
    }

    /** 資産、負債、純資産の部。 */
    public record 部の表示(String name, List<行の表示> rows, 行の表示 total) {

        public 部の表示 {
            rows = List.copyOf(rows);
        }

        static 部の表示 部から作る(String 名称, 貸借対照表の部 部, List<Optional<貸借対照表の部>> 対象) {
            return new 部の表示(名称,
                    IntStream.range(0, 部.行().size())
                            .mapToObj(位置 -> 行の表示.行から作る(部.行().get(位置),
                                    対象.stream().map(一つ -> 一つ.map(値 -> 値.行().get(位置).金額())).toList()))
                            .toList(),
                    合計の行(名称 + "の合計", 部.合計(), 対象.stream().map(一つ -> 一つ.map(貸借対照表の部::合計)).toList()));
        }
    }

    static 貸借対照表の表示 結果から作る(貸借対照表の照会結果 結果, LocalDate 末日) {
        貸借対照表 表 = 結果.表();
        List<比較の列<貸借対照表>> 列 = 結果.比較();
        return new 貸借対照表の表示(
                "%d 年 %d 月 %d 日現在".formatted(末日.getYear(), 末日.getMonthValue(), 末日.getDayOfMonth()), 結果.期首(), 結果.暫定(),
                列.stream().map(比較の見出し::列から作る).toList(),
                List.of(部の表示.部から作る("資産", 表.資産の部(), 対象(列, 貸借対照表::資産の部)),
                        部の表示.部から作る("負債", 表.負債の部(), 対象(列, 貸借対照表::負債の部)),
                        部の表示.部から作る("純資産", 表.純資産の部(), 対象(列, 貸借対照表::純資産の部))),
                合計の行("負債・純資産の合計", 表.負債と純資産の合計(), 対象(列, 貸借対照表::負債と純資産の合計)),
                表.貸借が一致する());
    }

    private static <T> List<Optional<T>> 対象(List<比較の列<貸借対照表>> 列, Function<貸借対照表, T> 取り出す) {
        return 列.stream().map(一つ -> 一つ.表().map(取り出す)).toList();
    }

    private static 行の表示 合計の行(String 名称, 金額 値, List<Optional<金額>> 対象) {
        return new 行の表示(名称, 行の表示.金額を表す(値), false, null, 行の表示.比較の欄を作る(値, 対象));
    }
}
