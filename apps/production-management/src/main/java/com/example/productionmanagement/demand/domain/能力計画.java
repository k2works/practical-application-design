package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.設備コード;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/** 週と設備の順の負荷。 */
@ValueObject
public record 能力計画(List<設備の負荷> 値) {

    private static final BigDecimal 一日の分 = BigDecimal.valueOf(480);
    private static final int 桁 = 4;

    public 能力計画 {
        値 = List.copyOf(値);
    }

    private record 升(LocalDate 週, 設備コード 設備) {
    }

    /**
     * 仕事の日数（数 ÷ 1 日の加工数）に、段取の時間を足して、設備と週でまとめる。
     * 段取は、仕事 1 件につき 1 回と数える。1 日の加工数が決まっていない工程は、足さない。
     */
    public static 能力計画 組み立てる(仕事一覧 仕事, 工程の標準一覧 標準) {
        Map<升, BigDecimal> 合計 = new LinkedHashMap<>();
        for (仕事 一つ : 仕事.値()) {
            標準.探す(一つ.製品(), 一つ.工順())
                    .filter(工程 -> 工程.加工数() != null)
                    .ifPresent(工程 -> 足す(合計, 一つ, 工程));
        }
        return new 能力計画(合計.entrySet().stream()
                .map(組 -> new 設備の負荷(組.getKey().設備(), 組.getKey().週(),
                        組.getValue().setScale(1, RoundingMode.HALF_UP)))
                .sorted(Comparator.comparing(設備の負荷::週).thenComparing(負荷 -> 負荷.設備().値()))
                .toList());
    }

    private static void 足す(Map<升, BigDecimal> 合計, 仕事 一つ, 工程の標準 工程) {
        設備コード 設備 = 一つ.割当設備() == null ? 工程.設備() : 一つ.割当設備();
        if (設備 == null) {
            return;
        }
        BigDecimal 段取 = 工程.段取分() == null ? BigDecimal.ZERO
                : BigDecimal.valueOf(工程.段取分()).divide(一日の分, 桁, RoundingMode.HALF_UP);
        BigDecimal 日数 = 一つ.数().divide(BigDecimal.valueOf(工程.加工数()), 桁, RoundingMode.HALF_UP).add(段取);
        合計.merge(new 升(一つ.週(), 設備), 日数, BigDecimal::add);
    }
}
