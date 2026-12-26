package com.example.productionmanagement.shipping.datasource;

import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shipping.domain.出荷番号;
import java.time.LocalDate;

/** 出荷と、出荷する受注明細を合わせた行。 */
public record 出荷の状況の行(
        String 出荷番号, LocalDate 出荷予定日, LocalDate 出荷日, LocalDate 納品日, String 受注番号, int 受注行番号,
        String 品目コード, int 出荷数量, Integer 実績数量, String 遅延理由, LocalDate 納期, String ステータス,
        String 取引先コード, int 納品先番号, String 取引先名, String 納品先名, Integer 納品リードタイム日数) {

    出荷待ちの行 対象() {
        return new 出荷待ちの行(受注番号, 受注行番号, 品目コード, 出荷数量, 納期, 取引先コード, 納品先番号, 取引先名, 納品先名, 納品リードタイム日数);
    }
}
