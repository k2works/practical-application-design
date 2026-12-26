package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shipping.domain.出荷の状況;
import java.util.Objects;

/** 指示した出荷。 */
public record 出荷の表示(
        String number, String plannedOn, 出荷待ちの表示 line, boolean delivered, String shippedOn, String deliveredOn,
        boolean late) {

    static 出荷の表示 作る(出荷の状況 状況, 製品一覧 製品) {
        return new 出荷の表示(状況.番号().値(), 状況.出荷予定日().toString(), 出荷待ちの表示.作る(状況.対象(), 製品),
                状況.納品した(), Objects.toString(状況.出荷日(), ""), Objects.toString(状況.納品日(), ""), 状況.納期に遅れた());
    }
}
