package com.example.productionmanagement.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** 担当者を選ぶ欄に、だれをどう並べるか（US-39）。 */
class 担当者の欄Test {

    private static final 選べる人 プレス = new 選べる人("WK-1", "プレスの人", "200");
    private static final 選べる人 仕上 = new 選べる人("WK-2", "仕上の人", "210");
    private static final 選べる人の一覧 全員 = new 選べる人の一覧(List.of(仕上, プレス));

    @Test
    void 共用端末では_端末と同じ部門の人を先に出し_ほかの部門の人を分ける() {
        担当者の欄 欄 = 担当者の欄.共用端末(全員, "200", "");

        assertThat(欄.shared()).isTrue();
        assertThat(欄.near().people()).containsExactly(プレス);
        assertThat(欄.others().people()).containsExactly(仕上);
        assertThat(欄.othersOpen()).isFalse();
    }

    @Test
    void ほかの部門の人を選んでいるか_同じ部門の人がいなければ_ほかの部門の人も開いておく() {
        assertThat(担当者の欄.共用端末(全員, "200", "WK-2").othersOpen()).isTrue();
        assertThat(担当者の欄.共用端末(全員, "200", "WK-1").othersOpen()).isFalse();
        assertThat(担当者の欄.共用端末(new 選べる人の一覧(List.of(仕上)), "200", "").othersOpen()).isTrue();
    }

    @Test
    void 個人のログインでは分けない() {
        担当者の欄 欄 = 担当者の欄.個人のログイン(全員, "WK-1");

        assertThat(欄.shared()).isFalse();
        assertThat(欄.near().people()).containsExactly(仕上, プレス);
        assertThat(欄.others().people()).isEmpty();
        assertThat(欄.chosen()).isEqualTo("WK-1");
    }
}
