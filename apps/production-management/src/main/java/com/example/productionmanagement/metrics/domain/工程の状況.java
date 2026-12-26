package com.example.productionmanagement.metrics.domain;

import com.example.productionmanagement.planning.domain.生産ロット状態;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注に応えるロットの、1 つの工程の予定と実績。決まっていない予定と、まだない実績は null。 */
@ValueObject
public record 工程の状況(
        String ロット番号, int ロット数量, 生産ロット状態 ロット状態, int 工順, String 工程名,
        LocalDate 予定日, String 設備名, LocalDate 完了日, Integer 加工数) {
}
