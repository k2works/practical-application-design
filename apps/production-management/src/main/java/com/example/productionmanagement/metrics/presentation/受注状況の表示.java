package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.domain.受注状況;
import com.example.productionmanagement.sales.domain.受注明細状態;

/** 受注一覧の 1 行。 */
public record 受注状況の表示(
        String order, int line, String customer, String destination, String product, int quantity,
        int allocated, int shipped, String deliveryDate, String status, String outlook, boolean unplanned) {

    static 受注状況の表示 作る(受注状況 状況) {
        return new 受注状況の表示(状況.受注番号(), 状況.行番号(), 状況.顧客名(), 状況.納品先名(),
                状況.製品コード() + " " + 状況.製品名(), 状況.受注数(), 状況.引当数(), 状況.出荷済数(),
                状況.納期().toString(), 状況.状態().name(), 状況.見込み(), 状況.状態() == 受注明細状態.受注済);
    }
}
