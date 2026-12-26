package com.example.salesmanagement.productplan.application;

import com.example.salesmanagement.productplan.domain.企画の紐づけリポジトリ;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.期間の指定;
import com.example.salesmanagement.productplan.domain.週ごとの販売;
import com.example.salesmanagement.productplan.domain.販売反応;
import com.example.salesmanagement.productplan.domain.販路別の販売;
import com.example.salesmanagement.productplan.domain.週次の販売;
import com.example.salesmanagement.productplan.domain.販路ごとの販売;
import com.example.salesmanagement.proposal.domain.反応の件数;
import com.example.salesmanagement.proposal.domain.提案リポジトリ;
import com.example.salesmanagement.sales.domain.日別の実績;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.販路;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 企画から登録した商品の販売反応（US-29）。売上と提案から導き、保存しない。 */
@Service
@Transactional(readOnly = true)
public class 販売反応の照会 {

    private final 企画の紐づけリポジトリ 紐づけ;
    private final 売上リポジトリ 売上;
    private final 提案リポジトリ 提案;
    private final Clock 時計;

    public 販売反応の照会(企画の紐づけリポジトリ 紐づけ, 売上リポジトリ 売上, 提案リポジトリ 提案, Clock 時計) {
        this.紐づけ = 紐づけ;
        this.売上 = 売上;
        this.提案 = 提案;
        this.時計 = 時計;
    }

    /** 商品にしていない企画は空。期間は、販売開始から今日まで。売れていなければ、数字は空で、反応の件数だけ返す。 */
    public Optional<販売反応> 照会(String 番号) {
        return 照会(番号, 期間の指定.既定());
    }

    /** 期間を指定して見る。期間の誤りは、売れていない商品でも断る。提案への反応は、期間にかかわらず通算。 */
    public Optional<販売反応> 照会(String 番号, 期間の指定 指定) {
        return 紐づけ.対応する商品(new 企画番号(番号)).map(商品 -> 導く(商品, 指定));
    }

    private 販売反応 導く(商品コード 商品, 期間の指定 指定) {
        LocalDate 今日 = LocalDate.now(時計);
        反応の件数 反応 = 提案.商品への反応(商品);
        Optional<LocalDate> 最初 = 売上.最初の売上日(商品);
        if (最初.isEmpty()) {
            指定.決める(今日, 今日);
            return 販売反応.まだ売れていない(今日, 反応);
        }
        集計期間 期間 = 指定.決める(最初.get(), 今日);
        Map<販路, List<日別の実績>> 販路ごと = 販路ごとの実績(商品, 期間);
        List<日別の実績> すべて = 販路ごと.values().stream().flatMap(List::stream).toList();
        boolean 切り詰めた = 指定.開始() == null && 期間.開始().isAfter(最初.get());
        return new 販売反応(期間.開始(), 期間.終了(), new 販路別の販売(販路別(販路ごと)), new 週次の販売(週次(すべて, 期間)), 反応,
                切り詰めた);
    }

    private Map<販路, List<日別の実績>> 販路ごとの実績(商品コード 商品, 集計期間 期間) {
        Map<販路, List<日別の実績>> 結果 = new TreeMap<>();
        for (販路 販路 : 販路.values()) {
            List<日別の実績> 行 = 売上.日別の実績(販路, 期間).stream()
                    .filter(日別 -> 日別.実績().商品コード().equals(商品)).toList();
            if (!行.isEmpty()) {
                結果.put(販路, 行);
            }
        }
        return 結果;
    }

    private static List<販路ごとの販売> 販路別(Map<販路, List<日別の実績>> 販路ごと) {
        return 販路ごと.entrySet().stream()
                .map(e -> new 販路ごとの販売(e.getKey(), 数量(e.getValue()), 金額(e.getValue()))).toList();
    }

    /** 最初の週から、きょうの週まで。売れていない週も 0 で並べる。 */
    private static List<週ごとの販売> 週次(List<日別の実績> 実績, 集計期間 期間) {
        Map<LocalDate, List<日別の実績>> 週ごと = 実績.stream().collect(Collectors.groupingBy(日別 -> 月曜(日別.日())));
        List<週ごとの販売> 結果 = new ArrayList<>();
        LocalDate 最初の週 = 月曜(期間.開始());
        long 週数 = ChronoUnit.WEEKS.between(最初の週, 月曜(期間.終了()));
        for (long i = 0; i <= 週数; i++) {
            LocalDate 週 = 最初の週.plusWeeks(i);
            List<日別の実績> その週 = 週ごと.getOrDefault(週, List.of());
            結果.add(new 週ごとの販売(週, 数量(その週), 金額(その週)));
        }
        return 結果;
    }

    private static LocalDate 月曜(LocalDate 日) {
        return 日.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private static BigDecimal 数量(List<日別の実績> 行) {
        return 行.stream().map(日別 -> 日別.実績().数量()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static long 金額(List<日別の実績> 行) {
        return 行.stream().mapToLong(日別 -> 日別.実績().金額()).sum();
    }
}
