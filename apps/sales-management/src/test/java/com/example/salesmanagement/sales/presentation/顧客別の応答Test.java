package com.example.salesmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.sales.domain.十一位以下の集計;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.顧客の購入状況;
import com.example.salesmanagement.sales.domain.表の顧客の内訳;
import com.example.salesmanagement.sales.domain.記録の開始日;
import com.example.salesmanagement.sales.domain.顧客別の購入実績;
import com.example.salesmanagement.sales.domain.顧客別の購入実績の一覧;
import com.example.salesmanagement.sales.domain.顧客紐づけの実績;
import com.example.salesmanagement.shared.顧客の氏名の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * 売上の画面に出す、顧客別の応答の組み立て（US-21）。氏名は、画面に出すためだけに窓口から引く。引けない顧客は
 * 「（氏名なし）」と出す。外部キーのため、画面のテストでは氏名のない顧客を作れないので、窓口を差し替えて確かめる（IT12 M7）。
 */
class 顧客別の応答Test {

    private static final 集計期間 期間 = 集計期間.日(LocalDate.of(2030, 4, 3));
    private static final 顧客紐づけの実績 紐づけ = new 顧客紐づけの実績(1, 1, 864, 864);
    private static final 顧客番号 顧客 = new 顧客番号("CST000001");
    private static final 記録の開始日 開始日 = new 記録の開始日(LocalDate.of(2027, 1, 5));

