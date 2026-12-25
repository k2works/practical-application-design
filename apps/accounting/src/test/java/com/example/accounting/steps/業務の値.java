package com.example.accounting.steps;

import io.cucumber.java.ParameterType;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/** シナリオに書く日付と金額の読み方。 */
public class 業務の値 {

    @ParameterType("\\d{4}-\\d{2}-\\d{2}")
    public LocalDate 日付(String 値) {
        return LocalDate.parse(値);
    }

    /** 3 桁ごとの区切りを付けた円の整数。 */
    @ParameterType("\\d{1,3}(?:,\\d{3})*")
    public Integer 金額(String 値) {
        return Integer.valueOf(値.replace(",", ""));
    }

    /** 「借方 売掛金 110,000、貸方 売上高 100,000・仮受消費税 10,000」の形。 */
    @ParameterType("借方 \\S+ [\\d,]+(?:・\\S+ [\\d,]+)*、貸方 \\S+ [\\d,]+(?:・\\S+ [\\d,]+)*")
    public List<仕訳の入力.行> 明細(String 値) {
        return Arrays.stream(値.split("、")).flatMap(this::片側).toList();
    }

    private Stream<仕訳の入力.行> 片側(String 値) {
        String 貸借 = 値.substring(0, 2);
        return Arrays.stream(値.substring(3).split("・"))
                .map(科目と金額 -> 科目と金額.split(" "))
                .map(組 -> new 仕訳の入力.行(貸借, 見本の科目.名前で選ぶ(組[0]), 金額(組[1])));
    }
}
