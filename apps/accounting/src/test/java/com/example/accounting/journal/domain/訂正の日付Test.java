package com.example.accounting.journal.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.period.domain.会計年度;
import com.example.accounting.period.domain.会計期間の一覧;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class 訂正の日付Test {

    @ParameterizedTest
    @CsvSource({
        "2027-05-20, 2027-05-20",
        "2027-03-31, 2027-04-01",
        "2028-04-01, 2027-04-01"
    })
    void 今日が記帳できれば今日_できなければ最も古い記帳できる期間の初日(LocalDate 今日, LocalDate 期待) {
        assertThat(訂正の日付.既定(一覧(), 今日)).contains(new 訂正の日付(期待));
    }

    @Test
    void 記帳できる期間がなければ_決められない() {
        assertThat(訂正の日付.既定(new 会計期間の一覧(java.util.List.of()), LocalDate.of(2027, 5, 1))).isEmpty();
    }

    private static 会計期間の一覧 一覧() {
        return new 会計期間の一覧(会計年度.始める(LocalDate.of(2027, 4, 1)).月ごとの期間().値());
    }
}
