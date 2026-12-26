package com.example.productionmanagement.metrics.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/** 名前ごと、月ごとの表。まとめた値の大きい順に並ぶ。 */
@ValueObject
public record 推移の表(List<推移の行> 値) {

    public 推移の表 {
        値 = List.copyOf(値);
    }

    /** まとめた値の点がない名前は、最後の月の値でまとめる。 */
    public static 推移の表 まとめる(推移の月 月, 推移の点一覧 点) {
        return new 推移の表(点.値().stream().map(推移の点::名前).distinct()
                .map(名前 -> 行(名前, 月, 点))
                .sorted(Comparator.comparing(推移の行::まとめた値).reversed().thenComparing(推移の行::名前))
                .toList());
    }

    private static 推移の行 行(String 名前, 推移の月 月, 推移の点一覧 点) {
        推移の値一覧 月の値 = new 推移の値一覧(月.値().stream()
                .map(一月 -> new 推移の値(探す(名前, 一月, 点)))
                .toList());
        BigDecimal まとめ = 探す(名前, null, 点);
        BigDecimal 最後の月 = 月の値.値().getLast().値();
        return new 推移の行(名前, 月の値,
                Objects.requireNonNullElse(まとめ == null ? 最後の月 : まとめ, BigDecimal.ZERO));
    }

    private static BigDecimal 探す(String 名前, LocalDate 月, 推移の点一覧 点) {
        return 点.値().stream()
                .filter(一つ -> 一つ.名前().equals(名前) && Objects.equals(一つ.月(), 月))
                .map(推移の点::値).findFirst().orElse(null);
    }
}
