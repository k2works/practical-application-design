package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間状態;
import com.example.accounting.period.domain.期間;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.決算期;
import com.example.accounting.shared.月度;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** 起票日は、記帳できる会計期間の日付だけを使える（US-08）。 */
class 起票日Test {

    private static final 会計期間ID 四月 = new 会計期間ID(new 決算期(2027), new 月度(1));

    private final 起票日 日付 = new 起票日(LocalDate.of(2027, 4, 10));

    @Test
    void 記帳可の期間に属する() {
        assertThat(日付.属する期間(Optional.of(期間(会計期間状態.記帳可)))).isEqualTo(四月);
    }

    @Test
    void 会計期間がなければ理由を示して断る() {
        var 期間なし = Optional.<会計期間>empty();
        assertThatThrownBy(() -> 日付.属する期間(期間なし))
                .isInstanceOf(起票日の誤り.class)
                .hasMessage("2027-04-10 の会計期間がありません。起票日を直すか、会計年度を作成してください。");
    }

    @ParameterizedTest
    @EnumSource(value = 会計期間状態.class, names = "記帳可", mode = EnumSource.Mode.EXCLUDE)
    void 記帳可でなければ状態を示して断る(会計期間状態 状態) {
        var 状態の期間 = Optional.of(期間(状態));
        assertThatThrownBy(() -> 日付.属する期間(状態の期間))
                .isInstanceOf(起票日の誤り.class)
                .hasMessage("2027-04-10 の会計期間は「" + 状態 + "」です。記帳できる期間の日付を選んでください。");
    }

    private static 会計期間 期間(会計期間状態 状態) {
        return new 会計期間(四月, new 期間(LocalDate.of(2027, 4, 1), LocalDate.of(2027, 4, 30)), 状態);
    }
}
