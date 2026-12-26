package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.shipping.domain.出荷待ち;
import com.example.productionmanagement.shipping.domain.納品リードタイム;

/** 出荷の指示を待っている受注明細。 */
public record 出荷待ちの表示(
        String order, int line, String product, int quantity, String deliveryDate, String shipBy, String customer,
        String destination, String leadTime) {

    static 出荷待ちの表示 作る(出荷待ち 待ち, 製品一覧 製品) {
        納品リードタイム 日数 = 待ち.届け先().リードタイム();
        return new 出荷待ちの表示(待ち.受注明細().受注番号().値(), 待ち.受注明細().行番号(),
                製品.選ぶ(待ち.製品()).内容().名称().値(), 待ち.数量(), 待ち.納期().toString(), 待ち.出荷の期限().toString(),
                待ち.届け先().顧客(), 待ち.届け先().名称(), 日数.決まっている() ? 日数.日数() + " 日" : "未定（0 日とみなします）");
    }
}
