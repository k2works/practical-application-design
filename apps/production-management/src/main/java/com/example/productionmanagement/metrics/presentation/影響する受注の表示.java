package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.domain.仕上見込み;
import com.example.productionmanagement.metrics.domain.影響する受注明細;

/** 遅れたロットに応える、受注明細の表示。 */
public record 影響する受注の表示(
        String order, int line, String customer, int quantity, String deliveryDate, String shipBy, boolean risk) {

    static 影響する受注の表示 作る(影響する受注明細 明細, 仕上見込み 見込み) {
        return new 影響する受注の表示(明細.受注番号(), 明細.行番号(), 明細.顧客名(), 明細.対応数(),
                明細.納期().toString(), 明細.出荷期限().toString(), 明細.納期リスク(見込み));
    }
}
