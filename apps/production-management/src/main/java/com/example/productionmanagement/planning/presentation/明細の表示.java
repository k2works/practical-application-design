package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.sales.domain.受注明細;

/** まだロットを作っていない受注明細。工程を持たない製品は、ロットを作れない。 */
public record 明細の表示(
        String order, int line, String code, String name, int quantity, String deliveryDate, boolean plannable) {

    static 明細の表示 作る(受注明細 明細, 製品一覧 製品) {
        製品の内容 内容 = 製品.選ぶ(明細.製品コード()).内容();
        return new 明細の表示(明細.番号().受注番号().値(), 明細.番号().行番号(), 明細.製品コード().値(),
                内容.名称().値(), 明細.数量().値(), 明細.納期().toString(), 内容.区分().標準工程().決まっている());
    }
}
