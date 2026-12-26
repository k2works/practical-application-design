package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.shipping.domain.納品数量;
import com.example.productionmanagement.shipping.domain.出荷待ち;
import java.util.List;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shipping.domain.出荷の状況;
import java.util.Objects;

/** 指示した出荷。 */
public record 出荷の表示(
        String number, String plannedOn, List<出荷待ちの表示> lines, int total, boolean delivered, String shippedOn,
        String deliveredOn, boolean late, List<Integer> deliveredQuantities, String reason) {

    public 出荷の表示 {
        lines = List.copyOf(lines);
        deliveredQuantities = List.copyOf(deliveredQuantities);
    }

    static 出荷の表示 作る(出荷の状況 状況, 製品一覧 製品) {
        List<出荷待ち> 対象 = 状況.対象().値();
        return new 出荷の表示(状況.番号().値(), 状況.出荷予定日().toString(),
                対象.stream().map(待ち -> 出荷待ちの表示.作る(待ち, 製品)).toList(),
                対象.stream().mapToInt(出荷待ち::数量).sum(),
                状況.納品した(), Objects.toString(状況.出荷日(), ""), Objects.toString(状況.納品日(), ""), 状況.納期に遅れた(),
                状況.納品した数().値().stream().map(納品数量::数).toList(), 状況.遅れの理由());
    }
}
