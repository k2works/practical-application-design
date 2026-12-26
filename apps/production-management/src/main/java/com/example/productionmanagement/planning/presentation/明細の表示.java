package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.引当数一覧;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.planning.domain.計画中の数一覧;
import com.example.productionmanagement.sales.domain.受注明細;

/** まだロットを作っていない受注明細。工程を持たない製品は、ロットを作れない。 */
public record 明細の表示(
        String order, int line, String code, String name, int remaining, String deliveryDate, boolean plannable) {

    static 明細の表示 作る(受注明細 明細, 引当数一覧 引当, 計画中の数一覧 計画中, 製品一覧 製品) {
        int 引当済の数 = 引当.数(new 引当先(明細.番号().受注番号().値(), 明細.番号().行番号()));
        製品の内容 内容 = 製品.選ぶ(明細.製品コード()).内容();
        return new 明細の表示(明細.番号().受注番号().値(), 明細.番号().行番号(), 明細.製品コード().値(),
                内容.名称().値(), 明細.割り当て待ちの数(引当済の数, 計画中.数(明細.番号())), 明細.納期().toString(), 内容.区分().標準工程().決まっている());
    }
}
