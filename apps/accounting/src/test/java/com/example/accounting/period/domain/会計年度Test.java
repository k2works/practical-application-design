package com.example.accounting.period.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;
import com.example.accounting.shared.月度;
import com.example.accounting.testsupport.性質;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 開始日から、1 年の会計年度と、月ごとの 12 期間を作る（US-03）。 */
class 会計年度Test {

    @Test
    void 開始日から1年の年度を作る() {
        assertThat(会計年度.始める(LocalDate.of(2027, 4, 1))).isEqualTo(new 会計年度(
                new 決算期(2027), 範囲("2027-04-01", "2028-03-31"), 会計年度状態.稼働中));
    }

    @Test
    void 閏年の2月末を含む12期間が_記帳可でできる() {
        List<会計期間> 期間 = 会計年度.始める(LocalDate.of(2027, 4, 1)).月ごとの期間().値();

        assertThat(期間).extracting(会計期間::状態).containsOnly(会計期間状態.記帳可);
        assertThat(期間).hasSize(12)
                .startsWith(期間(1, "2027-04-01", "2027-04-30"), 期間(2, "2027-05-01", "2027-05-31"))
                .contains(期間(9, "2027-12-01", "2027-12-31"), 期間(10, "2028-01-01", "2028-01-31"))
                .endsWith(期間(11, "2028-02-01", "2028-02-29"), 期間(12, "2028-03-01", "2028-03-31"));
    }

    @ParameterizedTest
    @CsvSource({"2027-04-01,2028 年 3 月期", "2027-01-01,2027 年 12 月期"})
    void 年度は終わりの月で呼ぶ(LocalDate 開始日, String 名称) {
        assertThat(会計年度.始める(開始日).名称()).isEqualTo(名称);
    }

    @Test
    void 月の途中からは始められない() {
        var 月の途中 = LocalDate.of(2027, 4, 2);
        assertThatThrownBy(() -> 会計年度.始める(月の途中))
                .isInstanceOf(業務ルール違反.class).hasMessage("開始日は、月の初日（1 日）にしてください。");
    }

    @Test
    void 終わりが始まりより前の範囲は作れない() {
        assertThatThrownBy(() -> 範囲("2027-04-01", "2027-03-31"))
                .isInstanceOf(業務ルール違反.class).hasMessage("期間の終了日は、開始日以降にしてください。");
    }

    @Test
    void どの月から始めても_12期間は隙間なく年度を埋める() {
        性質.いつも成り立つ(乱数 -> {
            会計年度 年度 = 会計年度.始める(LocalDate.of(乱数.nextInt(1000, 9999), 乱数.nextInt(1, 13), 1));
            List<期間> 範囲 = 年度.月ごとの期間().値().stream().map(会計期間::範囲).toList();

            assertThat(範囲.getFirst().開始日()).isEqualTo(年度.範囲().開始日());
            assertThat(範囲.getLast().終了日()).isEqualTo(年度.範囲().終了日());
            for (int 月 = 1; 月 < 範囲.size(); 月++) {
                assertThat(範囲.get(月).開始日()).isEqualTo(範囲.get(月 - 1).終了日().plusDays(1));
            }
        });
    }

    private static 会計期間 期間(int 月, String 開始日, String 終了日) {
        return new 会計期間(new 会計期間ID(new 決算期(2027), new 月度(月)), 範囲(開始日, 終了日), 会計期間状態.記帳可);
    }

    private static 期間 範囲(String 開始日, String 終了日) {
        return new 期間(LocalDate.parse(開始日), LocalDate.parse(終了日));
    }
}
