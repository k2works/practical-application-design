package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注明細;
import java.io.Serializable;

/** 登録した受注を知らせる内容。次の画面へ渡すので、直列化できるようにする。 */
public record 受注の表示(
        String number, String customer, String product, int quantity, String deliveryDate, String destination)
        implements Serializable {

    static 受注の表示 作る(受注 受注, 顧客 顧客, 製品一覧 製品) {
        受注明細 明細 = 受注.明細().一行目();
        return new 受注の表示(受注.番号().値(), 顧客.名称(), 製品.選ぶ(明細.製品コード()).内容().名称().値(),
                明細.数量().値(), 明細.納期().toString(), 顧客.既定の納品先().名称());
    }
}
