package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.sales.domain.受注明細;
import java.io.Serializable;

/** 受注明細の 1 行。次の画面へ渡すので、直列化できるようにする。 */
public record 受注明細の表示(String number, String product, int quantity, String deliveryDate, String status)
        implements Serializable {

    static 受注明細の表示 作る(受注明細 明細, 製品一覧 製品) {
        return new 受注明細の表示(明細.番号().表記(), 製品.選ぶ(明細.製品コード()).内容().名称().値(),
                明細.数量().値(), 明細.納期().toString(), 明細.状態().name());
    }
}
