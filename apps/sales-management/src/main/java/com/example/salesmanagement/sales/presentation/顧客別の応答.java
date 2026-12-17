package com.example.salesmanagement.sales.presentation;

import com.example.salesmanagement.sales.domain.顧客の購入状況;
import com.example.salesmanagement.sales.domain.顧客別の購入実績;
import com.example.salesmanagement.sales.domain.顧客紐づけの実績;
import com.example.salesmanagement.shared.顧客の氏名の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 売上の画面に出す、顧客紐づけ率と顧客別の購入実績の上位。氏名は、画面に出すためだけに窓口から引き、ほかへは渡さない
 * （Q35、IT7 Q11）。
 */
public record 顧客別の応答(
        String countRate,
        String amountRate,
        List<行> rows,
        boolean hasUnlinked,
        long unlinkedCount,
        long unlinkedAmount) {

    private static final String 氏名なし = "（氏名なし）";

    public 顧客別の応答 {
        rows = List.copyOf(rows);
    }

    /** 上位の 1 行。氏名は表示のためだけ。 */
    public record 行(int rank, String customerNumber, String name, long amount, long count) {
    }

    static 顧客別の応答 から(顧客の購入状況 状況, 顧客の氏名の照会 氏名) {
        顧客紐づけの実績 紐づけ = 状況.紐づけ();
        AtomicInteger 順位 = new AtomicInteger();
        return new 顧客別の応答(
                率の表示(紐づけ.件数の率(), 紐づけ.紐づけた販売件数(), 紐づけ.販売件数(), " 件"),
                率の表示(紐づけ.金額の率(), 紐づけ.紐づけた金額(), 紐づけ.金額(), " 円"),
                状況.上位().stream().map(実績 -> 行にする(順位.incrementAndGet(), 実績, 氏名)).toList(),
                紐づけ.未紐づけの件数() > 0 || 紐づけ.未紐づけの金額() > 0,
                紐づけ.未紐づけの件数(),
                紐づけ.未紐づけの金額());
    }

    private static 行 行にする(int 順位, 顧客別の購入実績 実績, 顧客の氏名の照会 氏名) {
        顧客番号 顧客 = 実績.顧客();
        return new 行(順位, 顧客.値(), 氏名.氏名(顧客).orElse(氏名なし), 実績.購入金額(), 実績.購入回数());
    }

    /** 例：50%（1 / 2 件）。分母が 0 なら販売がないこと、負なら取消が上回ることを伝える。 */
    private static String 率の表示(Optional<BigDecimal> 率, long 紐づけた, long 全体, String 単位) {
        return 率.map(割合 -> 割合.stripTrailingZeros().toPlainString() + "%（"
                        + 桁区切り(紐づけた) + " / " + 桁区切り(全体) + 単位 + "）")
                .orElse(全体 == 0 ? "なし（期間に販売がありません）" : "なし（取消が販売を上回っています）");
    }

    static String 桁区切り(long 値) {
        return String.format(Locale.ROOT, "%,d", 値);
    }
}
