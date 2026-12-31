package com.example.accounting.statement.presentation;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import com.example.accounting.statement.domain.比較;
import com.example.accounting.statement.domain.財務諸表の行;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** 財務諸表の行の表示。マイナスは「△」で表す。code がある行は、総勘定元帳を開ける。 */
public record 行の表示(String name, String amount, boolean account, String code, List<比較の欄> comparisons) {

    public 行の表示 {
        comparisons = List.copyOf(comparisons);
    }

    /** 比較の対象の金額と、増減額と増減率。対象の残高がなければ、空欄にせず「なし」にする（0 と区別する）。 */
    public record 比較の欄(String amount, String difference, String rate) {

        private static final 比較の欄 なし = new 比較の欄("なし", "なし", "なし");

        static 比較の欄 比較から作る(比較 値) {
            金額 差 = 値.増減額();
            return new 比較の欄(金額を表す(値.対象()), 符号を付ける(差.負である(), 差.ゼロである(), 金額を表す(差)),
                    値.増減率().map(比較の欄::率を表す).orElse("—"));
        }

        private static String 率を表す(BigDecimal 率) {
            return 符号を付ける(率.signum() < 0, 率.signum() == 0, "%,.2f".formatted(率.abs())) + " %";
        }

        /** 負の数の「△」は、呼び出し元の表し方に任せる。増えたときだけ「+」を足す。 */
        private static String 符号を付ける(boolean 負, boolean ゼロ, String 数字) {
            if (負) {
                return 数字.startsWith("△") ? 数字 : "△" + 数字;
            }
            return ゼロ ? 数字 : "+" + 数字;
        }
    }

    /** 比較の対象の行は、同じ並びの同じ位置にある。 */
    static 行の表示 行から作る(財務諸表の行 行, List<Optional<金額>> 対象) {
        return new 行の表示(行.名称(), 金額を表す(行.金額()), 行.科目の行(), 行.科目().map(勘定科目コード::値).orElse(null),
                比較の欄を作る(行.金額(), 対象));
    }

    static List<比較の欄> 比較の欄を作る(金額 当期, List<Optional<金額>> 対象) {
        return 対象.stream()
                .map(一つ -> 一つ.map(値 -> 比較の欄.比較から作る(new 比較(当期, 値))).orElse(比較の欄.なし))
                .toList();
    }

    static String 金額を表す(金額 値) {
        String 数字 = "%,d".formatted(値.値().abs().toBigIntegerExact());
        return 値.負である() ? "△" + 数字 : 数字;
    }
}
