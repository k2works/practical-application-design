package com.example.accounting.master.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.shared.勘定科目コード;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 仕訳の入力で選ぶ科目と税区分を、一覧から探す（US-01、US-08）。 */
class 科目と税区分の一覧Test {

    private static final 勘定科目 見出し = 資産の科目("10000", 集計区分.見出科目);
    private static final 勘定科目 売掛金 = 資産の科目("11410", 集計区分.計上科目);

    private final 勘定科目の一覧 科目 = new 勘定科目の一覧(List.of(見出し, 売掛金));

    @Test
    void 仕訳に使える科目だけに絞る() {
        assertThat(科目.仕訳に使える科目().値()).containsExactly(売掛金);
    }

    @Test
    void コードで科目を探す() {
        assertThat(科目.探す(new 勘定科目コード("11410"))).contains(売掛金);
        assertThat(科目.探す(new 勘定科目コード("11420"))).isEmpty();
    }

    @Test
    void 税区分を含むかを答える() {
        税区分の一覧 税区分 = new 税区分の一覧(List.of(
                new 税区分(new 税区分コード("10"), "課税売上 10 %"), new 税区分(new 税区分コード("99"), "対象外")));

        assertThat(税区分.含む(new 税区分コード("99"))).isTrue();
        assertThat(税区分.含む(new 税区分コード("08"))).isFalse();
    }

    private static 勘定科目 資産の科目(String コード, 集計区分 集計) {
        return new 勘定科目(new 勘定科目コード(コード), new 勘定科目名("科目" + コード),
                new 科目の分類(取引要素区分.資産, Optional.empty()), 集計, new 表示順(1), true, false);
    }
}
