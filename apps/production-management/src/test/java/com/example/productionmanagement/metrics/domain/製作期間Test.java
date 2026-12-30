package com.example.productionmanagement.metrics.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class 製作期間Test {

    private static final LocalDate 受領日 = LocalDate.of(2039, 1, 1);

    @Tag("US-50-AC1")
    @Test
    void 件数と平均と最長と_30日ごとの分布が分かる() {
        製作の案件一覧 一覧 = new 製作の案件一覧(List.of(案件("DC-1", 20), 案件("DC-2", 30), 案件("DC-3", 100)));

        assertThat(一覧.平均()).contains("50.0");
        assertThat(一覧.最長()).contains(100L);
        assertThat(一覧.分布().帯()).extracting(日数の帯::名前, 日数の帯::件数).containsExactly(
                org.assertj.core.groups.Tuple.tuple("30 日まで", 2L), org.assertj.core.groups.Tuple.tuple("31〜60 日", 0L),
                org.assertj.core.groups.Tuple.tuple("61〜90 日", 0L), org.assertj.core.groups.Tuple.tuple("91 日以上", 1L));
    }

    @Test
    void 案件がなければ_平均も最長もない() {
        製作の案件一覧 一覧 = new 製作の案件一覧(List.of());

        assertThat(一覧.平均()).isEmpty();
        assertThat(一覧.最長()).isEmpty();
    }

    private static 製作の案件 案件(String 番号, int 日数) {
        return new 製作の案件(番号, "灰皿", 受領日, 受領日.plusDays(日数));
    }
}
