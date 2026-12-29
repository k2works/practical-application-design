package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.period.domain.会計年度;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間状態;
import com.example.accounting.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class 訂正の日付Test {

    @ParameterizedTest
    @CsvSource({
        // 締めた月の数, 元の仕訳の日付, 既定
        "0, 2027-05-20, 2027-05-20",
        "1, 2027-05-20, 2027-05-20",
        "1, 2027-04-10, 2027-05-01",
        "2, 2027-04-10, 2027-06-01"
    })
    void 元の月が締め前なら元の日付_締め後なら次の締め前の月の初日(int 締めた月の数, LocalDate 元の日付, LocalDate 期待) {
        assertThat(訂正の日付.既定(一覧(締めた月の数), 元の日付)).contains(new 訂正の日付(期待));
    }

    @Test
    void 記帳できる期間がなければ_決められない() {
        assertThat(訂正の日付.既定(一覧(12), LocalDate.of(2027, 5, 1))).isEmpty();
    }

    @Test
    void 元の仕訳の起票日より前は断り_同じ日は通す() {
        起票日 元 = new 起票日(LocalDate.of(2027, 5, 10));
        訂正の日付 前の日 = new 訂正の日付(LocalDate.of(2027, 5, 9));

        assertThatThrownBy(() -> 前の日.確かめる(元))
                .isInstanceOf(業務ルール違反.class).hasMessage("訂正の日付は、元の仕訳の起票日（2027-05-10）より前にできません。");
        assertThatCode(() -> new 訂正の日付(LocalDate.of(2027, 5, 10)).確かめる(元)).doesNotThrowAnyException();
    }

    private static 会計期間の一覧 一覧(int 締めた月の数) {
        List<会計期間> 期間 = 会計年度.始める(LocalDate.of(2027, 4, 1)).月ごとの期間().値();
        return new 会計期間の一覧(IntStream.range(0, 期間.size())
                .mapToObj(順 -> 順 < 締めた月の数
                        ? new 会計期間(期間.get(順).番号(), 期間.get(順).範囲(), 会計期間状態.締め済) : 期間.get(順))
                .toList());
    }
}
