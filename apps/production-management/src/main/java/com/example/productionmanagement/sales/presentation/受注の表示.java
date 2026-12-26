package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.sales.domain.受注;
import java.io.Serializable;
import java.util.List;

/** 登録した受注を知らせる内容。次の画面へ渡すので、直列化できるようにする。 */
public record 受注の表示(String number, String customer, String destination, List<受注明細の表示> lines)
        implements Serializable {

    public 受注の表示 {
        lines = List.copyOf(lines);
    }

    static 受注の表示 作る(受注 受注, 顧客 顧客, 製品一覧 製品) {
        String 届け先 = 顧客.納品先().探す(受注.明細().一行目().納品先番号()).map(納品先::名称).orElse("");
        return new 受注の表示(受注.番号().値(), 顧客.名称(), 届け先,
                受注.明細().値().stream().map(明細 -> 受注明細の表示.作る(明細, 製品)).toList());
    }
}
