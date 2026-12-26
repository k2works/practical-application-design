package com.example.productionmanagement.metrics.domain;

import com.example.productionmanagement.sales.domain.受注明細状態;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注明細 1 行の、引当と出荷の状況。予定や実績がまだなければ、日付は null。 */
@ValueObject
public record 受注状況(
        String 受注番号, int 行番号, String 顧客名, String 納品先名, String 製品コード, String 製品名,
        int 受注数, int 引当数, int 出荷済数, LocalDate 納期, 受注明細状態 状態,
        LocalDate 生産完了予定日, LocalDate 出荷予定日, LocalDate 納品日) {

    /** 顧客に答えられる、いまの見込み。出荷日は、出荷を指示したときに決まる。 */
    public String 見込み() {
        return switch (状態) {
            case 受注済 -> "未計画";
            case 計画済 -> 生産完了予定日 == null ? "日程未定" : "生産完了予定 " + 生産完了予定日;
            case 引当済 -> "出荷指示待ち";
            case 出荷指示済 -> "出荷予定 " + 出荷予定日;
            case 納品済 -> "納品 " + 納品日;
            case 取消 -> "取り消し";
        };
    }
}
