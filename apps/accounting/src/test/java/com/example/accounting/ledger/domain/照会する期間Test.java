package com.example.accounting.ledger.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.period.domain.会計年度;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 試算表の期間は、1 つの会計年度の中の月の範囲で選ぶ。 */
class 照会する期間Test {

    private static final 会計期間の一覧 二年度 = new 会計期間の一覧(Stream.of("2027-04-01", "2028-04-01")
            .flatMap(日付 -> 会計年度.始める(LocalDate.parse(日付)).月ごとの期間().値().stream()).toList());

    @Test
    void 月の初日と末日で選ぶ() {
        照会する期間 期間 = 照会する期間.選ぶ(二年度, LocalDate.of(2027, 5, 1), LocalDate.of(2027, 6, 30));

        assertThat(期間.最初().値()).isEqualTo(2);
        assertThat(期間.最後().値()).isEqualTo(3);
        assertThat(期間.範囲().開始日()).isEqualTo(LocalDate.of(2027, 5, 1));
        assertThat(期間.範囲().終了日()).isEqualTo(LocalDate.of(2027, 6, 30));
    }

    @ParameterizedTest
    @CsvSource({
            "2027-05-02,2027-05-31,期間は、一覧の月から選んでください。",
            "2027-05-01,2027-05-30,期間は、一覧の月から選んでください。",
            "2027-06-01,2027-05-31,終わりの月は、始まりの月以降にしてください。",
            "2028-03-01,2028-04-30,期間は、1 つの会計年度の中で選んでください。"})
    void 選べない期間は理由を示す(LocalDate 開始日, LocalDate 終了日, String 理由) {
        assertThatThrownBy(() -> 照会する期間.選ぶ(二年度, 開始日, 終了日))
                .isInstanceOf(業務ルール違反.class).hasMessage(理由);
    }

    @ParameterizedTest
    @CsvSource({"2027-01-15,2027-04-01", "2027-06-15,2027-06-01", "2030-01-01,2029-03-01"})
    void 初めは今日の月を選び_なければ近い月を選ぶ(LocalDate 今日, LocalDate 開始日) {
        assertThat(照会する期間.初めに示す(二年度, 今日).orElseThrow().範囲().開始日()).isEqualTo(開始日);
    }

    @Test
    void 期首からは_同じ年度の最初の月から指定した月まで() {
        照会する期間 期間 = 照会する期間.期首から(二年度, LocalDate.of(2028, 5, 31));

        assertThat(期間.範囲().開始日()).isEqualTo(LocalDate.of(2028, 4, 1));
        assertThat(期間.範囲().終了日()).isEqualTo(LocalDate.of(2028, 5, 31));
    }

    @Test
    void 会計期間がなければ_初めに示す期間もない() {
        assertThat(照会する期間.初めに示す(new 会計期間の一覧(List.of()), LocalDate.of(2027, 4, 1))).isEmpty();
    }
}
