package com.example.accounting.period.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 決算整理の対象の期間（US-16）。 */
class 会計期間の一覧Test {

    @Test
    void 決算整理の対象は_締めていない最初の期間() {
        var 一覧 = new 会計期間の一覧(List.of(
                期間を作る(1, "2027-04-01", 会計期間状態.締め済),
                期間を作る(2, "2027-05-01", 会計期間状態.記帳可),
                期間を作る(3, "2027-06-01", 会計期間状態.記帳可)));

        assertThat(一覧.整理の対象()).map(一つ -> 一つ.範囲().終了日()).contains(LocalDate.parse("2027-05-31"));
    }

    @Test
    void すべて締めていれば_対象はない() {
        assertThat(new 会計期間の一覧(List.of(期間を作る(1, "2027-04-01", 会計期間状態.締め済))).整理の対象()).isEmpty();
    }

    private static 会計期間 期間を作る(int 月度番号, String 開始日, 会計期間状態 状態) {
        LocalDate 開始 = LocalDate.parse(開始日);
        return new 会計期間(new 会計期間ID(new 決算期(2027), new 月度(月度番号)),
                new 期間(開始, 開始.withDayOfMonth(開始.lengthOfMonth())), 状態);
    }
}
