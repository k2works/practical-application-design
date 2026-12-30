package com.example.productionmanagement.metrics.domain;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import org.jmolecules.ddd.annotation.ValueObject;

/** 集計する期間の案件。 */
@ValueObject
public record 製作の案件一覧(List<製作の案件> 値) {

    private static final long 一区切り = 30;

    public 製作の案件一覧 {
        値 = List.copyOf(値);
    }

    public Optional<String> 平均() {
        OptionalDouble 平均 = 値.stream().mapToLong(製作の案件::日数).average();
        return 平均.isPresent() ? Optional.of(String.format("%.1f", 平均.getAsDouble())) : Optional.empty();
    }

    public Optional<Long> 最長() {
        return 値.stream().map(製作の案件::日数).max(Long::compare);
    }

    /** 30 日ごとの件数。90 日を超える案件は、まとめる。 */
    public 分布 分布() {
        return new 分布(List.of(
                帯("30 日まで", 0, 一区切り),
                帯("31〜60 日", 一区切り + 1, 2 * 一区切り),
                帯("61〜90 日", 2 * 一区切り + 1, 3 * 一区切り),
                帯("91 日以上", 3 * 一区切り + 1, Long.MAX_VALUE)));
    }

    private 日数の帯 帯(String 名前, long 下限, long 上限) {
        return new 日数の帯(名前, 値.stream()
                .filter(案件 -> 案件.日数() >= 下限 && 案件.日数() <= 上限)
                .count());
    }
}
