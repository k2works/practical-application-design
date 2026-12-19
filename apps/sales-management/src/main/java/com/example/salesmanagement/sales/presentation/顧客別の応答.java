package com.example.salesmanagement.sales.presentation;

import com.example.salesmanagement.sales.domain.紐づけ率の増減;
import com.example.salesmanagement.sales.domain.十一位以下の集計;
import com.example.salesmanagement.sales.domain.比べた結果;
import com.example.salesmanagement.sales.domain.比べられない理由;
import com.example.salesmanagement.sales.domain.紐づけ済みの合計;
import com.example.salesmanagement.sales.domain.初めて購入した顧客の集計;
import com.example.salesmanagement.sales.domain.繰り返し購入の集計;
import com.example.salesmanagement.sales.domain.記録の開始日;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.顧客の購入状況;
import com.example.salesmanagement.sales.domain.顧客別の購入実績;
import com.example.salesmanagement.sales.domain.顧客別の購入実績の一覧;
import com.example.salesmanagement.sales.domain.顧客紐づけの実績;
import com.example.salesmanagement.shared.顧客の氏名の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * 売上の画面に出す、顧客紐づけ率と顧客別の購入実績の上位。氏名は、画面に出すためだけに窓口から引き、ほかへは渡さない
 * （Q35、IT7 Q11）。
 */
