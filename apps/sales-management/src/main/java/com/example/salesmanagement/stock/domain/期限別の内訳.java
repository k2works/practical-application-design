package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 在庫の期限別の内訳。期限の区分ごとの、残数の合計。区分は、0 でも 5 つとも持つ。
 */
@ValueObject
public record 期限別の内訳(Map<期限の区分, Integer> 残数の合計) {

    public 期限別の内訳 {
        Map<期限の区分, Integer> 与えられた = 残数の合計 == null ? Map.of() : 残数の合計;
        Map<期限の区分, Integer> 全区分 = new EnumMap<>(期限の区分.class);
        for (期限の区分 区分 : 期限の区分.values()) {
            全区分.put(区分, 与えられた.getOrDefault(区分, 0));
        }
        残数の合計 = Map.copyOf(全区分);
    }

    /** 在庫の一覧（残数は履歴から導いたもの）を、今日からの残日数で区分して足す。 */
    public static 期限別の内訳 集計する(在庫の一覧 一覧, LocalDate 今日) {
        Map<期限の区分, Integer> 合計 = new EnumMap<>(期限の区分.class);
        for (在庫の行 行 : 一覧.行()) {
            合計.merge(期限の区分.区分する(行.残日数(今日)), 行.残数(), Integer::sum);
        }
        return new 期限別の内訳(合計);
    }

    public int 残数(期限の区分 区分) {
        return 残数の合計.get(区分);
    }

    public int 合計() {
        return 残数の合計.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** 区分の順（期限切れから、それ以降まで）に並べた、表示用の組。 */
    public 区分別 区分別() {
        return new 区分別(Arrays.stream(期限の区分.values()).map(区分 -> new 区分の残数(区分, 残数(区分))).toList());
    }

    /** 区分と残数の組。 */
    public record 区分の残数(期限の区分 区分, int 残数) {
    }

    /** 区分の順に並べた、区分と残数の組。 */
    public record 区分別(List<区分の残数> 行) {

        public 区分別 {
            行 = List.copyOf(行);
        }
    }
}
