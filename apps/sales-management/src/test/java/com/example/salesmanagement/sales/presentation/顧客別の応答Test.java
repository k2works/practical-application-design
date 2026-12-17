package com.example.salesmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.sales.domain.十一位以下の集計;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.顧客の購入状況;
import com.example.salesmanagement.sales.domain.顧客別の購入実績;
import com.example.salesmanagement.sales.domain.顧客別の購入実績の一覧;
import com.example.salesmanagement.sales.domain.顧客紐づけの実績;
import com.example.salesmanagement.shared.顧客の氏名の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * 売上の画面に出す、顧客別の応答の組み立て（US-21）。氏名は、画面に出すためだけに窓口から引く。引けない顧客は
 * 「（氏名なし）」と出す。外部キーのため、画面のテストでは氏名のない顧客を作れないので、窓口を差し替えて確かめる（IT12 M7）。
 */
class 顧客別の応答Test {

    private static final 集計期間 期間 = 集計期間.日(LocalDate.of(2030, 4, 3));
    private static final 顧客紐づけの実績 紐づけ = new 顧客紐づけの実績(1, 1, 864, 864);
    private static final 顧客番号 顧客 = new 顧客番号("CST000001");

    @Test
    void 氏名が引けない顧客は_氏名なしと出し_顧客番号と金額と回数は出す() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.empty(), new 十一位以下の集計(0, 0));

        assertThat(応答.rows()).containsExactly(new 顧客別の応答.行(1, "CST000001", "（氏名なし）", 864, 1));
    }

    @Test
    void 氏名が引ける顧客は_氏名を出す() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.of("見本 花子"), new 十一位以下の集計(0, 0));

        assertThat(応答.rows()).extracting(顧客別の応答.行::name).containsExactly("見本 花子");
    }

    @Test
    void 十一位以下がなければ_行を出さない() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.empty(), new 十一位以下の集計(0, 0));

        assertThat(応答.hasBelowTop()).isFalse();
    }

    @Test
    void 十一位以下は_上位の件数の次の順位から始め_人数と合計金額だけを出す() {
        顧客別の応答 応答 = 応答にする(番号 -> Optional.empty(), new 十一位以下の集計(2, 1728));

        assertThat(応答.hasBelowTop()).isTrue();
        assertThat(応答.belowTopLabel()).isEqualTo("11 位以下 2 人");
        assertThat(応答.belowTopAmount()).isEqualTo(1728);
    }

    private static 顧客別の応答 応答にする(顧客の氏名の照会 氏名, 十一位以下の集計 十一位以下) {
        顧客の購入状況 状況 = new 顧客の購入状況(紐づけ, 紐づけ,
                new 顧客別の購入実績の一覧(List.of(new 顧客別の購入実績(顧客, 864, 1))), 十一位以下);
        return 顧客別の応答.から(状況, 氏名, 期間);
    }
}