    @Test
    void 氏名が引けない顧客は_氏名なしと出し_顧客番号と金額と回数は出す() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.empty(), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(1, 1));

        assertThat(応答.rows()).containsExactly(new 顧客別の応答.行(1, "CST000001", "（氏名なし）", 864, 1));
    }

    @Test
    void 氏名が引ける顧客は_氏名を出す() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.of("見本 花子"), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(1, 1));

        assertThat(応答.rows()).extracting(顧客別の応答.行::name).containsExactly("見本 花子");
    }

    @Test
    void 十一位以下がなければ_行を出さない() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.empty(), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(1, 1));

        assertThat(応答.belowTop()).isEmpty();
    }

    @Test
    void 十一位以下は_上位の件数の次の順位から始め_人数と合計金額だけを出す() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.empty(), new 十一位以下の集計(2, 1728, 3), new 表の顧客の内訳(1, 2));

        assertThat(応答.belowTop()).contains(new 顧客別の応答.十一位以下の行("11 位以下 2 人", 1728, 3, 864));
    }

    @Test
    void 紐づけ済みの計は_上位と十一位以下を足して出す() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.empty(), new 十一位以下の集計(2, 1728, 3), new 表の顧客の内訳(1, 2));

        assertThat(応答.linkedTotal()).contains(new 顧客別の応答.紐づけ済みの計の行("紐づけ済み 計 3 人", 2592, 4));
    }

    @Test
    void 繰り返し購入の行は_2回以上の人数と_紐づけ済みに対する割合を出す() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.empty(), new 十一位以下の集計(2, 1728, 3), new 表の顧客の内訳(1, 2));

        assertThat(応答.repeat()).contains(new 顧客別の応答.繰り返し購入の行("2 回以上購入 1 人（紐づけ済みの 33.3%）"));
    }

    @Test
    void 初めて購入の行は_期間に初めて購入した人数を出す() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.empty(), new 十一位以下の集計(2, 1728, 3), new 表の顧客の内訳(1, 2));

        assertThat(応答.first()).contains(new 顧客別の応答.初めて購入の行("期間に初めて購入 2 人", "2027-01-05"));
    }

    @Test
    void 初めて購入した顧客が0人でも_行を出す() {
        顧客別の応答 応答 = 顧客別の応答.から(一人だけの状況(new 表の顧客の内訳(0, 0)), 番号 -> Optional.empty(), 期間);

        assertThat(応答.first()).contains(new 顧客別の応答.初めて購入の行("期間に初めて購入 0 人", "2027-01-05"));
    }

    @Test
    void 二回以上がいなければ_割合は0パーセント() {
        顧客別の応答 応答 = 顧客別の応答.から(一人だけの状況(new 表の顧客の内訳(0, 0)), 番号 -> Optional.empty(), 期間);

        assertThat(応答.repeat()).contains(new 顧客別の応答.繰り返し購入の行("2 回以上購入 0 人（紐づけ済みの 0%）"));
    }

    @Test
    void 全員が2回以上なら_割合は100パーセント() {
        顧客別の応答 応答 = 顧客別の応答.から(一人だけの状況(new 表の顧客の内訳(1, 0)), 番号 -> Optional.empty(), 期間);

        assertThat(応答.repeat()).contains(new 顧客別の応答.繰り返し購入の行("2 回以上購入 1 人（紐づけ済みの 100%）"));
    }

    private static 顧客の購入状況 一人だけの状況(表の顧客の内訳 内訳) {
        return new 顧客の購入状況(紐づけ, 紐づけ, new 顧客別の購入実績の一覧(List.of(new 顧客別の購入実績(顧客, 864, 1))),
                new 十一位以下の集計(0, 0, 0), 内訳, Optional.of(開始日));
    }

    @Test
    void 顧客がいなければ_初めて購入の行は出さない() {
        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                Optional.of(開始日));

        assertThat(顧客別の応答.から(状況, 番号 -> Optional.empty(), 期間).first()).isEmpty();
    }

    @Test
    void 顧客がいなければ_繰り返し購入の行は出さない() {
        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                Optional.of(開始日));

        assertThat(顧客別の応答.から(状況, 番号 -> Optional.empty(), 期間).repeat()).isEmpty();
    }

    @Test
    void 顧客がいなければ_紐づけ済みの計は出さない() {
        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                Optional.of(開始日));

        assertThat(顧客別の応答.から(状況, 番号 -> Optional.empty(), 期間).linkedTotal()).isEmpty();
    }

    @Test
    void 顧客に紐づかない販売は_件数だけが正でも_金額だけが正でも出す() {
        顧客紐づけの実績 件数だけ = new 顧客紐づけの実績(3, 1, 3000, 3000);
        顧客紐づけの実績 金額だけ = new 顧客紐づけの実績(1, 1, 3000, 2864);
        顧客の購入状況 件数だけの状況 = new 顧客の購入状況(件数だけ, 件数だけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                Optional.of(開始日));
        顧客の購入状況 金額だけの状況 = new 顧客の購入状況(金額だけ, 金額だけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                Optional.of(開始日));

        assertThat(顧客別の応答.から(件数だけの状況, 番号 -> Optional.empty(), 期間).unlinked())
                .contains(new 顧客別の応答.未紐づけの行(2, 0));
        assertThat(顧客別の応答.から(金額だけの状況, 番号 -> Optional.empty(), 期間).unlinked())
                .contains(new 顧客別の応答.未紐づけの行(0, 136));
    }

    @Test
    void 顧客に紐づかない販売があれば_件数と金額を出し_なければ出さない() {
        顧客紐づけの実績 匿名あり = new 顧客紐づけの実績(3, 1, 3000, 864);
        顧客の購入状況 あり = new 顧客の購入状況(匿名あり, 匿名あり, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                Optional.of(開始日));
        顧客の購入状況 なし = new 顧客の購入状況(紐づけ, 紐づけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                Optional.of(開始日));

        assertThat(顧客別の応答.から(あり, 番号 -> Optional.empty(), 期間).unlinked())
                .contains(new 顧客別の応答.未紐づけの行(2, 2136));
        assertThat(顧客別の応答.から(なし, 番号 -> Optional.empty(), 期間).unlinked()).isEmpty();
    }

    @Test
    void 歳暮の一言は_12月を含む期間で表に行があるときだけ出す() {
        集計期間 十二月 = 集計期間.日(LocalDate.of(2030, 12, 4));

        assertThat(顧客別の応答.から(一人だけの状況(new 表の顧客の内訳(0, 0)), 番号 -> Optional.empty(), 十二月).seasonNote())
                .contains("12 月は歳暮の大口の注文が上位に並びます。固定客の動きは、12 月以外の月か、前の年の 12 月で見てください。");
        assertThat(顧客別の応答.から(一人だけの状況(new 表の顧客の内訳(0, 0)), 番号 -> Optional.empty(), 期間).seasonNote()).isEmpty();
        assertThat(顧客別の応答.から(顧客がいない状況(), 番号 -> Optional.empty(), 十二月).seasonNote()).isEmpty();
    }

    @Test
    void 前の年の12月の記録がそろわなければ_歳暮の一言は前の年を案内しない() {
        // 記録の開始日は 2027-01-05 なので、2026 年の 12 月はない
        集計期間 最初の十二月 = 集計期間.日(LocalDate.of(2027, 12, 4));

        assertThat(顧客別の応答.から(一人だけの状況(new 表の顧客の内訳(0, 0)), 番号 -> Optional.empty(), 最初の十二月).seasonNote())
                .contains("12 月は歳暮の大口の注文が上位に並びます。固定客の動きは、12 月以外の月で見てください。");
    }

    private static 顧客の購入状況 顧客がいない状況() {
        return new 顧客の購入状況(紐づけ, 紐づけ, new 顧客別の購入実績の一覧(List.of()), new 十一位以下の集計(0, 0, 0),
                new 表の顧客の内訳(0, 0), Optional.of(開始日));
    }

    @ParameterizedTest(name = "{0} の件数の比べ方は「{3}」")
    @MethodSource("比べ方の文言の表")
    void 比べ方の文言は_期間の種類で前週_前月_前期に変わり_比べられない理由で出し分ける(
            集計期間 期間, 顧客紐づけの実績 今期, 顧客紐づけの実績 前期, String 期待) {
        顧客の購入状況 状況 = new 顧客の購入状況(今期, 前期,
                new 顧客別の購入実績の一覧(List.of(new 顧客別の購入実績(顧客, 864, 1))), new 十一位以下の集計(0, 0, 0), new 表の顧客の内訳(0, 0),
                        Optional.of(開始日));

        assertThat(顧客別の応答.から(状況, 番号 -> Optional.empty(), 期間).rate().countChange()).isEqualTo(期待);
    }

    static Stream<Arguments> 比べ方の文言の表() {
        顧客紐づけの実績 五十パーセント = new 顧客紐づけの実績(2, 1, 2000, 1000);
        顧客紐づけの実績 全部 = new 顧客紐づけの実績(2, 2, 2000, 2000);
        顧客紐づけの実績 販売なし = new 顧客紐づけの実績(0, 0, 0, 0);
        LocalDate 日 = LocalDate.of(2030, 4, 3);
        return Stream.of(
                Arguments.of(集計期間.日(日), 全部, 五十パーセント, "前週との差 +50 ポイント（前週 50%、1 / 2 件）"),
                Arguments.of(集計期間.週(日), 五十パーセント, 全部, "前週との差 -50 ポイント（前週 100%、2 / 2 件）"),
                Arguments.of(集計期間.月(日), 全部, 販売なし, "前月との差 なし（前月の紐づけ率を出せません）"),
                Arguments.of(集計期間.任意(日, 日.plusDays(2)), 全部, 販売なし, "前期との差 なし（前期の紐づけ率を出せません）"),
                Arguments.of(集計期間.月(日), 販売なし, 全部, "前月との差 なし（この期間の紐づけ率を出せません）"),
                Arguments.of(集計期間.日(日), 販売なし, 販売なし, "前週との差 なし（この期間の紐づけ率を出せません）"));
    }

    private static 顧客別の応答 応答にする(顧客の氏名の照会 氏名, 十一位以下の集計 十一位以下, 表の顧客の内訳 内訳) {
        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ,
                new 顧客別の購入実績の一覧(List.of(new 顧客別の購入実績(顧客, 864, 1))), 十一位以下, 内訳, Optional.of(開始日));
        return 顧客別の応答.から(状況, 氏名, 期間);
    }
}