public record 顧客別の応答(
        紐づけ率の表示 rate,
        List<行> rows,
        Optional<未紐づけの行> unlinked,
        Optional<十一位以下の行> belowTop,
        Optional<紐づけ済みの計の行> linkedTotal,
        Optional<繰り返し購入の行> repeat,
        Optional<初めて購入の行> first,
        Optional<String> seasonNote) {

    private static final String 氏名なし = "（氏名なし）";

    public 顧客別の応答 {
        rows = List.copyOf(rows);
    }

    /** 顧客紐づけ率の、件数と金額と、前の期間との差。 */
    public record 紐づけ率の表示(String count, String amount, String countChange, String amountChange) {
    }

    /** 上位の 1 行。氏名は表示のためだけ。 */
    public record 行(int rank, String customerNumber, String name, long amount, long count) {
    }

    /** 顧客に紐づかない（匿名の）販売の件数と金額。上位の表の外に出す。 */
    public record 未紐づけの行(long count, long amount) {
    }

    /** 上位に入らなかった顧客の見出し（例：11 位以下 2 人）、合計金額、購入回数の合計、1 人あたりの平均金額。氏名・顧客番号は持たない。 */
    public record 十一位以下の行(String label, long amount, long count, long average) {
    }

    /** 表に出る顧客（上位と 11 位以下）の見出し（例：紐づけ済み 計 12 人）、合計金額、購入回数の合計。 */
    public record 紐づけ済みの計の行(String label, long amount, long count) {
    }

    /** 期間に 2 回以上購入した顧客の人数と、紐づけ済みの顧客に対する割合（例：2 回以上購入 3 人（紐づけ済みの 25%））。 */
    public record 繰り返し購入の行(String label) {
    }

    /** 期間に初めて購入した顧客の人数（例：期間に初めて購入 2 人）と、売上の記録の開始日（例：2027-01-05）。 */
    public record 初めて購入の行(String label, String since) {
    }

    static 顧客別の応答 から(顧客の購入状況 状況, 顧客の氏名の照会 氏名, 集計期間 期間) {
        顧客紐づけの実績 紐づけ = 状況.紐づけ();
        List<顧客別の購入実績> 上位 = 状況.上位().stream().toList();
        return new 顧客別の応答(
                紐づけ率の表示(状況, 期間),
                IntStream.range(0, 上位.size()).mapToObj(添字 -> 行にする(添字 + 1, 上位.get(添字), 氏名)).toList(),
                未紐づけの行(紐づけ),
                十一位以下の行(状況.十一位以下()),
                紐づけ済みの計の行(状況.紐づけ済みの合計()),
                繰り返し購入の行(状況.繰り返し購入の集計()),
                初めて購入の行(状況.初めて購入した顧客の集計(), 状況.開始日()),
                期間.十二月を含む() && !上位.isEmpty() ? 歳暮の一言(状況.開始日(), 期間) : Optional.empty());
    }

    /**
     * 歳暮の月の読み方の一言。前の年の 12 月の記録がそろわなければ、その月は案内しない。
     * 表に行があれば紐づけ済みの顧客がいるので、開始日はある（{@code 顧客の購入状況} が確かめる）。
     */
    private static Optional<String> 歳暮の一言(Optional<記録の開始日> 開始日, 集計期間 期間) {
        return 開始日.map(開始 -> "12 月は歳暮の大口の注文が上位に並びます。固定客の動きは、12 月以外の月"
                + (開始.前の年の十二月がそろうか(期間) ? "か、前の年の 12 月" : "") + "で見てください。");
    }

    private static 紐づけ率の表示 紐づけ率の表示(顧客の購入状況 状況, 集計期間 期間) {
        顧客紐づけの実績 今期 = 状況.紐づけ();
        顧客紐づけの実績 前期 = 状況.前期の紐づけ();
        紐づけ率の増減 増減 = 状況.増減();
        return new 紐づけ率の表示(
                率の表示(今期.件数の率(), 今期.紐づけた販売件数(), 今期.販売件数(), " 件"),
                率の表示(今期.金額の率(), 今期.紐づけた金額(), 今期.金額(), " 円"),
                比べ方の表示(期間, 増減.件数の比べた結果(), 前の期間の説明(期間, 前期.件数の率(),
                        件数の表示(前期.紐づけた販売件数(), 前期.販売件数(), " 件"))),
                比べ方の表示(期間, 増減.金額の比べた結果(), 前の期間の説明(期間, 前期.金額の率(),
                        件数の表示(前期.紐づけた金額(), 前期.金額(), " 円"))));
    }

    private static Optional<未紐づけの行> 未紐づけの行(顧客紐づけの実績 紐づけ) {
        return 紐づけ.未紐づけの件数() > 0 || 紐づけ.未紐づけの金額() > 0
                ? Optional.of(new 未紐づけの行(紐づけ.未紐づけの件数(), 紐づけ.未紐づけの金額()))
                : Optional.empty();
    }

    private static Optional<十一位以下の行> 十一位以下の行(十一位以下の集計 集計) {
        return 集計.あるか() ? Optional.of(new 十一位以下の行(十一位以下の表示(集計), 集計.合計金額(), 集計.購入回数(), 集計.平均金額()))
                : Optional.empty();
    }

    private static Optional<紐づけ済みの計の行> 紐づけ済みの計の行(紐づけ済みの合計 合計) {
        return 合計.あるか()
                ? Optional.of(new 紐づけ済みの計の行("紐づけ済み 計 " + 桁区切り(合計.人数()) + " 人", 合計.金額(), 合計.回数()))
                : Optional.empty();
    }

    private static Optional<繰り返し購入の行> 繰り返し購入の行(繰り返し購入の集計 集計) {
        return 集計.割合().map(率 -> new 繰り返し購入の行(
                "2 回以上購入 " + 桁区切り(集計.人数()) + " 人（紐づけ済みの " + 割合(率) + "%）"));
    }

    private static Optional<初めて購入の行> 初めて購入の行(初めて購入した顧客の集計 集計, Optional<記録の開始日> 開始日) {
        return 開始日.filter(無視 -> 集計.あるか())
                .map(開始 -> new 初めて購入の行("期間に初めて購入 " + 桁区切り(集計.人数()) + " 人", 開始.日().toString()));
    }

    /** 例：11 位以下 2 人。見出しの順位は、上位の件数から作る。氏名・顧客番号は出さない。 */
    private static String 十一位以下の表示(十一位以下の集計 集計) {
        return (顧客別の購入実績の一覧.上位の件数 + 1) + " 位以下 " + 桁区切り(集計.人数()) + " 人";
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

    /**
     * 例：前週との差 +7 ポイント（前週 55%、11 / 20 件）。売上の「前週比」（割合）と区別するため、率の差は「との差」と書く。
     * 前の期間の件数も並べる（件数が少ないと、率は大きく振れる）。比べられないときは、理由を伝える。
     */
    private static String 比べ方の表示(集計期間 期間, 比べた結果 結果, String 前の期間の説明) {
        return switch (結果) {
            case 比べた結果.比べられた(BigDecimal 差) -> 期間.差の名前() + " " + 符号つき(差) + " ポイント（" + 前の期間の説明 + "）";
            case 比べた結果.比べられない(比べられない理由 理由) -> 期間.差の名前() + " なし（" + 理由の説明(期間, 理由) + "）";
        };
    }

    private static String 前の期間の説明(集計期間 期間, Optional<BigDecimal> 前の率, String 前の件数) {
        return 前の率.map(率 -> 期間.比べる相手の名前() + " " + 割合(率) + "%、" + 前の件数).orElse("");
    }

    private static String 理由の説明(集計期間 期間, 比べられない理由 理由) {
        return switch (理由) {
            case 今期の率が出せない -> "この期間の紐づけ率を出せません";
            case 前の期間の率が出せない -> 期間.比べる相手の名前() + "の紐づけ率を出せません";
        };
    }
    private static String 件数の表示(long 紐づけた, long 全体, String 単位) {
        return 桁区切り(紐づけた) + " / " + 桁区切り(全体) + 単位;
    }
    private static String 符号つき(BigDecimal 差) {
        return (差.signum() > 0 ? "+" : "") + 割合(差);
    }

    private static String 割合(BigDecimal 値) {
        return 値.stripTrailingZeros().toPlainString();
    }

    static String 桁区切り(long 値) {
        return String.format(Locale.ROOT, "%,d", 値);
    }
}
