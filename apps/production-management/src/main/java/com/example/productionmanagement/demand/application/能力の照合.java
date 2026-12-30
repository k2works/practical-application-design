package com.example.productionmanagement.demand.application;

import com.example.productionmanagement.demand.domain.仕事;
import com.example.productionmanagement.demand.domain.仕事一覧;
import com.example.productionmanagement.demand.domain.能力の材料;
import com.example.productionmanagement.demand.domain.能力の材料の照会;
import com.example.productionmanagement.demand.domain.能力計画;
import com.example.productionmanagement.demand.domain.週の需要;
import com.example.productionmanagement.demand.domain.需要;
import com.example.productionmanagement.demand.domain.需要計画リポジトリ;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備リポジトリ;
import com.example.productionmanagement.master.domain.設備一覧;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 設備別・週別の負荷を、能力と照らす（US-42）。 */
@Service
public class 能力の照合 {

    private final 需要計画リポジトリ 需要の保管庫;
    private final 能力の材料の照会 材料の照会;
    private final 設備リポジトリ 設備の保管庫;
    private final Clock clock;

    public 能力の照合(需要計画リポジトリ 需要の保管庫, 能力の材料の照会 材料の照会, 設備リポジトリ 設備の保管庫, Clock clock) {
        this.需要の保管庫 = 需要の保管庫;
        this.材料の照会 = 材料の照会;
        this.設備の保管庫 = 設備の保管庫;
        this.clock = clock;
    }

    /** 負荷と、設備の名前と、計算に含められなかった製品の名前。 */
    public record 照合の結果(能力計画 計画, 設備一覧 設備, List<String> 除いた製品) {

        public 照合の結果 {
            除いた製品 = List.copyOf(除いた製品);
        }
    }

    @Transactional(readOnly = true)
    public 照合の結果 照合する() {
        LocalDate 今日 = LocalDate.now(clock);
        LocalDate 今週 = 今日.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        能力の材料 材料 = 材料の照会.読む(今週);
        List<需要> 残りの需要 = 需要の保管庫.需要(今日.withDayOfMonth(1)).値().stream()
                .filter(需要 -> 需要.確定().確定済())
                .map(需要 -> 需要.ロットにしていない分(材料.ロット済().数(需要.製品(), 需要.月())))
                .filter(需要 -> 需要.数量() > 0)
                .toList();
        仕事一覧 仕事 = 材料.ロットの残り().足す(需要の仕事(残りの需要, 材料, 今週));
        List<String> 除いた製品 = 仕事.値().stream().map(com.example.productionmanagement.demand.domain.仕事::製品).distinct()
                .filter(製品 -> 材料.標準().計算できない(製品))
                .map(製品 -> 名前(材料, 製品))
                .toList();
        return new 照合の結果(能力計画.組み立てる(仕事, 材料.標準()), 設備の保管庫.すべての設備(), 除いた製品);
    }

    private static 仕事一覧 需要の仕事(List<需要> 需要, 能力の材料 材料, LocalDate 今週) {
        return new 仕事一覧(需要.stream()
                .flatMap(一つ -> 一つ.週別().値().stream()
                        .filter(週 -> 週.数量() > 0)
                        .flatMap(週 -> 材料.標準().製品の工程(一つ.製品()).値().stream()
                                .map(工程 -> new 仕事(一つ.製品(), 工程.工順(), null, 遅い方(週, 今週),
                                        BigDecimal.valueOf(週.数量())))))
                .toList());
    }

    /** 過ぎた週の需要は、今週に入れる。 */
    private static LocalDate 遅い方(週の需要 週, LocalDate 今週) {
        return 週.週().isBefore(今週) ? 今週 : 週.週();
    }

    private static String 名前(能力の材料 材料, 製品コード 製品) {
        return 材料.標準().製品の工程(製品).値().stream().map(工程 -> 工程.製品名()).findFirst().orElse(製品.値());
    }
}
